package com.crm.util;

import com.crm.dto.*;
import com.crm.entity.Currency;

public class CurrencyMapper {

    public static Currency toEntity(CurrencyRequest req) {
        Currency c = new Currency();

        c.setCurrencyCode(req.getCurrencyCode());
        c.setCurrencyName(req.getCurrencyName());
        c.setRateToInr(req.getRateToInr());
        c.setIsActive(req.getIsActive() != null ? req.getIsActive() : true);

        return c;
    }

    public static CurrencyResponse toResponse(Currency c) {
        return CurrencyResponse.builder()
                .id(c.getId())
                .currencyCode(c.getCurrencyCode())
                .currencyName(c.getCurrencyName())
                .rateToInr(c.getRateToInr())
                .isActive(c.getIsActive())
                .build();
    }
}