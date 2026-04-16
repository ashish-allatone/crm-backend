package com.crm.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "patient_tests")
@Getter
@Setter
public class PatientTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Parent
    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    // Test reference
    @ManyToOne
    @JoinColumn(name = "test_id")
    private Test test;

    private String testType;
    private String sampleType;
}