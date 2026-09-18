package com.crm.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "test_reports")
@Getter @Setter
public class TestReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔗 Appointment
    @ManyToOne
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    private String reportName; // ALL REPORTS

    private String fileUrl; // stored file path
    
    // 🔥 NEW FILE STORAGE
    @Lob
    @Column(name = "file_data", columnDefinition = "LONGBLOB")
    private byte[] fileData;

    private String fileName;
    private String fileType;

    private String qcStatus; // PENDING / APPROVED / REJECTED

    private String uploadedBy;

    private LocalDateTime uploadedAt;
    
    private LocalDateTime qcApprovedDate;
}