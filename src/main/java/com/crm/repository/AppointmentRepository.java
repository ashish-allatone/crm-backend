package com.crm.repository;

import com.crm.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // ✅ Today Appointments
    @Query("SELECT a FROM Appointment a " +
           "JOIN FETCH a.patient p " +
           "LEFT JOIN FETCH a.organization o " +
           "LEFT JOIN FETCH a.serviceProvider sp " +
           "LEFT JOIN FETCH p.insurance i " +
           "WHERE a.visitDate = :date")
    List<Appointment> findTodayAppointments(LocalDate date);

    // ✅ Upcoming Appointments
    @Query("SELECT a FROM Appointment a " +
           "JOIN FETCH a.patient p " +
           "LEFT JOIN FETCH a.organization o " +
           "LEFT JOIN FETCH a.serviceProvider sp " +
           "LEFT JOIN FETCH p.insurance i " +
           "WHERE a.visitDate > :date")
    List<Appointment> findUpcomingAppointments(LocalDate date);
    
    @Query("""
    	    SELECT a FROM Appointment a
    	    JOIN FETCH a.patient p
    	    LEFT JOIN FETCH a.organization o
    	    LEFT JOIN FETCH a.serviceProvider sp
    	    LEFT JOIN FETCH p.insurance i
    	    WHERE a.visitDate = :date
    	""")
    	Page<Appointment> findTodayAppointmentsPage(LocalDate date, Pageable pageable);
    @Query("""
    	    SELECT a FROM Appointment a
    	    JOIN FETCH a.patient p
    	    LEFT JOIN FETCH a.organization o
    	    LEFT JOIN FETCH a.serviceProvider sp
    	    LEFT JOIN FETCH p.insurance i
    	    WHERE a.visitDate > :date
    	""")
    	Page<Appointment> findUpcomingAppointmentsPage(LocalDate date, Pageable pageable);
    @Query("""
    	    SELECT DISTINCT a FROM Appointment a
    	    JOIN FETCH a.patient p
    	    LEFT JOIN FETCH p.tests pt
    	    LEFT JOIN FETCH pt.test t
    	    LEFT JOIN FETCH a.organization o
    	    LEFT JOIN FETCH a.serviceProvider sp
    	    WHERE a.id = :id
    	""")
    	Optional<Appointment> findByIdWithTests(@Param("id") Long id);
    Optional<Appointment> findByApplicationNumber(
            String applicationNumber
    );
    Page<Appointment> findByOrganizationId(Long organizationId, Pageable pageable);
    
    boolean existsByPatientId(Long patientId);
}