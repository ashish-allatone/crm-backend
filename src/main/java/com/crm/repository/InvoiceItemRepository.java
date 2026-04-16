package com.crm.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.entity.InvoiceItem;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, Long> {
}
