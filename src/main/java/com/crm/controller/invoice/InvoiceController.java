package com.crm.controller.invoice;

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
import org.springframework.web.bind.annotation.RestController;

import com.crm.dto.ApiResponse;
import com.crm.dto.InvoiceRequest;
import com.crm.dto.InvoiceResponse;
import com.crm.service.InvoiceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService service;
    
//    @GetMapping
//    @PreAuthorize("@permissionService.hasPermission(authentication, 'Invoice', 'VIEW')")
//    public ResponseEntity<ApiResponse<List<InvoiceResponse>>> getAll() {
//
//        return ResponseEntity.ok(
//                ApiResponse.<List<InvoiceResponse>>builder()
//                        .success(true)
//                        .message("Invoice list fetched")
//                        .data(service.getAll())
//                        .build()
//        );
//    }
    @GetMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Invoice', 'VIEW')")
    public ResponseEntity<ApiResponse<List<InvoiceResponse>>> getAll(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                ApiResponse.<List<InvoiceResponse>>builder()
                        .success(true)
                        .message("Invoice list fetched")
                        .data(service.getAll(authentication))
                        .build()
        );
    }

    @PostMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Invoice', 'ADD')")
    public ResponseEntity<ApiResponse<InvoiceResponse>> create(
            @RequestBody InvoiceRequest req , Authentication authentication
    ) {
        return ResponseEntity.ok(
                ApiResponse.<InvoiceResponse>builder()
                        .success(true)
                        .message("Invoice created")
                        .data(service.create(req,authentication))
                        .build()
        );
    }
    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Invoice', 'EDIT')")
    public ResponseEntity<ApiResponse<InvoiceResponse>> update(
            @PathVariable Long id,
            @RequestBody InvoiceRequest req,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                ApiResponse.<InvoiceResponse>builder()
                        .success(true)
                        .message("Invoice updated successfully")
                        .data(service.update(id, req, authentication))
                        .build()
        );
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Invoice', 'EDIT')")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id, Authentication authentication) {

        service.delete(id,authentication);

        return ResponseEntity.ok(
                ApiResponse.<String>builder()
                        .success(true)
                        .message("Invoice deleted successfully")
                        .build()
        );
    }
}
