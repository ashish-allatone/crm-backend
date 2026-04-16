package com.crm.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.crm.entity.Currency;


import java.util.Optional;

public interface CurrencyRepository extends JpaRepository<Currency, Long> {

    Optional<Currency> findByCurrencyCode(String currencyCode);
    @Query("""
		    SELECT c FROM Currency c
		    WHERE LOWER(c.currencyCode) LIKE LOWER(CONCAT('%', :search, '%'))
		       OR LOWER(c.currencyName) LIKE LOWER(CONCAT('%', :search, '%'))
		""")
		Page<Currency> searchCurrency(@Param("search") String search, Pageable pageable);
}