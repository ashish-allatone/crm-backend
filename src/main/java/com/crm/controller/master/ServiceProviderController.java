package com.crm.controller.master;

import java.util.List;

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

import com.crm.dto.ApiResponse;
import com.crm.dto.ServiceProviderRequest;
import com.crm.dto.ServiceProviderResponse;
import com.crm.service.ServiceProviderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/service-providers")
@RequiredArgsConstructor
public class ServiceProviderController {

    private final ServiceProviderService service;

    @PostMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Service Provider', 'ADD')")
    public ResponseEntity<ApiResponse<ServiceProviderResponse>> create(@RequestBody ServiceProviderRequest request) {
        return ResponseEntity.ok(ApiResponse.<ServiceProviderResponse>builder()
                .success(true)
                .message("Service Provider created successfully")
                .data(service.create(request))
                .build());
    }

    @GetMapping("/all")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Service Provider', 'VIEW')")
    public ResponseEntity<ApiResponse<List<ServiceProviderResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.<List<ServiceProviderResponse>>builder()
                .success(true)
                .message("Service Provider list fetched")
                .data(service.getAll())
                .build());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Service Provider', 'VIEW')")
    public ResponseEntity<ApiResponse<ServiceProviderResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<ServiceProviderResponse>builder()
                .success(true)
                .message("Service Provider fetched")
                .data(service.getById(id))
                .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Service Provider', 'EDIT')")
    public ResponseEntity<ApiResponse<ServiceProviderResponse>> update(
            @PathVariable Long id,
            @RequestBody ServiceProviderRequest request) {

        return ResponseEntity.ok(ApiResponse.<ServiceProviderResponse>builder()
                .success(true)
                .message("Service Provider updated successfully")
                .data(service.update(id, request))
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Service Provider', 'EDIT')")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Service Provider deleted successfully")
                .data("Deleted")
                .build());
    }
    @GetMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Service Provider', 'VIEW')")
    public ResponseEntity<?> getServiceProvider(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String search
    ) {
        return ResponseEntity.ok(service.getServiceProvider(page, size, search));
    }
}