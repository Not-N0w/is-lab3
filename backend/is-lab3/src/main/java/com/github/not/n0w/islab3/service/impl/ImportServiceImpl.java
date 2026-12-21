package com.github.not.n0w.islab3.service.impl;

import com.github.not.n0w.islab3.exception.FileStorageException;
import com.github.not.n0w.islab3.exception.ImportException;
import com.github.not.n0w.islab3.exception.NotFoundException;
import com.github.not.n0w.islab3.model.ImportFileContent;
import com.github.not.n0w.islab3.model.dto.ImportItemDto;
import com.github.not.n0w.islab3.model.user.Role;
import com.github.not.n0w.islab3.model.user.UserEntity;
import com.github.not.n0w.islab3.model.core.ImportItem;
import com.github.not.n0w.islab3.model.core.ImportStatus;
import com.github.not.n0w.islab3.repository.ImportItemRepository;
import com.github.not.n0w.islab3.service.*;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.MinioException;
import jakarta.persistence.CacheRetrieveMode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.dataformat.yaml.YAMLFactory;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImportServiceImpl implements ImportService {
    private final LabWorkService labWorkService;
    private final PersonService personService;
    private final DisciplineService disciplineService;
    private final CoordinatesService coordinatesService;
    private final LocationService locationService;
    private final UserService userService;
    private final ImportItemRepository importItemRepository;
    private final Validator validator;
    private final MinioClient minioClient;
    private final ObjectMapper yaml = new ObjectMapper(new YAMLFactory());

    @Value("${MINIO_BUCKET}")
    private String bucket;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Integer prepareImport(String username) {
        ImportItem item = ImportItem.builder()
                .user(userService.getUserByUsername(username))
                .objectsCount(0)
                .status(ImportStatus.PENDING)
                .objectKey("imports/" + UUID.randomUUID() + ".yaml")
                .build();
        return importItemRepository.save(item).getId();
    }

    private void validate(ImportFileContent content) {
        Set<ConstraintViolation<ImportFileContent>> violations = validator.validate(content);

        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));

            throw new ImportException(message);
        }
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void importFile(MultipartFile file, Integer id) {
        entityManager.setProperty("jakarta.persistence.cache.retrieveMode", CacheRetrieveMode.BYPASS);
        ImportItem item = importItemRepository.lockUnfinished(id)
                .filter(i -> i.getStatus() == ImportStatus.PENDING)
                .orElseThrow(() -> new ImportException("Import unavailable"));

        byte[] data;
        ImportFileContent content;
        try {
            data = file.getBytes();
            content = yaml.readValue(data, ImportFileContent.class);
        } catch (Exception e) {
            throw new ImportException("Invalid YAML file");
        }

        if (content == null || content.getCount() == 0) {
            throw new ImportException("No objects to import");
        }
        validate(content);

        labWorkService.loadLabWorks(content.getLabWorks());
        personService.loadPersons(content.getPersons());
        locationService.loadLocations(content.getLocations());
        coordinatesService.loadCoordinates(content.getCoordinates());
        disciplineService.loadDisciplines(content.getDisciplines());

        entityManager.flush();

        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(item.getObjectKey())
                    .stream(new ByteArrayInputStream(data), (long) data.length, -1L)
                    .contentType("application/yaml")
                    .build());
        } catch (MinioException | IllegalStateException e) {
            throw new FileStorageException("File storage is unavailable. Import cancelled. Please try again later.", e);
        }
        if ("fail.yaml".equals(file.getOriginalFilename())) {
            throw new RuntimeException("Simulated business logic failure");
        }

        item.setStatus(ImportStatus.SUCCESS);
        item.setObjectsCount(content.getCount());
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailedImport(Integer id) {
        ImportItem item = importItemRepository.lockUnfinished(id).orElse(null);
        if (item == null) return;

        item.setStatus(ImportStatus.FAILED);
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucket).object(item.getObjectKey()).build());
            item.setObjectKey(null);
        } catch (Exception e) {
            log.warn("MinIO cleanup for import {} will be retried: {}", id, e.getMessage());
            log.debug("MinIO cleanup failed for import {}", id, e);
        }
    }

    @Override
    public byte[] downloadFile(Integer id, String username) {
        UserEntity user = userService.getUserByUsername(username);
        ImportItem item = importItemRepository.findById(id)
                .filter(i -> i.getStatus() == ImportStatus.SUCCESS && i.getObjectKey() != null)
                .filter(i -> user.getRoles().contains(Role.ROLE_ADMIN) || i.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new NotFoundException("Import file not found"));

        try (var stream = minioClient.getObject(GetObjectArgs.builder()
                .bucket(bucket).object(item.getObjectKey()).build())) {
            return stream.readAllBytes();
        } catch (MinioException | IllegalStateException | IOException e) {
            if (e instanceof ErrorResponseException response && "NoSuchKey".equals(response.errorResponse().code())) {
                throw new NotFoundException("Import file not found");
            }
            throw new FileStorageException("File storage is unavailable. Please try downloading the file again later.", e);
        }
    }

    private ImportItemDto mapImportItemToDto(ImportItem e) {
        return ImportItemDto.builder()
                .id(e.getId())
                .username(e.getUser().getUsername())
                .status(e.getStatus())
                .objectsCount(e.getObjectsCount())
                .hasFile(e.getStatus() == ImportStatus.SUCCESS && e.getObjectKey() != null)
                .build();
    }

    @Override
    public List<ImportItemDto> getHistoryByUsername(String username) {
        UserEntity user = userService.getUserByUsername(username);

        List<ImportItem> items = user.getRoles().contains(Role.ROLE_ADMIN)
                ? importItemRepository.findAllByOrderByIdDesc()
                : importItemRepository.findAllByUser_IdOrderByIdDesc(user.getId());
        return items.stream().map(this::mapImportItemToDto).toList();
    }

}
