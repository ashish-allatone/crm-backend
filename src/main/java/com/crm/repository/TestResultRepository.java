package com.crm.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.crm.entity.TestResult;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {

    List<TestResult> findByAppointmentId(Long appointmentId);
    Optional<TestResult> findByAppointmentIdAndTestId(Long appointmentId, Long testId);
    
    @Modifying
    @Transactional
    @Query("delete from TestResult t where t.appointment.id = :appointmentId")
    void deleteByAppointmentId(Long appointmentId);
    
    boolean existsByAppointmentId(Long appointmentId);
    
}