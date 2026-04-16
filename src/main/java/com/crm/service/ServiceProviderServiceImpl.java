package com.crm.service;

import com.crm.dto.*;
import com.crm.entity.*;
import com.crm.exception.ResourceNotFoundException;
import com.crm.repository.*;

import com.crm.util.ServiceProviderMapper;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceProviderServiceImpl implements ServiceProviderService {

    private final ServiceProviderRepository spRepo;
    private final ServiceProviderUserRepository userRepo;

    @Override
    public ServiceProviderResponse create(ServiceProviderRequest request) {

        // 1️⃣ Save Service Provider
        ServiceProvider sp = ServiceProviderMapper.toEntity(request);
        ServiceProvider saved = spRepo.save(sp);

        // 2️⃣ Create Login User (🔥 AUTO CREATE)
        ServiceProviderUser user = new ServiceProviderUser();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword()); // ⚠️ encode later
        user.setProvider(saved);

        userRepo.save(user);

        return ServiceProviderMapper.toResponse(saved);
    }

    @Override
    public ServiceProviderResponse update(Long id, ServiceProviderRequest request) {

        ServiceProvider existing = spRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service Provider not found"));

        ServiceProvider updated = ServiceProviderMapper.toEntity(request);
        updated.setId(existing.getId());

        return ServiceProviderMapper.toResponse(spRepo.save(updated));
    }

    @Override
    public ServiceProviderResponse getById(Long id) {
        return spRepo.findById(id)
                .map(ServiceProviderMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Service Provider not found"));
    }

    @Override
    public List<ServiceProviderResponse> getAll() {
        return spRepo.findAll()
                .stream()
                .map(ServiceProviderMapper::toResponse)
                .toList();
    }

    @Override
    public void delete(Long id) {
        if (!spRepo.existsById(id)) {
            throw new ResourceNotFoundException("Service Provider not found");
        }
        spRepo.deleteById(id);
    }
    
    @Override
    public Page<ServiceProviderResponse> getServiceProvider(int page, int size, String search) {

        Pageable pageable = PageRequest.of(page, size);

        Page<ServiceProvider> serviceProviderPage;

        if (search == null || search.isEmpty()) {
            serviceProviderPage = spRepo.findAll(pageable);
        } else {
        	serviceProviderPage = spRepo.searchServiceProvider(search, pageable);
        }

        return serviceProviderPage.map(ServiceProviderMapper::toResponse);
    }
}