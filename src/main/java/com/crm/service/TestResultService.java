package com.crm.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.crm.dto.TestResultItemResponse;
import com.crm.dto.TestResultRequest;
import com.crm.dto.TestResultResponse;
import com.crm.entity.Appointment;
import com.crm.entity.Test;
import com.crm.entity.TestResult;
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
    
    public void deleteByAppointment(Long appointmentId) {

        List<TestResult> results = repo.findByAppointmentId(appointmentId);

        if (results.isEmpty()) {
            throw new RuntimeException("No test results found");
        }

        repo.deleteAll(results);
    }

    // ✅ SAVE RESULT
    public TestResultResponse save(TestResultRequest req) {

        Appointment appointment = appointmentRepo.findById(req.getAppointmentId())
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        List<TestResult> results = req.getResults().stream()

                // ✅ skip empty
                .filter(r -> r.getResultValue() != null && !r.getResultValue().isBlank())

                .map(r -> {

                    Test test = testRepo.findById(r.getTestId())
                            .orElseThrow(() -> new RuntimeException("Test not found"));

                    // 🔥 FIX: check existing
                    TestResult tr = repo
                            .findByAppointmentIdAndTestId(req.getAppointmentId(), r.getTestId())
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
        
        appointment.setTpaStatus(
        	    "MEDICAL_COMPLETED"
        	);

        	appointmentRepo.save(appointment);

        return mapResponse(appointment, results);
    }

    // ✅ GET RESULT
    public TestResultResponse getByAppointment(Long appointmentId) {

        List<TestResult> results = repo.findByAppointmentId(appointmentId);
        
        if (results.isEmpty()) {
            throw new RuntimeException("No test results found for this appointment");
        }

        Appointment appointment = results.get(0).getAppointment();

        return mapResponse(appointment, results);
    }

    private TestResultResponse mapResponse(Appointment a, List<TestResult> results) {

        return TestResultResponse.builder()
                .appointmentId(a.getId())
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