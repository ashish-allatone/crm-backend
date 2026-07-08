package com.crm.service;

import com.crm.dto.OrganizationRequest;
import com.crm.dto.OrganizationResponse;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;

public interface OrganizationService {

    OrganizationResponse create(OrganizationRequest request);

    OrganizationResponse update(Long id, OrganizationRequest request);

    OrganizationResponse getById(Long id);

    List<OrganizationResponse> getAll(Authentication authentication);

    void delete(Long id);

    Page<OrganizationResponse> getOrganizations(int page, int size, String search, Authentication authentication);
}