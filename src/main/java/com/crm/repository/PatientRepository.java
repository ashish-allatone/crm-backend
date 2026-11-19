package com.crm.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.crm.entity.Patient;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    // 🔍 Search by patient name
    List<Patient> findByPatientNameContainingIgnoreCase(String name);

    // 🔍 Search by mobile number
    List<Patient> findByMobileNumber(String mobileNumber);

    // 🔍 Filter by organization
    List<Patient> findByOrganizationId(Long organizationId);

    // 🔍 Filter by insurance
    List<Patient> findByInsuranceId(Long insuranceId);
    
    

    // 🔍 Combined search (name + org)
    List<Patient> findByPatientNameContainingIgnoreCaseAndOrganizationId(
            String name, Long organizationId
    );
    
    @Query("""
            SELECT p FROM Patient p
            LEFT JOIN p.organization o
            LEFT JOIN p.insurance i
            WHERE 
                LOWER(p.patientName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.mobileNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.email) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.proposalId) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.city) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.state) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.country) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(o.organizationName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(i.insuranceName) LIKE LOWER(CONCAT('%', :search, '%'))
        """)
		Page<Patient> searchPatients(@Param("search") String search, Pageable pageable);
    
    Page<Patient> findByOrganizationId(
            Long organizationId,
            Pageable pageable
    );
    
    @Query("""
            SELECT p FROM Patient p
            LEFT JOIN p.organization o
            LEFT JOIN p.insurance i
            WHERE p.organization.id = :organizationId
            AND (
                LOWER(p.patientName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.mobileNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.email) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.proposalId) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.city) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.state) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.country) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(o.organizationName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(i.insuranceName) LIKE LOWER(CONCAT('%', :search, '%'))
            )
    """)
    Page<Patient> searchPatientsByOrganization(
            @Param("organizationId") Long organizationId,
            @Param("search") String search,
            Pageable pageable
    );
    
    @Query("""
            SELECT p FROM Patient p
            LEFT JOIN p.organization o
            LEFT JOIN p.insurance i
            WHERE 
                LOWER(p.patientName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.mobileNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.email) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.proposalId) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.city) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.state) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.country) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(o.organizationName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(i.insuranceName) LIKE LOWER(CONCAT('%', :search, '%'))
        """)
    List<Patient> searchPatientsAll(
            @Param("search") String search
    );
    
    @Query("""
            SELECT p FROM Patient p
            LEFT JOIN p.organization o
            LEFT JOIN p.insurance i
            WHERE p.organization.id = :organizationId
            AND (
                LOWER(p.patientName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.mobileNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.email) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.proposalId) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.city) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.state) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.country) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(o.organizationName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(i.insuranceName) LIKE LOWER(CONCAT('%', :search, '%'))
            )
    """)
    List<Patient> searchPatientsByOrganizationAll(
            @Param("organizationId") Long organizationId,
            @Param("search") String search
    );
    
    long countByOrganizationId(Long organizationId);
    
    Optional<Patient> findByProposalId(String proposalId);

    boolean existsByProposalId(String proposalId);
    
    @Query("""
            SELECT p FROM Patient p
            WHERE p.id = :id
    """)
    Page<Patient> findByPatientId(
            @Param("id") Long id,
            Pageable pageable
    );

    @Query("""
            SELECT p FROM Patient p
            WHERE p.id = :id
            AND p.organization.id = :organizationId
    """)
    Page<Patient> findByPatientIdAndOrganization(
            @Param("id") Long id,
            @Param("organizationId") Long organizationId,
            Pageable pageable
    );
    
    @Query("""
            SELECT p FROM Patient p
            WHERE p.id = :id
            AND p.organization.id = :organizationId
    """)
    List<Patient> findByPatientIdAndOrganization(
            @Param("id") Long id,
            @Param("organizationId") Long organizationId
    );
    
    @Query("""
            SELECT p FROM Patient p
            WHERE p.id = :id
    """)
    List<Patient> findByPatientId(
            @Param("id") Long id
    );
}