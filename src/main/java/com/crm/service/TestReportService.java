package com.crm.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.crm.dto.TestReportItemResponse;
import com.crm.dto.TestReportViewResponse;
import com.crm.entity.Appointment;
import com.crm.entity.Patient;
import com.crm.entity.TestReport;
import com.crm.repository.AppointmentRepository;
import com.crm.repository.TestReportRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TestReportService {

    private final TestReportRepository repo;
    private final AppointmentRepository appointmentRepo;

    // ✅ CREATE REPORT
//    public TestReportItemResponse create(TestReportRequest req) {
//
//        Appointment appointment = appointmentRepo.findById(req.getAppointmentId())
//                .orElseThrow(() -> new RuntimeException("Appointment not found"));
//
//        TestReport report = new TestReport();
//        report.setAppointment(appointment);
//        report.setReportName(req.getReportName());
//        report.setFileUrl(req.getFileUrl());
//        report.setQcStatus("PENDING");
//        report.setUploadedAt(LocalDateTime.now());
//
//        TestReport saved = repo.save(report);
//
//        return mapItem(saved);
//    }
    public TestReportItemResponse create(Long appointmentId, String reportName, MultipartFile file,String qcStatus,
            String uploadedBy) {

        Appointment appointment = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        try {
            TestReport report = new TestReport();
            report.setAppointment(appointment);
            report.setReportName(reportName);

            // 🔥 FILE STORE
            report.setFileData(file.getBytes());
            report.setFileName(file.getOriginalFilename());
            report.setFileType(file.getContentType());

            report.setQcStatus(qcStatus);      // ✅ use frontend value
            report.setUploadedBy(uploadedBy);  // ✅ save MyLabs team
            report.setUploadedAt(LocalDateTime.now());

            return mapItem(repo.save(report));

        } catch (Exception e) {
            throw new RuntimeException("File upload failed");
        }
    }

    // ✅ GET REPORT SCREEN
    public TestReportViewResponse getByAppointment(Long appointmentId) {

        Appointment a = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        List<TestReport> reports = repo.findByAppointmentId(appointmentId);

        return mapView(a, reports);
    }

    // ✅ UPDATE QC
    public void updateQc(Long reportId, String status) {

        TestReport report = repo.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        report.setQcStatus(status);
        repo.save(report);
    }

    // ================= MAPPER =================

    private TestReportItemResponse mapItem(TestReport r) {

        return TestReportItemResponse.builder()
                .reportId(r.getId())
                .reportName(r.getReportName())
                .fileName(r.getFileName())
                .qcStatus(r.getQcStatus())
                .uploadedBy(r.getUploadedBy())
                .uploadDate(r.getUploadedAt().toString())
                .build();
    }

    private TestReportViewResponse mapView(Appointment a, List<TestReport> reports) {

        Patient p = a.getPatient();

        return TestReportViewResponse.builder()
                .appointmentId(a.getId())
                .patientName(p.getPatientName())
                .gender(p.getGender())
                .age(p.getAge())
                .mobile(p.getMobileNumber())
                .address(p.getAddress())
                .appointmentTime(a.getVisitTime() != null ? a.getVisitTime().toString() : null)
                .reports(reports.stream().map(this::mapItem).toList())
                .build();
    }
}