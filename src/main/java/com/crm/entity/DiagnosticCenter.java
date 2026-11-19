package com.crm.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "diagnostic_centers")
@Getter
@Setter
public class DiagnosticCenter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String dcCode;

    private String name;

    private String countryCode;

    private Long stateId;
    private String stateName;

    private Long districtId;
    private String districtName;

    private Long cityId;
    private String cityName;

    private Long locationId;
    private String locationName;
    @Column(nullable = true)
    private String pincode;

    private String latitude;
    private String longitude;

    @Column(columnDefinition = "TEXT")
    private String primaryAddress;

    private Boolean isHomeVisitAvailable = false;

    private Boolean isPaidHomeVisit = false;
    
    private Boolean isCentreVisitAvailable = true;

    private String dcNameWithLocation;

    private Boolean active = true;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
