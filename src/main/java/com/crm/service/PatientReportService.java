package com.crm.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;

import com.crm.dto.PatientReportResponse;
import com.crm.enums.PatientReportStatus;

public interface PatientReportService {

    Page<PatientReportResponse> getPatientsReport(

            int page,

            int size,

            String search,

            PatientReportStatus status,

            LocalDate fromDate,

            LocalDate toDate,
            
            Long organizationId,

            Authentication authentication
    );

}
