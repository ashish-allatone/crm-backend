package com.crm.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.entity.PatientTest;

public interface PatientTestRepository
        extends JpaRepository<PatientTest, Long> {
}
