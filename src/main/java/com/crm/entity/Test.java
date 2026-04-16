package com.crm.entity;

import jakarta.persistence.Column;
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
@Table(name = "tests")
@Getter @Setter
public class Test {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String testName;
    private String shortName;
    private String testCode;

    private Boolean profileTest;

    private String testType;
    private String sampleType;
    private String testCategory;

    @Column(length = 1000)
    private String description;

    @ManyToOne
    @JoinColumn(name = "organization_id")
    private Organization organization;
    
    
}