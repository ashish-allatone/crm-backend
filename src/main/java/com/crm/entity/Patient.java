package com.crm.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.crm.enums.PatientStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "patients")
@Getter
@Setter
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Basic Info
    private String title;

    @Column(nullable = false)
    private String patientName;

    private String gender;

    // Contact
    private String mobileCountryCode;
    private String mobileNumber;

    private String email;

    // DOB / Age
    private LocalDate dob;
    private Integer age;
    private String ageType; // YEAR / MONTH / DAY

    // Address
    private String address;

    private String country;
    private String state;
    private String city;

    // Identity
    private String nationalIdNumber;
    private String passportNumber;

    // Business Info
    private String currency;
    
    @Column(unique = true)
    private String proposalId;

    // Relations
    @ManyToOne
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @ManyToOne
    @JoinColumn(name = "insurance_id")
    private Insurance insurance;

    // 🔥 Patient Tests (Multiple)
    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PatientTest> tests;
    
    @OneToMany(mappedBy = "patient")
    private List<Appointment> appointments;

    // Audit
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Auto timestamps
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    @Builder.Default
    private PatientStatus status = PatientStatus.ACTIVE;
    
    @Column(length = 500)
    private String cancellationReason;

    private LocalDateTime cancelledAt;

    private String cancelledBy;
}