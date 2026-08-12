package com.crm.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.crm.dto.TestResultItemResponse;
import com.crm.dto.TestResultRequest;
import com.crm.dto.TestResultResponse;
import com.crm.entity.Appointment;
import com.crm.entity.Test;
import com.crm.entity.TestResult;
import com.crm.entity.User;
import com.crm.enums.AppointmentOutcome;
import com.crm.repository.AppointmentRepository;
import com.crm.repository.TestRepository;
import com.crm.repository.TestResultRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TestResultService {

    private final TestResultRepository repo;
    private final AppointmentRepository appointmentRepo;
    private final TestRepository testRepo;
    private final AccessService accessService;
    
    public void deleteByAppointment(Long appointmentId,
            Authentication authentication) {

        Appointment appointment = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        User user = accessService.getLoggedInUser(authentication);

        // Admin kisi bhi organization ka delete kar sakta hai
        // Non-admin sirf apni organization ka
        if (!accessService.isAdmin(user)) {

            accessService.validateOrganization(user);

            if (!appointment.getOrganization().getId()
                    .equals(user.getOrganization().getId())) {

                throw new RuntimeException(
                        "You are not allowed to delete another organization's test results."
                );
            }
        }

        List<TestResult> results = repo.findByAppointmentId(appointmentId);

        if (results.isEmpty()) {
            throw new RuntimeException("No test results found");
        }

        repo.deleteAll(results);
    }

    public TestResultResponse save(TestResultRequest req,
            Authentication authentication) {

        Appointment appointment = appointmentRepo.findById(req.getAppointmentId())
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        User user = accessService.getLoggedInUser(authentication);

        // Admin kisi bhi organization me save kar sakta hai
        // Non-admin sirf apni organization me
        if (!accessService.isAdmin(user)) {

            accessService.validateOrganization(user);

            if (!appointment.getOrganization().getId()
                    .equals(user.getOrganization().getId())) {

                throw new RuntimeException(
                        "You are not allowed to save test results for another organization."
                );
            }
        }

        List<TestResult> results = req.getResults().stream()

                .filter(r -> r.getResultValue() != null
                        && !r.getResultValue().isBlank())

                .map(r -> {

                    Test test = testRepo.findById(r.getTestId())
                            .orElseThrow(() ->
                                    new RuntimeException("Test not found"));

                    TestResult tr = repo
                            .findByAppointmentIdAndTestId(
                                    req.getAppointmentId(),
                                    r.getTestId())
                            .orElse(new TestResult());

                    tr.setAppointment(appointment);
                    tr.setTest(test);
                    tr.setResultValue(r.getResultValue());
                    tr.setUnit(r.getUnit());
                    tr.setReferenceRange(r.getReferenceRange());
                    tr.setRemarks(r.getRemarks());
                    tr.setStatus("COMPLETED");

                    return tr;

                }).toList();

        repo.saveAll(results);

        appointment.setTpaStatus("MEDICAL_COMPLETED");

        appointmentRepo.save(appointment);

        return mapResponse(appointment, results);
    }

    // ✅ GET RESULT
//    public TestResultResponse getByAppointment(Long appointmentId,
//            Authentication authentication) {
//
//        List<TestResult> results = repo.findByAppointmentId(appointmentId);
//
//        if (results.isEmpty()) {
//            throw new RuntimeException(
//                    "No test results found for this appointment");
//        }
//
//        Appointment appointment = results.get(0).getAppointment();
//
//        User user = accessService.getLoggedInUser(authentication);
//
//        // Admin + allOrganizations user sab dekh sakte hain
//        if (!accessService.canAccessAllTestModules(user)) {
//
//            accessService.validateOrganization(user);
//
//            if (!appointment.getOrganization().getId()
//                    .equals(user.getOrganization().getId())) {
//
//                throw new RuntimeException(
//                        "You are not allowed to view another organization's test results."
//                );
//            }
//        }
//
//        return mapResponse(appointment, results);
//    }
    
    public TestResultResponse getByAppointment(
            Long appointmentId,
            Authentication authentication) {

        // ==========================================
        // 1. GET APPOINTMENT
        // ==========================================
        Appointment appointment = appointmentRepo.findById(appointmentId)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found"));


        // ==========================================
        // 2. ONLY DONE APPOINTMENT ALLOWED
        // ==========================================
        if (appointment.getAppointmentOutcome() != AppointmentOutcome.DONE) {

            throw new RuntimeException(
                    "Test result is available only for completed appointments."
            );
        }


        // ==========================================
        // 3. GET TEST RESULTS
        // ==========================================
        List<TestResult> results =
                repo.findByAppointmentId(appointmentId);

        if (results.isEmpty()) {

            throw new RuntimeException(
                    "No test results found for this appointment"
            );
        }


        // ==========================================
        // 4. USER ACCESS VALIDATION
        // ==========================================
        User user =
                accessService.getLoggedInUser(authentication);


        // Admin + allOrganizations user
        // can view all organizations
        if (!accessService.canAccessAllTestModules(user)) {

            accessService.validateOrganization(user);

            if (!appointment.getOrganization().getId()
                    .equals(user.getOrganization().getId())) {

                throw new RuntimeException(
                        "You are not allowed to view another organization's test results."
                );
            }
        }


        // ==========================================
        // 5. RETURN RESPONSE
        // ==========================================
        return mapResponse(appointment, results);
    }

    private TestResultResponse mapResponse(Appointment a, List<TestResult> results) {

        return TestResultResponse.builder()
                .appointmentId(a.getId())
                .lmNo(String.format("HNC%03d", a.getPatient().getId()))
                .patientName(a.getPatient().getPatientName())
                .results(results.stream().map(r ->
                        TestResultItemResponse.builder()
                                .testName(r.getTest().getTestName())
                                .resultValue(r.getResultValue())
                                .unit(r.getUnit())
                                .referenceRange(r.getReferenceRange())
                                .remarks(r.getRemarks())
                                .build()
                ).toList())
                .build();
    }
}