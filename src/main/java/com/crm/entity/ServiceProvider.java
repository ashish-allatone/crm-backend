package com.crm.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "service_providers")
@Getter @Setter
public class ServiceProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String providerType;
    private String network;

    private LocalDate effectiveDate;
    private LocalDate terminationDate;

    private String licenseNumber;

    private String name;
    private String landlineNo;

    private String address;

    private String country;
    private String state;
    private String city;

    private String postalCode;

    @Column(length = 1000)
    private String aboutUs;

    @Column(length = 1000)
    private String specialties;

    private String contactPersonName;
    private String contactMobile;
    private String contactEmail;
}