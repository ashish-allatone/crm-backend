package com.crm.controller.report;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crm.dto.PatientReportResponse;
import com.crm.enums.PatientReportStatus;
import com.crm.service.PatientReportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class PatientReportController {

    private final PatientReportService patientReportService;

    @GetMapping("/patients")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Patients', 'VIEW')")
    public Page<PatientReportResponse> getPatientsReport(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(required = false) String search,

            @RequestParam(defaultValue = "ALL")
            PatientReportStatus status,

            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd")
            LocalDate fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd")
            LocalDate toDate,
            
            @RequestParam(required = false)
            Long organizationId,

            Authentication authentication) {

        return patientReportService.getPatientsReport(

                page,

                size,

                search,

                status,

                fromDate,

                toDate,
                
                organizationId,

                authentication
        );
    }

}
