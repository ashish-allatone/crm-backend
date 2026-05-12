package com.crm.controller.patient;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crm.dto.ApiResponse;
import com.crm.dto.PackagePriceRequest;
import com.crm.dto.PackagePriceResponse;
import com.crm.service.PackagePriceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/crm/package-prices")
@RequiredArgsConstructor
public class PackagePriceController {

    private final PackagePriceService service;

    // ✅ GET
    @GetMapping("/{patientId}")
    public ResponseEntity<ApiResponse<List<PackagePriceResponse>>> get(@PathVariable Long patientId) {

        return ResponseEntity.ok(ApiResponse.<List<PackagePriceResponse>>builder()
                .success(true)
                .message("Package price list fetched")
                .data(service.getByPatient(patientId))
                .build());
    }

    // ✅ SAVE
    @PostMapping
    public ResponseEntity<ApiResponse<String>> save(@RequestBody List<PackagePriceRequest> req) {

        service.save(req);

        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Package price saved successfully")
                .data("Saved")
                .build());
    }
}

//@RestController
//@RequestMapping("/crm/package-prices")
//@RequiredArgsConstructor
//public class PackagePriceController {
//
//    private final PackagePriceService service;
//
//    @GetMapping("/{patientId}")
//    public ResponseEntity<?> get(@PathVariable Long patientId) {
//        return ResponseEntity.ok(service.getByPatient(patientId));
//    }
//
//    @PostMapping
//    public ResponseEntity<?> save(@RequestBody List<PackagePriceRequest> req) {
//        service.save(req);
//        return ResponseEntity.ok("Saved");
//    }
//}
