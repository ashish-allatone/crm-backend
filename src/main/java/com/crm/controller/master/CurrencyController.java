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
import com.crm.dto.CurrencyRequest;
import com.crm.dto.CurrencyResponse;
import com.crm.service.CurrencyService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/currencies")
@RequiredArgsConstructor
public class CurrencyController {

    private final CurrencyService service;

    @PostMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Currency', 'ADD')")
    public ResponseEntity<ApiResponse<CurrencyResponse>> create(@RequestBody CurrencyRequest request) {
        return ResponseEntity.ok(ApiResponse.<CurrencyResponse>builder()
                .success(true)
                .message("Currency created successfully")
                .data(service.create(request))
                .build());
    }

    @GetMapping("/all")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Currency', 'VIEW')")
    public ResponseEntity<ApiResponse<List<CurrencyResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.<List<CurrencyResponse>>builder()
                .success(true)
                .message("Currency list fetched")
                .data(service.getAll())
                .build());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Currency', 'VIEW')")
    public ResponseEntity<ApiResponse<CurrencyResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<CurrencyResponse>builder()
                .success(true)
                .message("Currency fetched")
                .data(service.getById(id))
                .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Currency', 'EDIT')")
    public ResponseEntity<ApiResponse<CurrencyResponse>> update(
            @PathVariable Long id,
            @RequestBody CurrencyRequest request) {

        return ResponseEntity.ok(ApiResponse.<CurrencyResponse>builder()
                .success(true)
                .message("Currency updated successfully")
                .data(service.update(id, request))
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Currency', 'EDIT')")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Currency deleted successfully")
                .data("Deleted")
                .build());
    }
    
    @GetMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Currency', 'VIEW')")
    public ResponseEntity<?> getCurrency(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String search
    ) {
        return ResponseEntity.ok(service.getCurrency(page, size, search));
    }
}