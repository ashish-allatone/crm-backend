package com.crm.service;

import com.crm.dto.*;
import org.springframework.data.domain.Page;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public interface InsuranceService {

	InsuranceResponse create(String insuranceName, Long orgId, MultipartFile file);

	InsuranceResponse update(Long id, String insuranceName, Long orgId, Boolean isActive, MultipartFile file);

    InsuranceResponse getById(Long id);

    List<InsuranceResponse> getAll();

    void delete(Long id);
    
    Page<InsuranceResponse> getInsurances(int page, int size, String search);
}