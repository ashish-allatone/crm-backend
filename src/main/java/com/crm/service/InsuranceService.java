package com.crm.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;

import com.crm.dto.InsuranceResponse;

public interface InsuranceService {

	InsuranceResponse create(String insuranceName, Long orgId, MultipartFile file ,  Authentication authentication);

	InsuranceResponse update(Long id, String insuranceName, Long orgId, Boolean isActive, MultipartFile file, Authentication authentication);

    InsuranceResponse getById(Long id);

    List<InsuranceResponse> getAll(Authentication authentication);

    void delete(Long id);
    
    Page<InsuranceResponse> getInsurances(
            int page,
            int size,
            String search,
            Authentication authentication
    );
}