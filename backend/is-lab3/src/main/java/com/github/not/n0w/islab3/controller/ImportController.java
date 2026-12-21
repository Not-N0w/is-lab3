package com.github.not.n0w.islab3.controller;

import com.github.not.n0w.islab3.model.dto.ImportItemDto;
import com.github.not.n0w.islab3.service.ImportCoordinator;
import com.github.not.n0w.islab3.service.ImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
public class ImportController {
    private final ImportService importService;
    private final ImportCoordinator importCoordinator;

    @PostMapping
    public ResponseEntity<String> loadObjects(
            @RequestParam("file") MultipartFile file,
            Principal principal
    ) {
        importCoordinator.run(file, principal.getName());
        return ResponseEntity.ok("loaded successfully");
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<byte[]> download(@PathVariable("id") Integer id, Principal principal) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"import-" + id + ".yaml\"")
                .body(importService.downloadFile(id, principal.getName()));
    }

    @GetMapping("/history")
    public ResponseEntity<List<ImportItemDto>> getHistory(
            Principal principal
    ) {
        return ResponseEntity.ok(
                importService.getHistoryByUsername(principal.getName())
        );
    }

}
