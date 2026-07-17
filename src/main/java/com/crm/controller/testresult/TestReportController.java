package com.crm.controller.testresult;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.crm.dto.ApiResponse;
import com.crm.dto.TestReportItemResponse;
import com.crm.dto.TestReportViewResponse;
import com.crm.entity.TestReport;
import com.crm.repository.TestReportRepository;
import com.crm.service.TestReportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/test-reports")
@RequiredArgsConstructor
public class TestReportController {

	private final TestReportService service;
	private final TestReportRepository repo;

	// ✅ CREATE REPORT
//	@PostMapping
//	public ResponseEntity<ApiResponse<TestReportItemResponse>> create(@RequestBody TestReportRequest req) {
//
//		return ResponseEntity.ok(ApiResponse.<TestReportItemResponse>builder().success(true)
//				.message("Report created successfully").data(service.create(req)).build());
//	}
	@PostMapping(consumes = "multipart/form-data")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Test Report', 'ADD')")
	public ResponseEntity<ApiResponse<TestReportItemResponse>> create(
	        @RequestParam Long appointmentId,
	        @RequestParam String reportName,
	        @RequestParam MultipartFile file,
	        @RequestParam String qcStatus,
	        @RequestParam String uploadedBy,
	        Authentication authentication
	) {
	    return ResponseEntity.ok(
	        ApiResponse.<TestReportItemResponse>builder()
	            .success(true)
	            .message("Report created successfully")
	            .data(service.create(appointmentId, reportName, file, qcStatus, uploadedBy,authentication))
	            .build()
	    );
	}
	
	@GetMapping("/file/{id}")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Test Report', 'VIEW')")
	public ResponseEntity<byte[]> getFile(@PathVariable Long id) {

	    TestReport report = repo.findById(id)
	            .orElseThrow(() -> new RuntimeException("Report not found"));

	    return ResponseEntity.ok()
	            .header("Content-Type", report.getFileType())
	            .header("Content-Disposition", "inline; filename=\"" + report.getFileName() + "\"")
	            .body(report.getFileData());
	}

	// ✅ VIEW REPORT SCREEN
	@GetMapping("/{appointmentId}")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Test Report', 'VIEW')")
	public ResponseEntity<ApiResponse<TestReportViewResponse>> get(@PathVariable Long appointmentId,Authentication authentication) {

		return ResponseEntity.ok(ApiResponse.<TestReportViewResponse>builder().success(true)
				.message("Test report fetched").data(service.getByAppointment(appointmentId,authentication)).build());
	}

	// ✅ UPDATE QC
	@PutMapping("/qc/{reportId}")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Test Report', 'EDIT')")
	public ResponseEntity<ApiResponse<String>> updateQc(@PathVariable Long reportId, @RequestParam String status,Authentication authentication) {

		service.updateQc(reportId, status,authentication);

		return ResponseEntity.ok(
				ApiResponse.<String>builder().success(true).message("QC updated successfully").data(status).build());
	}
	
	@PutMapping(value="/{reportId}", consumes = "multipart/form-data")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Test Report', 'EDIT')")
	public ResponseEntity<ApiResponse<TestReportItemResponse>> update(

	        @PathVariable Long reportId,

	        @RequestParam String reportName,

	        @RequestParam(required = false) MultipartFile file,

	        @RequestParam String qcStatus,

	        @RequestParam String uploadedBy,

	        Authentication authentication
	) {

	    return ResponseEntity.ok(

	            ApiResponse.<TestReportItemResponse>builder()

	                    .success(true)

	                    .message("Report updated successfully")

	                    .data(service.update(
	                            reportId,
	                            reportName,
	                            file,
	                            qcStatus,
	                            uploadedBy,
	                            authentication))

	                    .build());

	}
}