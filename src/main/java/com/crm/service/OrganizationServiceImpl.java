package com.crm.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.crm.dto.OrganizationRequest;
import com.crm.dto.OrganizationResponse;
import com.crm.entity.Organization;
import com.crm.entity.OrganizationUser;
import com.crm.entity.User;
import com.crm.exception.ResourceNotFoundException;
import com.crm.repository.OrganizationRepository;
import com.crm.repository.UserRepository;
import com.crm.util.OrganizationMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrganizationServiceImpl implements OrganizationService {

    private final OrganizationRepository repository;
    private final UserRepository userRepository;

    @Override
    public OrganizationResponse create(OrganizationRequest request) {

        Organization org = OrganizationMapper.toEntity(request);

        // 🔥 Create user manually
        OrganizationUser user = new OrganizationUser();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword()); // if using
        user.setRole("ORG_ADMIN");

        // 🔥 Set relationship (IMPORTANT)
        user.setOrganization(org);

        // 🔥 Add user into org list
        org.setUsers(List.of(user));

        // SAVE
        Organization saved = repository.save(org);

        return OrganizationMapper.toResponse(saved);
    }

    @Override
    public OrganizationResponse update(Long id, OrganizationRequest request) {
        Organization existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        Organization updated = OrganizationMapper.toEntity(request);
        updated.setId(existing.getId());

        return OrganizationMapper.toResponse(repository.save(updated));
    }

    @Override
    public OrganizationResponse getById(Long id) {
        Organization org = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        return OrganizationMapper.toResponse(org);
    }

//    @Override
//    public List<OrganizationResponse> getAll() {
//        return repository.findAll()
//                .stream()
//                .map(OrganizationMapper::toResponse)
//                .toList();
//    }
    @Override
    public List<OrganizationResponse> getAll(
            Authentication authentication
    ) {

        User user = userRepository.findByUsername(
                authentication.getName()
        ).orElseThrow(() ->
                new RuntimeException("User not found"));

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin"));

        if (isAdmin) {

            return repository.findAll()
                    .stream()
                    .map(OrganizationMapper::toResponse)
                    .toList();
        }

        if (user.getOrganization() == null) {
            throw new RuntimeException(
                    "Organization not assigned to user"
            );
        }

        return List.of(
                OrganizationMapper.toResponse(
                        user.getOrganization()
                )
        );
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Organization not found");
        }
        repository.deleteById(id);
    }
//    @Override
//    public Page<OrganizationResponse> getOrganizations(int page, int size, String search) {
//
//        Pageable pageable = PageRequest.of(page, size);
//
//        Page<Organization> orgPage;
//
//        if (search == null || search.isEmpty()) {
//            orgPage = repository.findAll(pageable);
//        } else {
//            orgPage = repository.searchOrganizations(search, pageable);
//        }
//
//        return orgPage.map(OrganizationMapper::toResponse);
//    }
    @Override
    public Page<OrganizationResponse> getOrganizations(
            int page,
            int size,
            String search,
            Authentication authentication
    ) {

        Pageable pageable = PageRequest.of(page, size);

        User user = userRepository.findByUsername(
                authentication.getName()
        ).orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin"));

        Page<Organization> orgPage;

        if (isAdmin) {

            if (search == null || search.isEmpty()) {

                orgPage = repository.findAll(pageable);

            } else {

                orgPage = repository.searchOrganizations(
                        search,
                        pageable
                );
            }

        } else {

            if (user.getOrganization() == null) {
                throw new RuntimeException(
                        "Organization not assigned to user"
                );
            }

            Long orgId = user.getOrganization().getId();

            Organization org = repository.findById(orgId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Organization not found"));

            orgPage = new org.springframework.data.domain.PageImpl<>(
                    List.of(org),
                    pageable,
                    1
            );
        }

        return orgPage.map(
                OrganizationMapper::toResponse
        );
    }
}