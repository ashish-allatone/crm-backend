package com.crm.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.crm.dto.TestRequest;
import com.crm.dto.TestResponse;
import com.crm.entity.Organization;
import com.crm.entity.Test;
import com.crm.exception.ResourceNotFoundException;
import com.crm.repository.OrganizationRepository;
import com.crm.repository.TestRepository;
import com.crm.util.TestMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TestServiceImpl implements TestService {

    private final TestRepository testRepo;
    private final OrganizationRepository orgRepo;

    @Override
    public TestResponse create(TestRequest request) {

        Organization org = null;

        if (request.getOrganizationId() != null) {
            org = orgRepo.findById(request.getOrganizationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        }

        Test test = TestMapper.toEntity(request, org);

        return TestMapper.toResponse(testRepo.save(test));
    }

    @Override
    public TestResponse update(Long id, TestRequest request) {

        Test existing = testRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found"));

        Organization org = null;
        if (request.getOrganizationId() != null) {
            org = orgRepo.findById(request.getOrganizationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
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

        return TestMapper.toResponse(testRepo.save(existing));
    }

    @Override
    public TestResponse getById(Long id) {
        return testRepo.findById(id)
                .map(TestMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found"));
    }

    @Override
    public List<TestResponse> getAll() {
        return testRepo.findAll()
                .stream()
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
    @Override
    public Page<TestResponse> getTests(int page, int size, String search) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Test> testPage;

        if (search == null || search.isEmpty()) {
        	testPage = testRepo.findAll(pageable);
        } else {
        	testPage = testRepo.searchTests(search, pageable);
        }

        return testPage.map(TestMapper::toResponse);
    }
}