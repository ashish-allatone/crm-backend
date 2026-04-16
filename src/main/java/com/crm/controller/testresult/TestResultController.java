package com.crm.controller.testresult;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crm.dto.ApiResponse;
import com.crm.dto.TestResultRequest;
import com.crm.dto.TestResultResponse;
import com.crm.service.TestResultService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test-results")
@RequiredArgsConstructor
public class TestResultController {

    private final TestResultService service;

    // ✅ SAVE RESULT
    @PostMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Test Result', 'ADD')")
    public ResponseEntity<ApiResponse<TestResultResponse>> save(@RequestBody TestResultRequest req) {

        return ResponseEntity.ok(ApiResponse.<TestResultResponse>builder()
                .success(true)
                .message("Test result saved")
                .data(service.save(req))
                .build());
    }

    // ✅ GET RESULT
    @GetMapping("/{appointmentId}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Test Result', 'VIEW')")
    public ResponseEntity<ApiResponse<TestResultResponse>> get(@PathVariable Long appointmentId) {

        return ResponseEntity.ok(ApiResponse.<TestResultResponse>builder()
                .success(true)
                .message("Test result fetched")
                .data(service.getByAppointment(appointmentId))
                .build());
    }
    @DeleteMapping("/{appointmentId}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Test Result', 'EDIT')")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long appointmentId) {

        service.deleteByAppointment(appointmentId);

        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Test result deleted successfully")
                .build());
    }
}