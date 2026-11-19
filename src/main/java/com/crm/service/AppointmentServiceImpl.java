package com.crm.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.crm.dto.AppointmentListResponse;
import com.crm.dto.AppointmentRequest;
import com.crm.dto.AppointmentResponse;
import com.crm.entity.Appointment;
import com.crm.entity.DiagnosticCenter;
import com.crm.entity.Organization;
import com.crm.entity.PackagePrice;
import com.crm.entity.Patient;
import com.crm.entity.TestReport;
import com.crm.entity.User;
import com.crm.enums.AppointmentOutcome;
import com.crm.exception.ResourceNotFoundException;
import com.crm.repository.AppointmentRepository;
import com.crm.repository.DiagnosticCenterRepository;
import com.crm.repository.InvoiceItemRepository;
import com.crm.repository.OrganizationRepository;
import com.crm.repository.PackagePriceRepository;
import com.crm.repository.PatientRepository;
import com.crm.repository.ServiceProviderRepository;
import com.crm.repository.TestReportRepository;
import com.crm.repository.TestResultRepository;
import com.crm.repository.UserRepository;
import com.crm.util.AppointmentMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository repo;
    private final PatientRepository patientRepo;
    private final PackagePriceRepository packagePriceRepo;
    private final OrganizationRepository orgRepo;
    private final ServiceProviderRepository spRepo;
    private final DiagnosticCenterRepository dcRepo;
    private final UserRepository userRepository;
    private final AccessService accessService;
    private final TestReportRepository testReportRepository;
    private final TestResultRepository testResultRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    
    
    // ✅ CREATE APPOINTMENT
    @Override
    public AppointmentResponse create(AppointmentRequest req) {

        Patient patient = patientRepo.findById(req.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        Organization org = orgRepo.findById(req.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

//        ServiceProvider sp = null;
//        if (req.getServiceProviderId() != null) {
//            sp = spRepo.findById(req.getServiceProviderId())
//                    .orElseThrow(() -> new ResourceNotFoundException("Service Provider not found"));
//        }
        
        if (repo.existsByPatientId(req.getPatientId())) {
            throw new RuntimeException(
                "Patient appointment already done earlier."
            );
        }
        DiagnosticCenter dc = null;
        

        if (req.getDiagnosticCenterId() != null) {

            dc = dcRepo.findById(req.getDiagnosticCenterId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Diagnostic Center not found"
                            ));
        }

        Appointment a = new Appointment();
        a.setPatient(patient);
        a.setOrganization(org);
//        a.setServiceProvider(sp);
        a.setDiagnosticCenter(dc);

        a.setVisitDate(LocalDate.parse(req.getVisitDate()));
        a.setVisitTime(
        	    req.getVisitSlot() != null && !req.getVisitSlot().isBlank()
        	        ? LocalTime.parse(req.getVisitSlot())
        	        : null
        	);

        a.setStatus("BOOKED");
        
        a.setApplicationNumber(
        	    "CRM-" + System.currentTimeMillis()
        	);
        
        // New fields as of case register api
        
//        a.setVisitType(req.getVisitType());
        
        String visitType = req.getVisitType();

        if (visitType == null || visitType.isBlank()) {
            throw new RuntimeException("Visit type is required");
        }

        visitType = visitType.trim().toUpperCase();

        if (!"HOME_VISIT".equals(visitType)
                && !"CENTER_VISIT".equals(visitType)) {
            throw new RuntimeException(
                    "Invalid visit type. Use HOME_VISIT or CENTER_VISIT"
            );
        }

        // Home Visit validation
        if ("HOME_VISIT".equals(visitType)) {

            if (dc != null
                    && !Boolean.TRUE.equals(dc.getIsHomeVisitAvailable())) {
                throw new RuntimeException(
                        "Selected diagnostic center does not support home visit"
                );
            }
        }

        // Centre Visit validation
        if ("CENTER_VISIT".equals(visitType)) {

            if (dc == null) {
                throw new RuntimeException(
                        "Diagnostic center is required for Centre Visit"
                );
            }

            if (!Boolean.TRUE.equals(dc.getIsCentreVisitAvailable())) {
                throw new RuntimeException(
                        "Selected diagnostic center does not support centre visit"
                );
            }
        }

        // Save validated visit type
        a.setVisitType(visitType);

        a.setVisitSlot(req.getVisitSlot());

//        a.setMedicalAddress(req.getMedicalAddress());
        if ("CENTER_VISIT".equals(visitType)) {
            a.setMedicalAddress(
                dc.getPrimaryAddress() != null
                        && !dc.getPrimaryAddress().isBlank()
                        ? dc.getPrimaryAddress()
                        : dc.getDcNameWithLocation()
            );
        } else {
            a.setMedicalAddress(null);
        }

        a.setDiagnosticCenterName(
                dc != null
                    ? dc.getDcNameWithLocation()
                    : null
        );

        a.setHiStatus("PENDING");

        a.setIsRescheduled(false);

        Appointment saved = repo.save(a);

        return AppointmentMapper.toResponse(saved);
    }

    // ✅ TODAY
//    @Override
//    public List<AppointmentListResponse> getTodayAppointments() {
//        return repo.findTodayAppointments(LocalDate.now())
//                .stream()
//                .map(AppointmentMapper::toListResponse)
//                .toList();
//    }
    
    @Override
    public List<AppointmentListResponse> getTodayAppointments() {

        return repo.findTodayAppointments(LocalDate.now())
                .stream()
                .filter(a ->
                        a.getAppointmentOutcome() == null ||
                        a.getAppointmentOutcome() != AppointmentOutcome.DONE
                )
                .map(AppointmentMapper::toListResponse)
                .toList();
    }

    // ✅ UPCOMING
//    @Override
//    public List<AppointmentListResponse> getUpcomingAppointments() {
//        return repo.findUpcomingAppointments(LocalDate.now())
//                .stream()
//                .map(AppointmentMapper::toListResponse)
//                .toList();
//    }
    
    @Override
    public List<AppointmentListResponse> getUpcomingAppointments() {

        return repo.findUpcomingAppointments(LocalDate.now())
                .stream()
                .filter(a ->
                        a.getAppointmentOutcome() == null ||
                        a.getAppointmentOutcome() != AppointmentOutcome.DONE
                )
                .map(AppointmentMapper::toListResponse)
                .toList();
    }

    @Override
    public AppointmentResponse update(Long id, AppointmentRequest req) {

        Appointment existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        Patient patient = patientRepo.findById(req.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        Organization org = orgRepo.findById(req.getOrganizationId())
                .orElseThrow(() -> new RuntimeException("Organization not found"));

//        ServiceProvider sp = null;
//        if (req.getServiceProviderId() != null) {
//            sp = spRepo.findById(req.getServiceProviderId())
//                    .orElseThrow(() -> new RuntimeException("Service Provider not found"));
//        }
        DiagnosticCenter dc = null;

        if (req.getDiagnosticCenterId() != null) {

            dc = dcRepo.findById(req.getDiagnosticCenterId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Diagnostic Center not found"
                            ));
        }

        // ================= UPDATE DB =================

//        existing.setPatient(patient);
//        existing.setOrganization(org);
////        existing.setServiceProvider(sp);
//        existing.setDiagnosticCenter(dc);
//        
//        existing.setVisitType(req.getVisitType());
//
//        existing.setVisitTime(
//        	    req.getVisitSlot() != null
//        	        ? LocalTime.parse(req.getVisitSlot())
//        	        : null
//        	);
//
//        existing.setMedicalAddress(req.getMedicalAddress());
//
//        existing.setDiagnosticCenterName(
//                dc != null ? dc.getName() : null
//        );
//
//
//        existing.setVisitDate(LocalDate.parse(req.getVisitDate()));
//        existing.setVisitTime(
//        	    req.getVisitTime() != null
//        	        ? LocalTime.parse(req.getVisitTime())
//        	        : null
//        	);
//        
//        Appointment updated = repo.save(existing);
        String visitType = req.getVisitType();

        if (visitType == null || visitType.isBlank()) {
            throw new RuntimeException("Visit type is required");
        }

        visitType = visitType.trim().toUpperCase();

        if (!"HOME_VISIT".equals(visitType)
                && !"CENTER_VISIT".equals(visitType)) {
            throw new RuntimeException(
                    "Invalid visit type. Use HOME_VISIT or CENTER_VISIT"
            );
        }

        // Validate selected visit type against DC availability
        if ("CENTER_VISIT".equals(visitType)) {

            if (dc == null) {
                throw new RuntimeException(
                        "Diagnostic center is required for Centre Visit"
                );
            }

            if (!Boolean.TRUE.equals(dc.getIsCentreVisitAvailable())) {
                throw new RuntimeException(
                        "Selected diagnostic center does not support centre visit"
                );
            }

        } else if (dc != null
                && !Boolean.TRUE.equals(dc.getIsHomeVisitAvailable())) {

            throw new RuntimeException(
                    "Selected diagnostic center does not support home visit"
            );
        }

        existing.setPatient(patient);
        existing.setOrganization(org);
        existing.setDiagnosticCenter(dc);

        existing.setVisitType(visitType);

        if ("CENTER_VISIT".equals(visitType)) {
            existing.setMedicalAddress(
                dc.getPrimaryAddress() != null
                        && !dc.getPrimaryAddress().isBlank()
                        ? dc.getPrimaryAddress()
                        : dc.getDcNameWithLocation()
            );
        } else {
            existing.setMedicalAddress(null);
        }

        existing.setDiagnosticCenterName(
                dc != null ? dc.getDcNameWithLocation() : null
        );

        existing.setVisitDate(LocalDate.parse(req.getVisitDate()));

        existing.setVisitTime(
                req.getVisitSlot() != null && !req.getVisitSlot().isBlank()
                        ? LocalTime.parse(req.getVisitSlot())
                        : null
        );

        existing.setVisitSlot(req.getVisitSlot());

        Appointment updated = repo.save(existing);

        return AppointmentMapper.toResponse(updated);

        
    }
    @Override
    public Page<AppointmentListResponse> getAppointments(int page, int size, String search, String type,Long organizationId, Authentication authentication) {

        Pageable pageable = PageRequest.of(page, size);
        LocalDate today = LocalDate.now();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin")
                );

        Page<Appointment> appointmentPage;

//        if ("TODAY".equalsIgnoreCase(type)) {
//            appointmentPage = repo.findTodayAppointmentsPage(today, pageable);
//        } 
//        else if ("UPCOMING".equalsIgnoreCase(type)) {
//            appointmentPage = repo.findUpcomingAppointmentsPage(today, pageable);
//        } 
        
//        if ("TODAY".equalsIgnoreCase(type)) {
//
//            if (isAdmin) {
//
//                if (organizationId != null) {
//
//                    appointmentPage = repo.findByOrganizationIdAndVisitDate(
//                            organizationId,
//                            today,
//                            pageable
//                    );
//
//                } else {
//
//                    appointmentPage = repo.findTodayAppointmentsPage(
//                            today,
//                            pageable
//                    );
//                }
//
//            } else {
//
//                if (user.getOrganization() == null) {
//                    throw new RuntimeException(
//                            "Organization not assigned to user"
//                    );
//                }
//
//                appointmentPage = repo.findByOrganizationIdAndVisitDate(
//                        user.getOrganization().getId(),
//                        today,
//                        pageable
//                );
//            }
//
//        }
        
        if ("TODAY".equalsIgnoreCase(type)) {

            if (isAdmin) {

                if (organizationId != null) {

                    appointmentPage =
                            repo.findByOrganizationIdAndVisitDateExceptOutcome(
                                    organizationId,
                                    today,
                                    AppointmentOutcome.DONE,
                                    pageable
                            );

                } else {

                    appointmentPage =
                            repo.findTodayAppointmentsPage(
                                    today,
                                    AppointmentOutcome.DONE,
                                    pageable
                            );
                }

            } else {

                accessService.validateOrganization(user);

                appointmentPage =
                        repo.findByOrganizationIdAndVisitDateExceptOutcome(
                                user.getOrganization().getId(),
                                today,
                                AppointmentOutcome.DONE,
                                pageable
                        );
            }
        }
//        else if ("UPCOMING".equalsIgnoreCase(type)) {
//
//            if (isAdmin) {
//
//                if (organizationId != null) {
//
//                    appointmentPage =
//                            repo.findByOrganizationIdAndVisitDateAfter(
//                                    organizationId,
//                                    today,
//                                    pageable
//                            );
//
//                } else {
//
//                    appointmentPage =
//                            repo.findUpcomingAppointmentsPage(
//                                    today,
//                                    pageable
//                            );
//                }
//
//            } else {
//
//                if (user.getOrganization() == null) {
//                    throw new RuntimeException(
//                            "Organization not assigned to user"
//                    );
//                }
//
//                appointmentPage =
//                        repo.findByOrganizationIdAndVisitDateAfter(
//                                user.getOrganization().getId(),
//                                today,
//                                pageable
//                        );
//            }
//
//        }
        
        else if ("UPCOMING".equalsIgnoreCase(type)) {

            if (isAdmin) {

                if (organizationId != null) {

                    appointmentPage =
                            repo.findByOrganizationIdAndVisitDateAfterExceptOutcome(
                                    organizationId,
                                    today,
                                    AppointmentOutcome.DONE,
                                    pageable
                            );

                } else {

                    appointmentPage =
                            repo.findUpcomingAppointmentsPage(
                                    today,
                                    AppointmentOutcome.DONE,
                                    pageable
                            );
                }

            } else {

                accessService.validateOrganization(user);

                appointmentPage =
                        repo.findByOrganizationIdAndVisitDateAfterExceptOutcome(
                                user.getOrganization().getId(),
                                today,
                                AppointmentOutcome.DONE,
                                pageable
                        );
            }
        }
//        
        
        
        
//        else {
//            if (organizationId != null) {
//                appointmentPage = repo.findByOrganizationId(organizationId, pageable);
//            } else {
//                appointmentPage = repo.findAll(pageable);
//            }
//        }
//        else {
//
//            if (isAdmin) {
//
//                if (organizationId != null) {
//
//                    appointmentPage =
//                            repo.findByOrganizationId(
//                                    organizationId,
//                                    pageable
//                            );
//
//                } else {
//
//                    appointmentPage =
//                            repo.findAll(pageable);
//                }
//
//            } else {
//
//                if (user.getOrganization() == null) {
//                    throw new RuntimeException(
//                            "Organization not assigned to user"
//                    );
//                }
//
//                appointmentPage =
//                        repo.findByOrganizationId(
//                                user.getOrganization().getId(),
//                                pageable
//                        );
//            }
//        }
        else {

            if (isAdmin) {

                if (organizationId != null) {

                    appointmentPage =
                            repo.findByOrganizationIdExceptOutcome(
                                    organizationId,
                                    AppointmentOutcome.DONE,
                                    pageable
                            );

                } else {

                    appointmentPage =
                            repo.findAllExceptOutcome(
                                    AppointmentOutcome.DONE,
                                    pageable
                            );
                }

            } else {

                accessService.validateOrganization(user);

                appointmentPage =
                        repo.findByOrganizationIdExceptOutcome(
                                user.getOrganization().getId(),
                                AppointmentOutcome.DONE,
                                pageable
                        );
            }
        }

//        return appointmentPage.map(AppointmentMapper::toListResponse);
        return appointmentPage.map(a -> {

            AppointmentListResponse res = AppointmentMapper.toListResponse(a);

            // 🔥 FETCH PACKAGE PRICE
            List<PackagePrice> prices = packagePriceRepo.findByPatientId(a.getPatient().getId());

//            double total = prices.stream()
//                    .mapToDouble(p -> p.getPrice() != null ? p.getPrice() : 0)
//                    .sum();
            double total = prices.stream()
                    .mapToDouble(p -> {
                        double price = p.getPrice() != null ? p.getPrice() : 0;
                        double rate = p.getCurrency() != null
                                ? p.getCurrency().getRateToInr()
                                : 1;

                        return price * rate; // 🔥 INR conversion
                    })
                    .sum();

            res.setPackageAmount(total);

            return res;
        });
    }
    
    @Override
    public Page<AppointmentListResponse> getTestModuleAppointments(
            int page,
            int size,
            String search,
            String type,
            Long organizationId,
            Authentication authentication) {

        Pageable pageable = PageRequest.of(page, size);
        
        String lmNumber = search;

        if (search != null && search.toUpperCase().startsWith("HNC")) {

            lmNumber = search.substring(3);

            // Leading zeros remove
            lmNumber = lmNumber.replaceFirst("^0+(?!$)", "");
        }

        LocalDate today = LocalDate.now();

        User user = accessService.getLoggedInUser(authentication);

        Page<Appointment> appointmentPage;

//        if ("TODAY".equalsIgnoreCase(type)) {
//
//            appointmentPage =
//                    repo.findTodayAppointmentsPage(
//                            today,
//                            pageable);
//
//        } else if ("UPCOMING".equalsIgnoreCase(type)) {
//
//            appointmentPage =
//                    repo.findUpcomingAppointmentsPage(
//                            today,
//                            pageable);
        if ("TODAY".equalsIgnoreCase(type)) {

            appointmentPage =
                    repo.findTodayAppointmentsPage(
                            today,
                            AppointmentOutcome.DONE,
                            pageable
                    );

        } else if ("UPCOMING".equalsIgnoreCase(type)) {

            appointmentPage =
                    repo.findUpcomingAppointmentsPage(
                            today,
                            AppointmentOutcome.DONE,
                            pageable
                    );

        } else {

//            if (accessService.canAccessAllTestModules(user)) {
//
//                if (organizationId != null) {
//
//                    appointmentPage =
//                            repo.findByOrganizationId(
//                                    organizationId,
//                                    pageable);
//
//                } else {
//
//                    appointmentPage =
//                            repo.findAll(pageable);
//                }
//
//            } else {
//
//                accessService.validateOrganization(user);
//
//                appointmentPage =
//                        repo.findByOrganizationId(
//                                user.getOrganization().getId(),
//                                pageable);
//            }
//        	if (accessService.canAccessAllTestModules(user)) {
//
//        	    if (organizationId != null) {
//
//        	        appointmentPage =
//        	                repo.findByOrganizationIdAndAppointmentOutcome(
//        	                        organizationId,
//        	                        AppointmentOutcome.DONE,
//        	                        pageable
//        	                );
//
//        	    } else {
//
//        	        appointmentPage =
//        	                repo.findByAppointmentOutcome(
//        	                        AppointmentOutcome.DONE,
//        	                        pageable
//        	                );
//        	    }
//
//        	} else {
//
//        	    accessService.validateOrganization(user);
//
//        	    appointmentPage =
//        	            repo.findByOrganizationIdAndAppointmentOutcome(
//        	                    user.getOrganization().getId(),
//        	                    AppointmentOutcome.DONE,
//        	                    pageable
//        	            );
//        	}
        	if (accessService.canAccessAllTestModules(user)) {

        	    if (organizationId != null) {

        	        appointmentPage =
        	                repo.searchByOrganizationIdAndAppointmentOutcome(
        	                        organizationId,
        	                        AppointmentOutcome.DONE,
        	                        search,
        	                        lmNumber, pageable
        	                );

        	    } else {

        	        appointmentPage =
        	                repo.searchByAppointmentOutcome(
        	                        AppointmentOutcome.DONE,
        	                        search,
        	                        lmNumber, pageable
        	                );
        	    }

        	} else {

        	    accessService.validateOrganization(user);

        	    appointmentPage =
        	            repo.searchByOrganizationIdAndAppointmentOutcome(
        	                    user.getOrganization().getId(),
        	                    AppointmentOutcome.DONE,
        	                    search,
        	                    lmNumber, pageable
        	            );
        	}
        }

        return appointmentPage.map(a -> {

            AppointmentListResponse res =
                    AppointmentMapper.toListResponse(a);

            List<PackagePrice> prices =
                    packagePriceRepo.findByPatientId(
                            a.getPatient().getId());

            double total =
                    prices.stream()
                            .mapToDouble(p -> {

                                double price =
                                        p.getPrice() != null
                                                ? p.getPrice()
                                                : 0;

                                double rate =
                                        p.getCurrency() != null
                                                ? p.getCurrency().getRateToInr()
                                                : 1;

                                return price * rate;

                            }).sum();

            res.setPackageAmount(total);

            return res;
        });
    }
    
