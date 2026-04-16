package com.crm.entity;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

    // 📅 Appointment Info
    private LocalDate visitDate;
    private LocalTime visitTime;

    private String status; // BOOKED / COMPLETED / CANCELLED
    
    private String mahsRequestId;
    private String tpaStatus;
    private Long tpaId;
}