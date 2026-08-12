package com.crm.controller.master;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crm.dto.ApiResponse;
import com.crm.dto.DashboardResponse;
import com.crm.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService service;

    @GetMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Dashboard', 'VIEW')")
    public ResponseEntity<ApiResponse<DashboardResponse>> get(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                ApiResponse.<DashboardResponse>builder()
                        .success(true)
                        .message("Dashboard data fetched")
                        .data(service.getDashboard(authentication))
                        .build()
        );
    }
}
