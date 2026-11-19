package com.crm.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.crm.entity.Appointment;
import com.crm.enums.AppointmentOutcome;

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
    
//    @Query("""
//    	    SELECT a FROM Appointment a
//    	    JOIN FETCH a.patient p
//    	    LEFT JOIN FETCH a.organization o
//    	    LEFT JOIN FETCH a.serviceProvider sp
//    	    LEFT JOIN FETCH p.insurance i
//    	    WHERE a.visitDate = :date
//    	""")
//    	Page<Appointment> findTodayAppointmentsPage(LocalDate date, Pageable pageable);
    
    @Query("""
    	    SELECT a FROM Appointment a
    	    JOIN FETCH a.patient p
    	    LEFT JOIN FETCH a.organization o
    	    LEFT JOIN FETCH a.serviceProvider sp
    	    LEFT JOIN FETCH p.insurance i
    	    WHERE a.visitDate = :date
    	      AND (
    	          a.appointmentOutcome IS NULL
    	          OR a.appointmentOutcome <> :outcome
    	      )
    	""")
    	Page<Appointment> findTodayAppointmentsPage(
    	        @Param("date") LocalDate date,
    	        @Param("outcome") AppointmentOutcome outcome,
    	        Pageable pageable
    	);
    
    
//    @Query("""
//    	    SELECT a FROM Appointment a
//    	    JOIN FETCH a.patient p
//    	    LEFT JOIN FETCH a.organization o
//    	    LEFT JOIN FETCH a.serviceProvider sp
//    	    LEFT JOIN FETCH p.insurance i
//    	    WHERE a.visitDate > :date
//    	""")
//    	Page<Appointment> findUpcomingAppointmentsPage(LocalDate date, Pageable pageable);
    
    @Query("""
    	    SELECT a FROM Appointment a
    	    JOIN FETCH a.patient p
    	    LEFT JOIN FETCH a.organization o
    	    LEFT JOIN FETCH a.serviceProvider sp
    	    LEFT JOIN FETCH p.insurance i
    	    WHERE a.visitDate > :date
    	      AND (
    	          a.appointmentOutcome IS NULL
    	          OR a.appointmentOutcome <> :outcome
    	      )
    	""")
    	Page<Appointment> findUpcomingAppointmentsPage(
    	        @Param("date") LocalDate date,
    	        @Param("outcome") AppointmentOutcome outcome,
    	        Pageable pageable
    	);
    
    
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
    
    Optional<Appointment> findByTpaCode(String tpaCode);
    
    Optional<Appointment> findByApplicationNumberAndTpaCode(
            String applicationNumber,
            String tpaCode
    );
    
    Page<Appointment> findByOrganizationId(Long organizationId, Pageable pageable);
    
    boolean existsByPatientId(Long patientId);
    
    long countByOrganizationId(Long organizationId);
    
    Page<Appointment> findByAppointmentOutcome(
            AppointmentOutcome appointmentOutcome,
            Pageable pageable
    );

    Page<Appointment> findByOrganizationIdAndAppointmentOutcome(
            Long organizationId,
            AppointmentOutcome appointmentOutcome,
            Pageable pageable
    );
    
 // ===============================
 // TODAY APPOINTMENTS - ORGANIZATION
 // ===============================

 Page<Appointment> findByOrganizationIdAndVisitDate(
         Long organizationId,
         LocalDate visitDate,
         Pageable pageable
 );

 // ===============================
 // UPCOMING APPOINTMENTS - ORGANIZATION
 // ===============================

 Page<Appointment> findByOrganizationIdAndVisitDateAfter(
         Long organizationId,
         LocalDate visitDate,
         Pageable pageable
 );
 
 @Query("""
		    SELECT a FROM Appointment a
		    WHERE a.appointmentOutcome IS NULL
		       OR a.appointmentOutcome <> :outcome
		""")
		Page<Appointment> findAllExceptOutcome(
		        @Param("outcome") AppointmentOutcome outcome,
		        Pageable pageable
		);
 
 @Query("""
		    SELECT a FROM Appointment a
		    WHERE a.organization.id = :organizationId
		      AND (
		          a.appointmentOutcome IS NULL
		          OR a.appointmentOutcome <> :outcome
		      )
		""")
		Page<Appointment> findByOrganizationIdExceptOutcome(
		        @Param("organizationId") Long organizationId,
		        @Param("outcome") AppointmentOutcome outcome,
		        Pageable pageable
		);
 
 @Query("""
		    SELECT a FROM Appointment a
		    JOIN FETCH a.patient p
		    LEFT JOIN FETCH a.organization o
		    LEFT JOIN FETCH a.serviceProvider sp
		    LEFT JOIN FETCH p.insurance i
		    WHERE a.organization.id = :organizationId
		      AND a.visitDate = :date
		      AND (
		          a.appointmentOutcome IS NULL
		          OR a.appointmentOutcome <> :outcome
		      )
		""")
		Page<Appointment> findByOrganizationIdAndVisitDateExceptOutcome(
		        @Param("organizationId") Long organizationId,
		        @Param("date") LocalDate date,
		        @Param("outcome") AppointmentOutcome outcome,
		        Pageable pageable
		);
 
 @Query("""
		    SELECT a FROM Appointment a
		    JOIN FETCH a.patient p
		    LEFT JOIN FETCH a.organization o
		    LEFT JOIN FETCH a.serviceProvider sp
		    LEFT JOIN FETCH p.insurance i
		    WHERE a.organization.id = :organizationId
		      AND a.visitDate > :date
		      AND (
		          a.appointmentOutcome IS NULL
		          OR a.appointmentOutcome <> :outcome
		      )
		""")
		Page<Appointment> findByOrganizationIdAndVisitDateAfterExceptOutcome(
		        @Param("organizationId") Long organizationId,
		        @Param("date") LocalDate date,
		        @Param("outcome") AppointmentOutcome outcome,
		        Pageable pageable
		);
 
 @Query("""
		    SELECT a FROM Appointment a
		    JOIN a.patient p
		    LEFT JOIN a.organization o
		    LEFT JOIN p.insurance i
		    LEFT JOIN a.diagnosticCenter dc
		    WHERE a.appointmentOutcome = :outcome
		    AND (
		        :search IS NULL
		        OR TRIM(:search) = ''

		        OR LOWER(p.patientName)
		            LIKE LOWER(CONCAT('%', :search, '%'))

		        OR p.mobileNumber
		            LIKE CONCAT('%', :search, '%')

		        OR LOWER(o.organizationName)
		            LIKE LOWER(CONCAT('%', :search, '%'))

		        OR LOWER(i.insuranceName)
		            LIKE LOWER(CONCAT('%', :search, '%'))

		        OR CAST(p.id AS string)
		            LIKE CONCAT('%', :lmNumber, '%')

		        OR LOWER(dc.name)
		            LIKE LOWER(CONCAT('%', :search, '%'))
		    )
		""")
		Page<Appointment> searchByAppointmentOutcome(
		        @Param("outcome") AppointmentOutcome outcome,
		        @Param("search") String search,
		        @Param("lmNumber") String lmNumber,
		        Pageable pageable
		);
 
 @Query("""
		    SELECT a FROM Appointment a
		    JOIN a.patient p
		    LEFT JOIN a.organization o
		    LEFT JOIN p.insurance i
		    LEFT JOIN a.diagnosticCenter dc
		    WHERE a.organization.id = :organizationId
		    AND a.appointmentOutcome = :outcome
		    AND (
		        :search IS NULL
		        OR TRIM(:search) = ''

		        OR LOWER(p.patientName)
		            LIKE LOWER(CONCAT('%', :search, '%'))

		        OR p.mobileNumber
		            LIKE CONCAT('%', :search, '%')

		        OR LOWER(o.organizationName)
		            LIKE LOWER(CONCAT('%', :search, '%'))

		        OR LOWER(i.insuranceName)
		            LIKE LOWER(CONCAT('%', :search, '%'))

		        OR CAST(p.id AS string)
		            LIKE CONCAT('%', :lmNumber, '%')

		        OR LOWER(dc.name)
		            LIKE LOWER(CONCAT('%', :search, '%'))
		    )
		""")
		Page<Appointment> searchByOrganizationIdAndAppointmentOutcome(
		        @Param("organizationId") Long organizationId,
		        @Param("outcome") AppointmentOutcome outcome,
		        @Param("search") String search,
		        @Param("lmNumber") String lmNumber,
		        Pageable pageable
		);
 
 @Query("""
		    SELECT DISTINCT a
		    FROM Appointment a
		    JOIN TestReport tr ON tr.appointment.id = a.id
		    WHERE a.organization.id = :organizationId
		      AND a.appointmentOutcome = :outcome
		      AND UPPER(tr.qcStatus) = 'APPROVED'
		""")
		Page<Appointment> findInvoiceEligibleAppointments(
		        @Param("organizationId") Long organizationId,
		        @Param("outcome") AppointmentOutcome outcome,
		        Pageable pageable
		);
 
 
 
 
 
 
}