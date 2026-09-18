package com.crm.controller.patient;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crm.dto.ApiResponse;
import com.crm.dto.CancelRegistrationRequest;
import com.crm.dto.PatientRequest;
import com.crm.dto.PatientResponse;
import com.crm.service.PatientService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService service;

    // ✅ CREATE
//    @PostMapping
//    @PreAuthorize("@permissionService.hasPermission(authentication, 'Patients', 'ADD')")
//    public ResponseEntity<ApiResponse<PatientResponse>> create(@RequestBody PatientRequest request) {
//        return ResponseEntity.ok(ApiResponse.<PatientResponse>builder()
//                .success(true)
//                .message("Patient created successfully")
//                .data(service.create(request))
//                .build());
//    }
    @PostMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Patients', 'ADD')")
    public ResponseEntity<ApiResponse<PatientResponse>> create(
            @RequestBody PatientRequest request,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                ApiResponse.<PatientResponse>builder()
                        .success(true)
                        .message("Patient created successfully")
                        .data(service.create(request, authentication))
                        .build()
        );
    }

    // ✅ GET ALL
//    @GetMapping("/all")
//    @PreAuthorize("@permissionService.hasPermission(authentication, 'Patients', 'VIEW')")
//    public ResponseEntity<ApiResponse<List<PatientResponse>>> getAll() {
//        return ResponseEntity.ok(ApiResponse.<List<PatientResponse>>builder()
//                .success(true)
//                .message("Patient list fetched")
//                .data(service.getAll())
//                .build());
//    }
    @GetMapping("/all")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Patients', 'VIEW')")
    public ResponseEntity<ApiResponse<List<PatientResponse>>> getAll(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                ApiResponse.<List<PatientResponse>>builder()
                        .success(true)
                        .message("Patient list fetched")
                        .data(service.getAll(authentication))
                        .build()
        );
    }

    // ✅ GET BY ID
    @GetMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Patients', 'VIEW')")
    public ResponseEntity<ApiResponse<PatientResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<PatientResponse>builder()
                .success(true)
                .message("Patient fetched")
                .data(service.getById(id))
                .build());
    }

    // ✅ UPDATE
    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Patients', 'EDIT')")
    public ResponseEntity<ApiResponse<PatientResponse>> update(
            @PathVariable Long id,
            @RequestBody PatientRequest request , Authentication authentication) {

        return ResponseEntity.ok(ApiResponse.<PatientResponse>builder()
                .success(true)
                .message("Patient updated successfully")
                .data(service.update(id, request, authentication))
                .build());
    }

    // ✅ DELETE
//    @DeleteMapping("/{id}")
//    @PreAuthorize("@permissionService.hasPermission(authentication, 'Patients', 'EDIT')")
//    public ResponseEntity<ApiResponse<String>> delete(
//            @PathVariable Long id,
//            Authentication authentication) {
//
//        service.delete(id, authentication);
//
//        return ResponseEntity.ok(
//                ApiResponse.<String>builder()
//                        .success(true)
//                        .message("Patient deleted successfully")
//                        .data("Deleted")
//                        .build()
//        );
//    }
    
    @PutMapping("/{id}/cancel-registration")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Patients', 'EDIT')")
    public ResponseEntity<ApiResponse<String>> cancelRegistration(

            @PathVariable Long id,

            @Valid
            @RequestBody CancelRegistrationRequest request,

            Authentication authentication

    ) {

        service.cancelRegistration(
                id,
                request,
                authentication
        );

        return ResponseEntity.ok(

                ApiResponse.<String>builder()

                        .success(true)

                        .message("Patient cancelled successfully.")

                        .data("SUCCESS")

                        .build()

        );

    }
    
    
//    @PreAuthorize("@permissionService.hasPermission(authentication, 'Patients', 'VIEW')")
//    @GetMapping
//    public ResponseEntity<?> getPatients(
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size,
//            @RequestParam(defaultValue = "") String search
//    ) {
//        return ResponseEntity.ok(service.getPatients(page, size, search));
//    }
    @GetMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Patients', 'VIEW')")
    public ResponseEntity<?> getPatients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String search,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                service.getPatients(
                        page,
                        size,
                        search,
                        authentication
                )
        );
    }
}