package com.crm.controller.master;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.crm.dto.ApiResponse;
import com.crm.dto.InsuranceResponse;
import com.crm.entity.Insurance;
import com.crm.exception.ResourceNotFoundException;
import com.crm.repository.InsuranceRepository;
import com.crm.service.InsuranceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/insurances")
@RequiredArgsConstructor
public class InsuranceController {

    private final InsuranceService service;
    private final InsuranceRepository insuranceRepo;


    @PostMapping(consumes = "multipart/form-data")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Insurance', 'ADD')")
    public ResponseEntity<ApiResponse<InsuranceResponse>> create(
            @RequestParam String insuranceName,
            @RequestParam(required = false) Long organizationId,
            @RequestParam MultipartFile file,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
            ApiResponse.<InsuranceResponse>builder()
                .success(true)
                .message("Insurance created successfully")
                .data(service.create(insuranceName, organizationId, file, authentication))
                .build()
        );
    }

    @GetMapping("/all")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Insurance', 'VIEW')")
    public ResponseEntity<ApiResponse<List<InsuranceResponse>>> getAll(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.<List<InsuranceResponse>>builder()
                .success(true)
                .message("Insurance list fetched")
                .data(service.getAll(authentication))
                .build());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Insurance', 'VIEW')")
    public ResponseEntity<ApiResponse<InsuranceResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<InsuranceResponse>builder()
                .success(true)
                .message("Insurance fetched")
                .data(service.getById(id))
                .build());
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Insurance', 'EDIT')")
    public ResponseEntity<ApiResponse<InsuranceResponse>> update(
            @PathVariable Long id,
            @RequestParam String insuranceName,
            @RequestParam(required = false) Long organizationId,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) MultipartFile file,
            Authentication authentication
            
    ) {
        return ResponseEntity.ok(
                ApiResponse.<InsuranceResponse>builder()
                        .success(true)
                        .message("Insurance updated successfully")
                        .data(service.update(id, insuranceName, organizationId, isActive, file , authentication))
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Insurance', 'EDIT')")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Insurance deleted successfully")
                .data("Deleted")
                .build());
    }
    @GetMapping("/file/{id}")
//    @PreAuthorize("@permissionService.hasPermission(authentication, 'Insurance', 'VIEW')")
    public ResponseEntity<byte[]> getFile(@PathVariable Long id) {

        Insurance ins = insuranceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance not found"));

        return ResponseEntity.ok()
                .header("Content-Type", ins.getFileType())
                .header("Content-Disposition", "inline; filename=\"" + ins.getFileName() + "\"")
                .body(ins.getDocumentData());
    }
//    @GetMapping
//    @PreAuthorize("@permissionService.hasPermission(authentication, 'Insurance', 'VIEW')")
//    public ResponseEntity<?> getInsurances(
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size,
//            @RequestParam(defaultValue = "") String search
//    ) {
//        return ResponseEntity.ok(service.getInsurances(page, size, search));
//    }
    @GetMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Insurance', 'VIEW')")
    public ResponseEntity<?> getInsurances(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String search,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                service.getInsurances(
                        page,
                        size,
                        search,
                        authentication
                )
        );
    }
}