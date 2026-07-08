package com.crm.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;

import com.crm.dto.TestRequest;
import com.crm.dto.TestResponse;

public interface TestService {

	TestResponse create(
	        TestRequest request,
	        Authentication authentication
	);

	TestResponse update(
	        Long id,
	        TestRequest request,
	        Authentication authentication
	);

    TestResponse getById(Long id);

    List<TestResponse> getAll(Authentication authentication);

    void delete(Long id);
    
    Page<TestResponse> getTests(int page, int size, String search,Authentication authentication);
}