package com.crm.service;

import com.crm.dto.*;
import java.util.List;

import org.springframework.data.domain.Page;

public interface ServiceProviderService {

    ServiceProviderResponse create(ServiceProviderRequest request);

    ServiceProviderResponse update(Long id, ServiceProviderRequest request);

    ServiceProviderResponse getById(Long id);

    List<ServiceProviderResponse> getAll();

    void delete(Long id);
    
    Page<ServiceProviderResponse> getServiceProvider(int page, int size, String search);
}