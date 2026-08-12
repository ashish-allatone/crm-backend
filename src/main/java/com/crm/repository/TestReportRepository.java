package com.crm.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.crm.entity.TestReport;

public interface TestReportRepository extends JpaRepository<TestReport, Long> {

    List<TestReport> findByAppointmentId(Long appointmentId);
    
    @Modifying
    @Transactional
    @Query("delete from TestReport t where t.appointment.id = :appointmentId")
    void deleteByAppointmentId(Long appointmentId);
    
    boolean existsByAppointmentId(Long appointmentId);

    Optional<TestReport> findTopByAppointmentIdOrderByUploadedAtDesc(Long appointmentId);
    
    @Query("""
            SELECT COUNT(tr)
            FROM TestReport tr
            WHERE tr.appointment.organization.id = :organizationId
            """)
    long countByOrganizationId(
            @Param("organizationId") Long organizationId
    );
}

