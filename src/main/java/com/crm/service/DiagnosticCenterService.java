package com.crm.service;

import com.crm.dto.DiagnosticCenterResponse;
import org.springframework.data.domain.Page;
import com.crm.dto.DiagnosticCenterRequest;

public interface DiagnosticCenterService {

    Page<DiagnosticCenterResponse> getDiagnosticCenters(
            int page,
            int size,
            String search
    );
    
    DiagnosticCenterResponse create(
            DiagnosticCenterRequest request
    );
    
    DiagnosticCenterResponse getById(
            Long id
    );

    DiagnosticCenterResponse update(
            Long id,
            DiagnosticCenterRequest request
    );
    
    void delete(Long id);
}
