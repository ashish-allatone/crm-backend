package com.crm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.crm.entity.InvoiceItem;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, Long> {
	@Modifying
	@Transactional
	@Query("delete from InvoiceItem i where i.appointment.id = :appointmentId")
	void deleteByAppointmentId(Long appointmentId);
}
