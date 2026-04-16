package com.crm.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.entity.TestReport;

public interface TestReportRepository extends JpaRepository<TestReport, Long> {

    List<TestReport> findByAppointmentId(Long appointmentId);
}

