package com.crm.service;


import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;

import com.crm.dto.CancelRegistrationRequest;
import com.crm.dto.PatientRequest;
import com.crm.dto.PatientResponse;

public interface PatientService {

    PatientResponse create(PatientRequest request , Authentication authentication);

    PatientResponse update(Long id, PatientRequest request , Authentication authentication);

    PatientResponse getById(Long id);

    List<PatientResponse> getAll(Authentication authentication);

//    void delete(Long id, Authentication authentication);
    void cancelRegistration(
            Long id,
            CancelRegistrationRequest request,
            Authentication authentication
    );
    
    Page<PatientResponse> getPatients(
            int page,
            int size,
            String search,
            Authentication authentication
    );
}