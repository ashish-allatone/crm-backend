package com.crm.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.crm.dto.InsuranceResponse;
import com.crm.entity.Insurance;
import com.crm.entity.Organization;
import com.crm.entity.User;
import com.crm.exception.ResourceNotFoundException;
import com.crm.repository.InsuranceRepository;
import com.crm.repository.OrganizationRepository;
import com.crm.repository.UserRepository;
import com.crm.util.InsuranceMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InsuranceServiceImpl implements InsuranceService {

    private final InsuranceRepository insuranceRepo;
    private final OrganizationRepository orgRepo;
    private final UserRepository userRepository;

    @Override
    public InsuranceResponse create(String insuranceName, Long orgId, MultipartFile file, Authentication authentication) {

//        Organization org = null;
//        if (orgId != null) {
//            org = orgRepo.findById(orgId)
//                    .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
//        }
    	User user = userRepository.findByUsername(
    	        authentication.getName()
    	).orElseThrow(() -> new RuntimeException("User not found"));

    	boolean isAdmin = user.getRoles()
    	        .stream()
    	        .anyMatch(role ->
    	                role.getName().equalsIgnoreCase("Admin")
    	        );

    	Organization org;

    	if (isAdmin) {

    	    org = orgId == null
    	            ? null
    	            : orgRepo.findById(orgId)
    	                    .orElseThrow(() ->
    	                            new ResourceNotFoundException("Organization not found"));

    	} else {

    	    if (user.getOrganization() == null) {
    	        throw new RuntimeException("Organization not assigned to user");
    	    }

    	    org = user.getOrganization();
    	}

        try {
            Insurance ins = new Insurance();
            ins.setInsuranceName(insuranceName);
            ins.setOrganization(org);
            ins.setIsActive(true);

            ins.setDocumentData(file.getBytes());
            ins.setFileName(file.getOriginalFilename());
            ins.setFileType(file.getContentType());

            return InsuranceMapper.toResponse(insuranceRepo.save(ins));

        } catch (Exception e) {
            throw new RuntimeException("File upload failed");
        }
    }

    @Override
    public InsuranceResponse update(Long id, String insuranceName, Long orgId, Boolean isActive, MultipartFile file, Authentication authentication) {

        Insurance existing = insuranceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance not found"));

//        Organization org = null;
//        if (orgId != null) {
//            org = orgRepo.findById(orgId)
//                    .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
//        }
        User user = userRepository.findByUsername(
                authentication.getName()
        ).orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin")
                );

        Organization org;

        if (isAdmin) {

            org = orgId == null
                    ? null
                    : orgRepo.findById(orgId)
                            .orElseThrow(() ->
                                    new ResourceNotFoundException("Organization not found"));

        } else {

            if (user.getOrganization() == null) {
                throw new RuntimeException("Organization not assigned to user");
            }

            org = user.getOrganization();
        }

        existing.setInsuranceName(insuranceName);
        existing.setIsActive(isActive != null ? isActive : existing.getIsActive());
        existing.setOrganization(org);

        try {
            // 🔥 IMPORTANT: file optional hai
            if (file != null && !file.isEmpty()) {
                existing.setDocumentData(file.getBytes());
                existing.setFileName(file.getOriginalFilename());
                existing.setFileType(file.getContentType());
            }
        } catch (Exception e) {
            throw new RuntimeException("File update failed");
        }

        return InsuranceMapper.toResponse(insuranceRepo.save(existing));
    }

    @Override
    public InsuranceResponse getById(Long id) {
        return insuranceRepo.findById(id)
                .map(InsuranceMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance not found"));
    }

//    @Override
//    public List<InsuranceResponse> getAll() {
//        return insuranceRepo.findAll()
//                .stream()
//                .map(InsuranceMapper::toResponse)
//                .toList();
//    }
    @Override
    public List<InsuranceResponse> getAll(
            Authentication authentication
    ) {

        User user = userRepository.findByUsername(
                authentication.getName()
        ).orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin")
                );

        List<Insurance> insurances;

        if (isAdmin) {

            insurances = insuranceRepo.findAll();

        } else {

            if (user.getOrganization() == null) {
                throw new RuntimeException(
                        "Organization not assigned to user"
                );
            }

            Long organizationId =
                    user.getOrganization().getId();

            insurances =
                    insuranceRepo.findByOrganizationId(
                            organizationId
                    );
        }

        return insurances.stream()
                .map(InsuranceMapper::toResponse)
                .toList();
    }

    @Override
    public void delete(Long id) {
        if (!insuranceRepo.existsById(id)) {
            throw new ResourceNotFoundException("Insurance not found");
        }
        insuranceRepo.deleteById(id);
    }
    
    @Override
    public Page<InsuranceResponse> getInsurances(
            int page,
            int size,
            String search,
            Authentication authentication
    ) {

        Pageable pageable = PageRequest.of(page, size);

        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin")
                );

        Page<Insurance> insurancePage;

        if (isAdmin) {

            if (search == null || search.isEmpty()) {

                insurancePage =
                        insuranceRepo.findAll(pageable);

            } else {

                insurancePage =
                        insuranceRepo.searchInsurances(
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

            Long organizationId =
                    user.getOrganization().getId();

            if (search == null || search.isEmpty()) {

                insurancePage =
                        insuranceRepo.findByOrganizationId(
                                organizationId,
                                pageable
                        );

            } else {

                insurancePage =
                        insuranceRepo.searchInsurancesByOrganization(
                                organizationId,
                                search,
                                pageable
                        );
            }
        }

        return insurancePage.map(
                InsuranceMapper::toResponse
        );
    }
    
   
}
