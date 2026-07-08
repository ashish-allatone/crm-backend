package com.crm.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.crm.dto.TestRequest;
import com.crm.dto.TestResponse;
import com.crm.entity.Organization;
import com.crm.entity.Test;
import com.crm.entity.User;
import com.crm.exception.ResourceNotFoundException;
import com.crm.repository.OrganizationRepository;
import com.crm.repository.TestRepository;
import com.crm.repository.UserRepository;
import com.crm.util.TestMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TestServiceImpl implements TestService {

    private final TestRepository testRepo;
    private final OrganizationRepository orgRepo;
    private final UserRepository userRepository;

//    @Override
//    public TestResponse create(TestRequest request) {
//
//        Organization org = null;
//
//        if (request.getOrganizationId() != null) {
//            org = orgRepo.findById(request.getOrganizationId())
//                    .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
//        }
//
//        Test test = TestMapper.toEntity(request, org);
//
//        return TestMapper.toResponse(testRepo.save(test));
//    }
    @Override
    public TestResponse create(
            TestRequest request,
            Authentication authentication
    ) {

        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin")
                );

        Organization org = null;

        if (isAdmin) {

            if (request.getOrganizationId() != null) {

                org = orgRepo.findById(request.getOrganizationId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Organization not found"));
            }

        } else {

            if (user.getOrganization() == null) {
                throw new RuntimeException(
                        "Organization not assigned to user"
                );
            }

            // ✅ Force logged-in user's organization
            org = user.getOrganization();
        }

        Test test = TestMapper.toEntity(request, org);

        return TestMapper.toResponse(
                testRepo.save(test)
        );
    }

//    @Override
//    public TestResponse update(Long id, TestRequest request) {
//
//        Test existing = testRepo.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Test not found"));
//
//        Organization org = null;
//        if (request.getOrganizationId() != null) {
//            org = orgRepo.findById(request.getOrganizationId())
//                    .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
//        }
//
//        existing.setTestName(request.getTestName());
//        existing.setShortName(request.getShortName());
//        existing.setTestCode(request.getTestCode());
//        existing.setProfileTest(request.getProfileTest());
//        existing.setTestType(request.getTestType());
//        existing.setSampleType(request.getSampleType());
//        existing.setTestCategory(request.getTestCategory());
//        existing.setDescription(request.getDescription());
//        existing.setOrganization(org);
//
//        return TestMapper.toResponse(testRepo.save(existing));
//    }
    @Override
    public TestResponse update(
            Long id,
            TestRequest request,
            Authentication authentication
    ) {

        Test existing = testRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found"));

        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin")
                );

        Organization org;

        if (isAdmin) {

            org = request.getOrganizationId() != null
                    ? orgRepo.findById(request.getOrganizationId())
                        .orElseThrow(() ->
                            new ResourceNotFoundException("Organization not found"))
                    : null;

        } else {

            if (user.getOrganization() == null) {
                throw new RuntimeException(
                        "Organization not assigned to user"
                );
            }

            // Force user's own organization
            org = user.getOrganization();

            // Optional extra security:
            // Non-admin can edit only their organization's tests

            if (existing.getOrganization() != null
                    && !existing.getOrganization().getId()
                            .equals(org.getId())) {

                throw new RuntimeException(
                        "You are not allowed to edit this test"
                );
            }
        }

        existing.setTestName(request.getTestName());
        existing.setShortName(request.getShortName());
        existing.setTestCode(request.getTestCode());
        existing.setProfileTest(request.getProfileTest());
        existing.setTestType(request.getTestType());
        existing.setSampleType(request.getSampleType());
        existing.setTestCategory(request.getTestCategory());
        existing.setDescription(request.getDescription());

        existing.setOrganization(org);

        return TestMapper.toResponse(
                testRepo.save(existing)
        );
    }

    @Override
    public TestResponse getById(Long id) {
        return testRepo.findById(id)
                .map(TestMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found"));
    }

//    @Override
//    public List<TestResponse> getAll() {
//        return testRepo.findAll()
//                .stream()
//                .map(TestMapper::toResponse)
//                .toList();
//    }
    
    @Override
    public List<TestResponse> getAll(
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

        List<Test> tests;

        if (isAdmin) {

            tests = testRepo.findAll();

        } else {

            if (user.getOrganization() == null) {
                throw new RuntimeException(
                        "Organization not assigned to user"
                );
            }

            Long organizationId =
                    user.getOrganization().getId();

            tests = testRepo.findByOrganizationId(
                    organizationId
            );
        }

        return tests.stream()
                .map(TestMapper::toResponse)
                .toList();
    }
   

    @Override
    public void delete(Long id) {
        if (!testRepo.existsById(id)) {
            throw new ResourceNotFoundException("Test not found");
        }
        testRepo.deleteById(id);
    }
//    @Override
//    public Page<TestResponse> getTests(int page, int size, String search) {
//
//        Pageable pageable = PageRequest.of(page, size);
//
//        Page<Test> testPage;
//
//        if (search == null || search.isEmpty()) {
//        	testPage = testRepo.findAll(pageable);
//        } else {
//        	testPage = testRepo.searchTests(search, pageable);
//        }
//
//        return testPage.map(TestMapper::toResponse);
//    }
    @Override
    public Page<TestResponse> getTests(
            int page,
            int size,
            String search,
            Authentication authentication
    ) {

        Pageable pageable = PageRequest.of(page, size);

        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ ADMIN CAN SEE ALL TESTS
        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin")
                );

        Page<Test> testPage;

        if (isAdmin) {

            if (search == null || search.isEmpty()) {

                testPage = testRepo.findAll(pageable);

            } else {

                testPage = testRepo.searchTests(
                        search,
                        pageable
                );
            }

        } else {

            // ✅ NON-ADMIN USERS -> ONLY THEIR ORGANIZATION

            if (user.getOrganization() == null) {
                throw new RuntimeException(
                        "Organization not assigned to user"
                );
            }

            Long organizationId =
                    user.getOrganization().getId();

            if (search == null || search.isEmpty()) {

                testPage =
                        testRepo.findByOrganizationId(
                                organizationId,
                                pageable
                        );

            } else {

                testPage =
                        testRepo.searchTestsByOrganization(
                                organizationId,
                                search,
                                pageable
                        );
            }
        }

        return testPage.map(TestMapper::toResponse);
    }
}