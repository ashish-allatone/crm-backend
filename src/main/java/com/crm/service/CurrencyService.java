package com.crm.service;

import com.crm.dto.*;
import java.util.List;

import org.springframework.data.domain.Page;

public interface CurrencyService {

    CurrencyResponse create(CurrencyRequest request);

    CurrencyResponse update(Long id, CurrencyRequest request);

    CurrencyResponse getById(Long id);

    List<CurrencyResponse> getAll();

    void delete(Long id);
    
    Page<CurrencyResponse> getCurrency(int page, int size, String search);
}