//    @Override
//    public Page<AppointmentListResponse> getInvoiceEligibleAppointments(
//            int page,
//            int size,
//            String search,
//            Long organizationId,
//            Authentication authentication) {
//
//        Pageable pageable = PageRequest.of(page, size);
//
//        User user = accessService.getLoggedInUser(authentication);
//
//        boolean isAdmin = user.getRoles()
//                .stream()
//                .anyMatch(role ->
//                        role.getName().equalsIgnoreCase("Admin")
//                );
//
//        Long targetOrganizationId;
//
//        if (isAdmin) {
//
//            if (organizationId == null) {
//                throw new RuntimeException(
//                        "Organization is required"
//                );
//            }
//
//            targetOrganizationId = organizationId;
//
//        } else {
//
//            accessService.validateOrganization(user);
//
//            targetOrganizationId =
//                    user.getOrganization().getId();
//
//            // Normal user cannot request another organization
//            if (organizationId != null
//                    && !targetOrganizationId.equals(organizationId)) {
//
//                throw new RuntimeException(
//                        "You are not allowed to access another organization's invoices."
//                );
//            }
//        }
//
//        Page<Appointment> appointmentPage =
//                repo.findInvoiceEligibleAppointments(
//                        targetOrganizationId,
//                        AppointmentOutcome.DONE,
//                        pageable
//                );
//
//        return appointmentPage.map(a -> {
//
//            AppointmentListResponse res =
//                    AppointmentMapper.toListResponse(a);
//
//            // Package price
//            List<PackagePrice> prices =
//                    packagePriceRepo.findByPatientId(
//                            a.getPatient().getId()
//                    );
//
//            double total =
//                    prices.stream()
//                            .mapToDouble(p -> {
//
//                                double price =
//                                        p.getPrice() != null
//                                                ? p.getPrice()
//                                                : 0;
//
//                                double rate =
//                                        p.getCurrency() != null
//                                                ? p.getCurrency().getRateToInr()
//                                                : 1;
//
//                                return price * rate;
//                            })
//                            .sum();
//
//            res.setPackageAmount(total);
//
//            return res;
//        });
//    }
    
    
//    
    @Override
    public Page<AppointmentListResponse> getInvoiceEligibleAppointments(
            int page,
            int size,
            String search,
            Long organizationId,
            Authentication authentication) {

        Pageable pageable = PageRequest.of(page, size);

        User user = accessService.getLoggedInUser(authentication);

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin")
                );

        Long targetOrganizationId;

        if (isAdmin) {

            if (organizationId == null) {
                throw new RuntimeException(
                        "Organization is required"
                );
            }

            targetOrganizationId = organizationId;

        } else {

            accessService.validateOrganization(user);

            targetOrganizationId =
                    user.getOrganization().getId();

            // Normal user cannot request another organization
            if (organizationId != null
                    && !targetOrganizationId.equals(organizationId)) {

                throw new RuntimeException(
                        "You are not allowed to access another organization's invoices."
                );
            }
        }

        Page<Appointment> appointmentPage =
                repo.findInvoiceEligibleAppointments(
                        targetOrganizationId,
                        AppointmentOutcome.DONE,
                        pageable
                );

        return appointmentPage.map(a -> {

            AppointmentListResponse res =
                    AppointmentMapper.toListResponse(a);

            // =====================================================
            // QC APPROVED REPORT DETAILS
            // =====================================================

            List<TestReport> reports =
                    testReportRepository.findByAppointmentId(a.getId());

            TestReport approvedReport = reports.stream()
                    .filter(report ->
                            "APPROVED".equalsIgnoreCase(
                                    report.getQcStatus()
                            )
                    )
                    .findFirst()
                    .orElse(null);

            if (approvedReport != null) {

                res.setQcStatus(
                        approvedReport.getQcStatus()
                );

                if (approvedReport.getQcApprovedDate() != null) {
                    res.setQcApprovedDate(
                            approvedReport.getQcApprovedDate().toString()
                    );
                }
            }

            // =====================================================
            // PACKAGE PRICE
            // =====================================================

            List<PackagePrice> prices =
                    packagePriceRepo.findByPatientId(
                            a.getPatient().getId()
                    );

            double total =
                    prices.stream()
                            .mapToDouble(p -> {

                                double price =
                                        p.getPrice() != null
                                                ? p.getPrice()
                                                : 0;

                                double rate =
                                        p.getCurrency() != null
                                                ? p.getCurrency().getRateToInr()
                                                : 1;

                                return price * rate;
                            })
                            .sum();

            res.setPackageAmount(total);

            return res;
        });
    }
    
    
    @Override
    public AppointmentResponse getById(Long id) {

        System.out.println("🔥 CALLING findByIdWithTests");

        Appointment a = repo.findByIdWithTests(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        System.out.println("🔥 Tests size: " + 
            (a.getPatient().getTests() != null ? a.getPatient().getTests().size() : "NULL"));

        return AppointmentMapper.toResponse(a);
    }
    
    @Override
    public void delete(Long id, Authentication authentication) {

        Appointment appointment = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found"));

        User user = accessService.getLoggedInUser(authentication);

        // Admin sab delete kar sakta hai
        if (accessService.isAdmin(user)) {
        	repo.delete(appointment);
            return;
        }

        // Normal User sirf apni organization ka appointment delete kar sakta hai
        accessService.validateOrganization(user);

        if (!appointment.getOrganization().getId()
                .equals(user.getOrganization().getId())) {

            throw new RuntimeException(
                    "You are not allowed to delete this appointment");
        }

        // allOrganizations user delete nahi kar sakta
        if (Boolean.TRUE.equals(user.getAllOrganizations())) {

            throw new RuntimeException(
                    "You are not allowed to delete appointments");
        }
        testReportRepository.deleteByAppointmentId(id);

        testResultRepository.deleteByAppointmentId(id);

        invoiceItemRepository.deleteByAppointmentId(id);

        repo.delete(appointment);
    }
    
    private void validateAppointmentAccess(
            Appointment appointment,
            Authentication authentication) {

        User user = accessService.getLoggedInUser(authentication);

        if (accessService.isAdmin(user)) {
            return;
        }

        accessService.validateOrganization(user);

        if (appointment.getOrganization() == null
                || !appointment.getOrganization().getId()
                        .equals(user.getOrganization().getId())) {

            throw new RuntimeException(
                    "You are not allowed to modify this appointment."
            );
        }

        if (Boolean.TRUE.equals(user.getAllOrganizations())) {

            throw new RuntimeException(
                    "You are not allowed to modify this appointment."
            );
        }
    }
    
    @Override
    public void markAppointmentDone(
            Long id,
            Authentication authentication) {

        Appointment appointment = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found"));

        validateAppointmentAccess(
                appointment,
                authentication
        );

        if (appointment.getAppointmentOutcome()
                == AppointmentOutcome.DONE) {

            throw new RuntimeException(
                    "Appointment is already marked as done."
            );
        }

        appointment.setAppointmentOutcome(
                AppointmentOutcome.DONE
        );

        appointment.setStatus("COMPLETED");

        repo.save(appointment);
    }
    
    @Override
    public void markAppointmentNotDone(
            Long id,
            Authentication authentication) {

        Appointment appointment = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found"));

        validateAppointmentAccess(
                appointment,
                authentication
        );

        appointment.setAppointmentOutcome(
                AppointmentOutcome.NOT_DONE
        );

        repo.save(appointment);
    }
    
    @Override
    public AppointmentResponse reschedule(
            Long id,
            String visitDate,
            String visitTime,
            Authentication authentication) {

        Appointment appointment = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found"));

        validateAppointmentAccess(
                appointment,
                authentication
        );

        if (appointment.getAppointmentOutcome()
                != AppointmentOutcome.NOT_DONE) {

            throw new RuntimeException(
                    "Only a not-done appointment can be rescheduled."
            );
        }

        appointment.setVisitDate(
                LocalDate.parse(visitDate)
        );

        appointment.setVisitTime(
                visitTime != null && !visitTime.isBlank()
                        ? LocalTime.parse(visitTime)
                        : null
        );

        appointment.setVisitSlot(visitTime);

        appointment.setAppointmentOutcome(null);

        appointment.setIsRescheduled(true);

        appointment.setStatus("BOOKED");

        Appointment saved = repo.save(appointment);

        return AppointmentMapper.toResponse(saved);
    }
    
}