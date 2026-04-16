package com.crm.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.entity.TestResult;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {

    List<TestResult> findByAppointmentId(Long appointmentId);
    Optional<TestResult> findByAppointmentIdAndTestId(Long appointmentId, Long testId);
    void deleteByAppointmentId(Long appointmentId);
}