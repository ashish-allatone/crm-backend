package com.crm.controller.permission;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crm.dto.ApiResponse;
import com.crm.dto.RolePermissionRequest;
import com.crm.entity.Permission;
import com.crm.service.PermissionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/crm/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService service;

    @PostMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Roles', 'EDIT')")
    public ResponseEntity<ApiResponse<String>> save(@RequestBody RolePermissionRequest req,Authentication auth) {

        service.savePermissions(req,auth);

        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Permissions saved successfully")
                .data("Saved")
                .build()
        );
    }

    @GetMapping("/{roleId}")
//    @PreAuthorize("@permissionService.hasPermission(authentication, 'Roles', 'VIEW')")
    public ResponseEntity<ApiResponse<List<Permission>>> get(@PathVariable Long roleId) {

        return ResponseEntity.ok(
            ApiResponse.<List<Permission>>builder()
                .success(true)
                .message("Permissions fetched")
                .data(service.getByRole(roleId))
                .build()
        );
    }
}
