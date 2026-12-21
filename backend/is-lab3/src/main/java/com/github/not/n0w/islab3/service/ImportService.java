package com.github.not.n0w.islab3.service;

import com.github.not.n0w.islab3.model.dto.ImportItemDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImportService {
    Integer prepareImport(String username);
    void importFile(MultipartFile file, Integer id);
    void recordFailedImport(Integer id);
    byte[] downloadFile(Integer id, String username);
    List<ImportItemDto> getHistoryByUsername(String username);
}
