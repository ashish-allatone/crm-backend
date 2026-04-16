package com.crm.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.crm.dto.PackagePriceRequest;
import com.crm.dto.PackagePriceResponse;
import com.crm.entity.Currency;
import com.crm.entity.PackagePrice;
import com.crm.repository.CurrencyRepository;
import com.crm.repository.PackagePriceRepository;
import com.crm.repository.PatientRepository;
import com.crm.repository.TestRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PackagePriceService {

    private final PackagePriceRepository repo;
    private final PatientRepository patientRepo;
    private final TestRepository testRepo;
    private final CurrencyRepository currencyRepo;

    // ✅ GET (WITH CALCULATION)
    public List<PackagePriceResponse> getByPatient(Long patientId) {

        return repo.findByPatientId(patientId)
                .stream()
                .map(p -> {

                    double rate = p.getCurrency().getRateToInr();
                    double inrPrice = p.getPrice() * rate;

                    return PackagePriceResponse.builder()
                            .testId(p.getTest().getId())
                            .testName(p.getTest().getTestName())
                            .testType(  // 🔥 ADD
                                    p.getPatient()
                                     .getTests()
                                     .stream()
                                     .filter(pt -> pt.getTest().getId().equals(p.getTest().getId()))
                                     .findFirst()
                                     .map(pt -> pt.getTestType())
                                     .orElse(null)
                                )
                                .sampleType( // 🔥 ADD
                                    p.getPatient()
                                     .getTests()
                                     .stream()
                                     .filter(pt -> pt.getTest().getId().equals(p.getTest().getId()))
                                     .findFirst()
                                     .map(pt -> pt.getSampleType())
                                     .orElse(null)
                                )
                            .price(p.getPrice())
                            .currencyId(p.getCurrency().getId()) // ✅ important
                            .currency(p.getCurrency().getCurrencyCode()) // ✅ fixed
                            .conversionRate(rate)
                            .inrPrice(inrPrice)
                            .build();
                })
                .toList();
    }

    // ✅ SAVE
    public void save(List<PackagePriceRequest> reqList) {

        List<PackagePrice> list = reqList.stream().map(r -> {

            PackagePrice p = new PackagePrice();

            p.setPatient(patientRepo.findById(r.getPatientId()).orElseThrow(() -> new RuntimeException("Patient not found")));
            p.setTest(testRepo.findById(r.getTestId()).orElseThrow(() -> new RuntimeException("Test not found")));

            Currency currency = currencyRepo.findById(r.getCurrencyId())
            		.orElseThrow(() -> new RuntimeException("Currency not found"));

            p.setCurrency(currency);
            p.setPrice(r.getPrice());

            return p;

        }).toList();

        repo.saveAll(list);
    }
}