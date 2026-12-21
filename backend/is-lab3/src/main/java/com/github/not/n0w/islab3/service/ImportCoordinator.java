package com.github.not.n0w.islab3.service;

import com.github.not.n0w.islab3.repository.ImportItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImportCoordinator {
    private final ImportService importService;
    private final ImportItemRepository importItemRepository;

    public void run(MultipartFile file, String username) {
        Integer id = importService.prepareImport(username);
        try {
            importService.importFile(file, id);
        } catch (RuntimeException e) {
            rollback(id);
            throw e;
        }
    }

    @Scheduled(fixedDelay = 60000)
    public void recover() {
        importItemRepository.findUnfinishedIds().forEach(this::rollback);
    }

    private void rollback(Integer id) {
        try {
            importService.recordFailedImport(id);
        } catch (RuntimeException e) {
            log.warn("Cannot roll back import {}", id, e);
        }
    }
}
