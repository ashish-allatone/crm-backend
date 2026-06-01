package com.crm.controller.tpa;

import com.crm.service.DiagnosticCenterImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/dc")
@RequiredArgsConstructor
public class DiagnosticCenterImportController {

    private final DiagnosticCenterImportService service;

    @PostMapping("/import")
    public ResponseEntity<String> importExcel(
            @RequestParam("file") MultipartFile file
    ) {

        service.importExcel(file);

        return ResponseEntity.ok("DC Excel imported successfully");
    }
}
