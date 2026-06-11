package com.crm.controller.master;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crm.dto.DiagnosticCenterRequest;
import com.crm.repository.DiagnosticCenterRepository;
import com.crm.service.DiagnosticCenterService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/dc")
@RequiredArgsConstructor
public class DiagnosticCenterController {

    private final DiagnosticCenterRepository repo;
    
    private final DiagnosticCenterService service;

    @GetMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Diagnostic Center', 'VIEW')")
    public ResponseEntity<?> getDiagnosticCenters(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "") String search
    ) {

        return ResponseEntity.ok(
                service.getDiagnosticCenters(page, size, search)
        );
    }
    
    @PostMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Diagnostic Center', 'ADD')")
    public ResponseEntity<?> create(

            @RequestBody
            DiagnosticCenterRequest request
    ) {

        return ResponseEntity.ok(
                service.create(request)
        );
    }
    
    @GetMapping("/{id}")
    @PreAuthorize(
        "@permissionService.hasPermission(authentication, 'Diagnostic Center', 'VIEW')"
    )
    public ResponseEntity<?> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                service.getById(id)
        );
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Diagnostic Center', 'EDIT')")
    public ResponseEntity<?> update(

            @PathVariable Long id,

            @RequestBody
            DiagnosticCenterRequest request
    ) {

        return ResponseEntity.ok(
                service.update(id, request)
        );
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize(
        "@permissionService.hasPermission(authentication, 'Diagnostic Center', 'EDIT')"
    )
    public ResponseEntity<?> delete(
            @PathVariable Long id
    ) {

        service.delete(id);

        return ResponseEntity.ok(
                "Diagnostic Center deleted successfully"
        );
    }
}
