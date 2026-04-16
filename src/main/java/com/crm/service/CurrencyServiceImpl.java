package com.crm.service;

import com.crm.dto.*;
import com.crm.entity.Currency;

import com.crm.exception.ResourceNotFoundException;
import com.crm.repository.CurrencyRepository;
import com.crm.util.CurrencyMapper;


import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CurrencyServiceImpl implements CurrencyService {

    private final CurrencyRepository repository;

    @Override
    public CurrencyResponse create(CurrencyRequest request) {

        // 🔥 prevent duplicate currency code
        repository.findByCurrencyCode(request.getCurrencyCode())
                .ifPresent(c -> {
                    throw new RuntimeException("Currency already exists");
                });

        Currency currency = CurrencyMapper.toEntity(request);

        return CurrencyMapper.toResponse(repository.save(currency));
    }

    @Override
    public CurrencyResponse update(Long id, CurrencyRequest request) {

        Currency existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Currency not found"));

        existing.setCurrencyCode(request.getCurrencyCode());
        existing.setCurrencyName(request.getCurrencyName());
        existing.setRateToInr(request.getRateToInr());
        existing.setIsActive(request.getIsActive());

        return CurrencyMapper.toResponse(repository.save(existing));
    }

    @Override
    public CurrencyResponse getById(Long id) {
        return repository.findById(id)
                .map(CurrencyMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Currency not found"));
    }

    @Override
    public List<CurrencyResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(CurrencyMapper::toResponse)
                .toList();
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Currency not found");
        }
        repository.deleteById(id);
    }
    @Override
    public Page<CurrencyResponse> getCurrency(int page, int size, String search) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Currency> currencyPage;

        if (search == null || search.isEmpty()) {
        	currencyPage = repository.findAll(pageable);
        } else {
        	currencyPage = repository.searchCurrency(search, pageable);
        }

        return currencyPage.map(CurrencyMapper::toResponse);
    }
}