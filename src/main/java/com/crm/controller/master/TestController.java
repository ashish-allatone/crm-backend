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
import com.crm.dto.TestRequest;
import com.crm.dto.TestResponse;
import com.crm.service.TestService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/tests")
@RequiredArgsConstructor
public class TestController {

    private final TestService service;

//    @PostMapping
//    @PreAuthorize("@permissionService.hasPermission(authentication, 'Test Master', 'ADD')")
//    public ResponseEntity<ApiResponse<TestResponse>> create(@RequestBody TestRequest request) {
//        return ResponseEntity.ok(ApiResponse.<TestResponse>builder()
//                .success(true)
//                .message("Test created successfully")
//                .data(service.create(request))
//                .build());
//    }
    @PostMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Test Master', 'ADD')")
    public ResponseEntity<ApiResponse<TestResponse>> create(
            @RequestBody TestRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(ApiResponse.<TestResponse>builder()
                .success(true)
                .message("Test created successfully")
                .data(service.create(request, authentication))
                .build());
    }

//    @GetMapping("/all")
//    @PreAuthorize("@permissionService.hasPermission(authentication, 'Test Master', 'VIEW')")
//    public ResponseEntity<ApiResponse<List<TestResponse>>> getAll() {
//        return ResponseEntity.ok(ApiResponse.<List<TestResponse>>builder()
//                .success(true)
//                .message("Test list fetched")
//                .data(service.getAll())
//                .build());
//    }
    @GetMapping("/all")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Test Master', 'VIEW')")
    public ResponseEntity<ApiResponse<List<TestResponse>>> getAll(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                ApiResponse.<List<TestResponse>>builder()
                        .success(true)
                        .message("Test list fetched")
                        .data(service.getAll(authentication))
                        .build()
        );
    }
   

    @GetMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Test Master', 'VIEW')")
    public ResponseEntity<ApiResponse<TestResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<TestResponse>builder()
                .success(true)
                .message("Test fetched")
                .data(service.getById(id))
                .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Test Master', 'EDIT')")
    public ResponseEntity<ApiResponse<TestResponse>> update(
            @PathVariable Long id,
            @RequestBody TestRequest request, Authentication authentication) {

        return ResponseEntity.ok(ApiResponse.<TestResponse>builder()
                .success(true)
                .message("Test updated successfully")
                .data(service.update(id, request,authentication))
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Test Master', 'EDIT')")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Test deleted successfully")
                .data("Deleted")
                .build());
    }
    @GetMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Test Master', 'VIEW')")
    public ResponseEntity<?> getTests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String search,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                service.getTests(
                        page,
                        size,
                        search,
                        authentication
                )
        );
    }
}
