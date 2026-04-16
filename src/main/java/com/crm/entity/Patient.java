package com.crm.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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
}