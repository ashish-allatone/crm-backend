package com.crm.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.crm.enums.AppointmentOutcome;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "appointments")
@Getter
@Setter
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔗 Patient
    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    // 🔗 Organization
    @ManyToOne
    @JoinColumn(name = "organization_id")
    private Organization organization;

    // 🔗 Service Provider (optional)
    @ManyToOne
    @JoinColumn(name = "service_provider_id")
    private ServiceProvider serviceProvider;
    
    @ManyToOne
    @JoinColumn(name = "diagnostic_center_id")
    private DiagnosticCenter diagnosticCenter;

    // 📅 Appointment Info
    private LocalDate visitDate;
    private LocalTime visitTime;

    private String status; // BOOKED / COMPLETED / CANCELLED
    
    @Enumerated(EnumType.STRING)
    private AppointmentOutcome appointmentOutcome;
    
    private String mahsRequestId;
    private String tpaStatus;
    private Long tpaId;
    private String applicationNumber;

    private String visitType;

    private String hiStatus;

    private Boolean isRescheduled = false;

    private LocalDate medicalCompleteDate;

    private LocalDate reportUploadDate;

    private String medicalAddress;

    private String diagnosticCenterName;

    private String tpaCode;
    
    private String visitSlot;
    
    private LocalDateTime createdAt;
    
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
    
    
}