package com.crm.service;

import com.crm.dto.*;
import java.util.List;

import org.springframework.data.domain.Page;

public interface TestService {

    TestResponse create(TestRequest request);

    TestResponse update(Long id, TestRequest request);

    TestResponse getById(Long id);

    List<TestResponse> getAll();

    void delete(Long id);
    
    Page<TestResponse> getTests(int page, int size, String search);
}