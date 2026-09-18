package com.crm.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.crm.dto.TestReportItemResponse;
import com.crm.dto.TestReportViewResponse;
import com.crm.entity.Appointment;
import com.crm.entity.Patient;
import com.crm.entity.TestReport;
import com.crm.entity.User;
import com.crm.enums.AppointmentOutcome;
import com.crm.repository.AppointmentRepository;
import com.crm.repository.TestReportRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TestReportService {

    private final TestReportRepository repo;
    private final AppointmentRepository appointmentRepo;
    private final AccessService accessService;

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
    public TestReportItemResponse create(Long appointmentId,
            String reportName,
            MultipartFile file,
            String qcStatus,
            String uploadedBy,
            Authentication authentication) {

Appointment appointment = appointmentRepo.findById(appointmentId)
.orElseThrow(() -> new RuntimeException("Appointment not found"));

if (appointment.getAppointmentOutcome()
        != AppointmentOutcome.DONE) {

    throw new RuntimeException(
            "Test report can only be uploaded for a successfully completed appointment."
    );
}

User user = accessService.getLoggedInUser(authentication);

if (!accessService.isAdmin(user)
        && Boolean.TRUE.equals(user.getAllOrganizations())) {

    throw new RuntimeException(
        "You are not allowed to upload test reports."
    );
}

// Admin kisi bhi organization me upload kar sakta hai
// Non-admin sirf apni organization me
if (!accessService.isAdmin(user)) {

accessService.validateOrganization(user);

if (!appointment.getOrganization().getId()
.equals(user.getOrganization().getId())) {

throw new RuntimeException(
"You are not allowed to upload reports for another organization."
);
}
}

try {

TestReport report = new TestReport();
report.setAppointment(appointment);
report.setReportName(reportName);

report.setFileData(file.getBytes());
report.setFileName(file.getOriginalFilename());
report.setFileType(file.getContentType());

report.setQcStatus(qcStatus);
report.setUploadedBy(uploadedBy);
report.setUploadedAt(LocalDateTime.now());
if ("APPROVED".equalsIgnoreCase(qcStatus)) {
    report.setQcApprovedDate(LocalDateTime.now());
}

TestReport savedReport = repo.save(report);

appointment.setTpaStatus("REPORT_UPLOADED");
appointment.setReportUploadDate(LocalDate.now());

if ("APPROVED".equalsIgnoreCase(qcStatus)) {
	
	

appointment.setTpaStatus("COMPLETED");
appointment.setHiStatus("ACCEPTED");
appointment.setMedicalCompleteDate(LocalDate.now());

} else if ("RECHECK".equalsIgnoreCase(qcStatus)) {

appointment.setTpaStatus("QC_RECHECK");
appointment.setHiStatus("PENDING");

} else if ("REJECTED".equalsIgnoreCase(qcStatus)) {

appointment.setTpaStatus("QC_REJECTED");
appointment.setHiStatus("REJECTED");

} else {

appointment.setHiStatus("UNDER_REVIEW");
}

appointmentRepo.save(appointment);

return mapItem(savedReport);

} catch (Exception e) {

throw new RuntimeException("File upload failed");
}
}

    // ✅ GET REPORT SCREEN
    public TestReportViewResponse getByAppointment(Long appointmentId,
            Authentication authentication) {

Appointment appointment = appointmentRepo.findById(appointmentId)
.orElseThrow(() -> new RuntimeException("Appointment not found"));

if (appointment.getAppointmentOutcome()
        != AppointmentOutcome.DONE) {

    throw new RuntimeException(
            "Test report is available only for successfully completed appointments."
    );
}

User user = accessService.getLoggedInUser(authentication);

// Admin + allOrganizations user sab dekh sakte hain
if (!accessService.canAccessAllTestModules(user)) {

accessService.validateOrganization(user);

if (!appointment.getOrganization().getId()
.equals(user.getOrganization().getId())) {

throw new RuntimeException(
"You are not allowed to view another organization's reports."
);
}
}

List<TestReport> reports = repo.findByAppointmentId(appointmentId);

return mapView(appointment, reports);
}

    // ✅ UPDATE QC
//    public void updateQc(Long reportId, String status) {
//
//        TestReport report = repo.findById(reportId)
//                .orElseThrow(() -> new RuntimeException("Report not found"));
//
//        report.setQcStatus(status);
//
//        Appointment appointment =
//                report.getAppointment();
//
//        // ✅ APPROVED
//        if ("APPROVED".equalsIgnoreCase(status)) {
//
//            appointment.setTpaStatus(
//                    "COMPLETED"
//            );
//
//            appointment.setHiStatus(
//                    "ACCEPTED"
//            );
//
//            appointment.setMedicalCompleteDate(
//                    LocalDate.now()
//            );
//        }
//
//        // ❌ REJECTED
//        else if ("REJECTED".equalsIgnoreCase(status)) {
//
//            appointment.setTpaStatus(
//                    "REPORT_REJECTED"
//            );
//            
//            appointment.setMedicalCompleteDate(null);
//
//            appointment.setHiStatus(
//                    "REJECTED"
//            );
//        }
//
//        appointmentRepo.save(appointment);
//
//        repo.save(report);
//    }
    
    public void updateQc(Long reportId,
            String status,
            Authentication authentication) {

TestReport report = repo.findById(reportId)
   .orElseThrow(() -> new RuntimeException("Report not found"));

User user = accessService.getLoggedInUser(authentication);

// Sirf Admin ya allOrganizations user QC update kar sakta hai
if (!accessService.canUpdateQc(user)) {

throw new RuntimeException(
       "You are not allowed to update QC status."
);
}

//report.setQcStatus(status);
//
//Appointment appointment = report.getAppointment();
//
//if ("APPROVED".equalsIgnoreCase(status)) {
//
//appointment.setTpaStatus("COMPLETED");
//appointment.setHiStatus("ACCEPTED");
//appointment.setMedicalCompleteDate(LocalDate.now());
//
//} else if ("RECHECK".equalsIgnoreCase(status)) {
//
//appointment.setTpaStatus("QC_RECHECK");
//appointment.setHiStatus("PENDING");
//
//} else if ("REJECTED".equalsIgnoreCase(status)) {
//
//appointment.setTpaStatus("QC_REJECTED");
//appointment.setHiStatus("REJECTED");
//
//} else {
//
//appointment.setTpaStatus("REPORT_UPLOADED");
//appointment.setHiStatus("PENDING");
//}
//
//appointmentRepo.save(appointment);
//
//repo.save(report);
report.setQcStatus(status);

Appointment appointment = report.getAppointment();

if ("APPROVED".equalsIgnoreCase(status)) {

    report.setQcApprovedDate(LocalDateTime.now());

    appointment.setTpaStatus("COMPLETED");
    appointment.setHiStatus("ACCEPTED");
    appointment.setMedicalCompleteDate(LocalDate.now());

} else if ("RECHECK".equalsIgnoreCase(status)) {

    report.setQcApprovedDate(null);

    appointment.setTpaStatus("QC_RECHECK");
    appointment.setHiStatus("PENDING");

} else if ("REJECTED".equalsIgnoreCase(status)) {

    report.setQcApprovedDate(null);

    appointment.setTpaStatus("QC_REJECTED");
    appointment.setHiStatus("REJECTED");

} else {

    report.setQcApprovedDate(null);

    appointment.setTpaStatus("REPORT_UPLOADED");
    appointment.setHiStatus("PENDING");
}

appointmentRepo.save(appointment);
repo.save(report);


}    
    
    public TestReportItemResponse update(
            Long reportId,
            String reportName,
            MultipartFile file,
            String qcStatus,
            String uploadedBy,
            Authentication authentication) {

        TestReport report = repo.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        User user = accessService.getLoggedInUser(authentication);

        Appointment appointment = report.getAppointment();

        // ==========================
        // ADMIN
        // ==========================
        if (accessService.isAdmin(user)) {

            report.setReportName(reportName);

            if (file != null && !file.isEmpty()) {

                try {

                    report.setFileData(file.getBytes());
                    report.setFileName(file.getOriginalFilename());
                    report.setFileType(file.getContentType());

                } catch (Exception e) {

                    throw new RuntimeException("File update failed");
                }
            }

            report.setUploadedBy(uploadedBy);
            report.setQcStatus(qcStatus);
            if ("APPROVED".equalsIgnoreCase(qcStatus)) {

                if (report.getQcApprovedDate() == null) {
                    report.setQcApprovedDate(LocalDateTime.now());
                }

            } else {

                report.setQcApprovedDate(null);
            }

        }

        // ==========================
        // USER + ALL ORGANIZATION
        // ==========================
        else if (accessService.canUpdateQc(user)) {

            report.setUploadedBy(uploadedBy);
            report.setQcStatus(qcStatus);

        }

        // ==========================
        // NORMAL USER
        // ==========================
        else {

            throw new RuntimeException(
                    "You are not allowed to update this report.");
        }

        // ==========================
        // Appointment Status Update
        // ==========================

        if ("APPROVED".equalsIgnoreCase(report.getQcStatus())) {

            appointment.setTpaStatus("COMPLETED");
            appointment.setHiStatus("ACCEPTED");
            appointment.setMedicalCompleteDate(LocalDate.now());

        }

        else if ("RECHECK".equalsIgnoreCase(report.getQcStatus())) {

            appointment.setTpaStatus("QC_RECHECK");
            appointment.setHiStatus("PENDING");

        }

        else if ("REJECTED".equalsIgnoreCase(report.getQcStatus())) {

            appointment.setTpaStatus("QC_REJECTED");
            appointment.setHiStatus("REJECTED");

        }

        else {

            appointment.setTpaStatus("REPORT_UPLOADED");
            appointment.setHiStatus("UNDER_REVIEW");
        }

        appointmentRepo.save(appointment);

        return mapItem(repo.save(report));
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