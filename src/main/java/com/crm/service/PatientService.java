package com.crm.service;


import com.crm.dto.PatientRequest;
import com.crm.dto.PatientResponse;

import java.util.List;

import org.springframework.data.domain.Page;

public interface PatientService {

    PatientResponse create(PatientRequest request);

    PatientResponse update(Long id, PatientRequest request);

    PatientResponse getById(Long id);

    List<PatientResponse> getAll();

    void delete(Long id);
    
    Page<PatientResponse> getPatients(int page, int size, String search);
}