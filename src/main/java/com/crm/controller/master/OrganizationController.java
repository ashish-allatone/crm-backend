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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crm.dto.ApiResponse;
import com.crm.dto.OrganizationRequest;
import com.crm.dto.OrganizationResponse;
import com.crm.service.OrganizationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/organizations")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService service;

    @PostMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Organization', 'ADD')")
    public ResponseEntity<ApiResponse<OrganizationResponse>> create(
            @RequestBody OrganizationRequest request) {

        return ResponseEntity.ok(ApiResponse.<OrganizationResponse>builder()
                .success(true)
                .message("Organization created successfully")
                .data(service.create(request))
                .build());
    }

    @GetMapping("/all")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Organization', 'VIEW')")
    public ResponseEntity<ApiResponse<List<OrganizationResponse>>> getAll(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.<List<OrganizationResponse>>builder()
                .success(true)
                .message("Organization list fetched")
                .data(service.getAll(authentication))
                .build());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Organization', 'VIEW')")
    public ResponseEntity<ApiResponse<OrganizationResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<OrganizationResponse>builder()
                .success(true)
                .message("Organization fetched")
                .data(service.getById(id))
                .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Organization', 'EDIT')")
    public ResponseEntity<ApiResponse<OrganizationResponse>> update(
            @PathVariable Long id,
            @RequestBody OrganizationRequest request) {

        return ResponseEntity.ok(ApiResponse.<OrganizationResponse>builder()
                .success(true)
                .message("Organization updated successfully")
                .data(service.update(id, request))
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Organization', 'EDIT')")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Organization deleted successfully")
                .data("Deleted")
                .build());
    }
    @GetMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Organization', 'VIEW')")
    public ResponseEntity<?> getOrganizations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String search,
            Authentication authentication
    ) {
        return ResponseEntity.ok(service.getOrganizations(page, size, search,authentication));
    }
}