package com.crm.controller.appointment;

import java.util.List;

import org.springframework.data.domain.Page;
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
import com.crm.dto.AppointmentListResponse;
import com.crm.dto.AppointmentRequest;
import com.crm.dto.AppointmentResponse;
import com.crm.service.AppointmentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
public class AppointmentController {

	private final AppointmentService service;

	// ✅ CREATE
	@PostMapping
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Appointment', 'ADD')")
	public ResponseEntity<ApiResponse<AppointmentResponse>> create(@RequestBody AppointmentRequest request) {

		return ResponseEntity.ok(ApiResponse.<AppointmentResponse>builder().success(true)
				.message("Appointment created successfully").data(service.create(request)).build());
	}

	// ✅ TODAY
	@GetMapping("/today")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Appointment', 'VIEW')")
	public ResponseEntity<ApiResponse<List<AppointmentListResponse>>> today() {
		return ResponseEntity.ok(ApiResponse.<List<AppointmentListResponse>>builder().success(true)
				.message("Today's appointments").data(service.getTodayAppointments()).build());
	}

	// ✅ UPCOMING
	@GetMapping("/upcoming")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Appointment', 'VIEW')")
	public ResponseEntity<ApiResponse<List<AppointmentListResponse>>> upcoming() {
		return ResponseEntity.ok(ApiResponse.<List<AppointmentListResponse>>builder().success(true)
				.message("Upcoming appointments").data(service.getUpcomingAppointments()).build());
	}

	@PutMapping("/{id}")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Appointment', 'EDIT')")
	public ResponseEntity<ApiResponse<AppointmentResponse>> update(
	        @PathVariable Long id,
	        @RequestBody AppointmentRequest request) {

	    return ResponseEntity.ok(ApiResponse.<AppointmentResponse>builder()
	            .success(true)
	            .message("Appointment updated successfully")
	            .data(service.update(id, request))
	            .build());
	}
//	@GetMapping
//	@PreAuthorize("@permissionService.hasPermission(authentication, 'Appointment', 'VIEW')")
//	public ResponseEntity<?> getAppointments(
//	        @RequestParam(defaultValue = "0") int page,
//	        @RequestParam(defaultValue = "10") int size,
//	        @RequestParam(defaultValue = "") String search,
//	        @RequestParam(required = false) String type, // TODAY / UPCOMING
//	        @RequestParam(required = false) Long organizationId
//	) {
//	    return ResponseEntity.ok(service.getAppointments(page, size, search, type,organizationId));
//	}
	@GetMapping
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Appointment', 'VIEW')")
	public ResponseEntity<?> getAppointments(
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        @RequestParam(defaultValue = "") String search,
	        @RequestParam(required = false) String type,
	        @RequestParam(required = false) Long organizationId,
	        Authentication authentication
	) {
	    return ResponseEntity.ok(
	            service.getAppointments(
	                    page,
	                    size,
	                    search,
	                    type,
	                    organizationId,
	                    authentication
	            )
	    );
	}
	
	@GetMapping("/{id}")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Appointment', 'VIEW')")
	public ResponseEntity<ApiResponse<AppointmentResponse>> getById(@PathVariable Long id) {

	    return ResponseEntity.ok(ApiResponse.<AppointmentResponse>builder()
	            .success(true)
	            .message("Appointment fetched")
	            .data(service.getById(id))
	            .build());
	}
	
	@GetMapping("/test-module")
	@PreAuthorize(
	    "@permissionService.hasPermission(authentication,'Test Result','VIEW') || " +
	    "@permissionService.hasPermission(authentication,'Test Report','VIEW')"
	)
	public ResponseEntity<ApiResponse<Page<AppointmentListResponse>>> getTestModuleAppointments(

	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        @RequestParam(required = false) String search,
	        @RequestParam(required = false) String type,
	        @RequestParam(required = false) Long organizationId,
	        Authentication authentication) {

	    return ResponseEntity.ok(

	            ApiResponse.<Page<AppointmentListResponse>>builder()

	                    .success(true)

	                    .message("Appointments fetched successfully")

	                    .data(service.getTestModuleAppointments(
	                            page,
	                            size,
	                            search,
	                            type,
	                            organizationId,
	                            authentication))

	                    .build());
	}
	
	@DeleteMapping("/{id}")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Appointment', 'EDIT')")
	public ResponseEntity<ApiResponse<String>> delete(
	        @PathVariable Long id,
	        Authentication authentication) {

	    service.delete(id, authentication);

	    return ResponseEntity.ok(
	            ApiResponse.<String>builder()
	                    .success(true)
	                    .message("Appointment deleted successfully")
	                    .build()
	    );
	}
	
	@PutMapping("/{id}/done")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Appointment', 'EDIT')")
	public ResponseEntity<ApiResponse<String>> markAppointmentDone(
	        @PathVariable Long id,
	        Authentication authentication) {

	    service.markAppointmentDone(id, authentication);

	    return ResponseEntity.ok(
	            ApiResponse.<String>builder()
	                    .success(true)
	                    .message("Appointment marked as successfully done")
	                    .data("DONE")
	                    .build()
	    );
	}
	
	@PutMapping("/{id}/not-done")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Appointment', 'EDIT')")
	public ResponseEntity<ApiResponse<String>> markAppointmentNotDone(
	        @PathVariable Long id,
	        Authentication authentication) {

	    service.markAppointmentNotDone(id, authentication);

	    return ResponseEntity.ok(
	            ApiResponse.<String>builder()
	                    .success(true)
	                    .message("Appointment marked as not done")
	                    .data("NOT_DONE")
	                    .build()
	    );
	}
	
	@PutMapping("/{id}/reschedule")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Appointment', 'EDIT')")
	public ResponseEntity<ApiResponse<AppointmentResponse>> reschedule(
	        @PathVariable Long id,
	        @RequestParam String visitDate,
	        @RequestParam String visitTime,
	        Authentication authentication) {

	    return ResponseEntity.ok(
	            ApiResponse.<AppointmentResponse>builder()
	                    .success(true)
	                    .message("Appointment rescheduled successfully")
	                    .data(
	                            service.reschedule(
	                                    id,
	                                    visitDate,
	                                    visitTime,
	                                    authentication
	                            )
	                    )
	                    .build()
	    );
	    
	    
	}
	
	@GetMapping("/invoice-eligible")
	@PreAuthorize("@permissionService.hasPermission(authentication, 'Invoice', 'ADD')")
	public ResponseEntity<ApiResponse<Page<AppointmentListResponse>>>
	getInvoiceEligibleAppointments(
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        @RequestParam(required = false) String search,
	        @RequestParam(required = false) Long organizationId,
	        Authentication authentication) {

	    return ResponseEntity.ok(
	            ApiResponse.<Page<AppointmentListResponse>>builder()
	                    .success(true)
	                    .message("Invoice eligible appointments fetched")
	                    .data(
	                            service.getInvoiceEligibleAppointments(
	                                    page,
	                                    size,
	                                    search,
	                                    organizationId,
	                                    authentication
	                            )
	                    )
	                    .build()
	    );
	}
}