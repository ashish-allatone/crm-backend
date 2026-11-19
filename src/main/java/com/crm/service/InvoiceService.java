package com.crm.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.crm.dto.InvoiceItemResponse;
import com.crm.dto.InvoiceRequest;
import com.crm.dto.InvoiceResponse;
import com.crm.entity.Appointment;
import com.crm.entity.Currency;
import com.crm.entity.Invoice;
import com.crm.entity.InvoiceItem;
import com.crm.entity.Organization;
import com.crm.entity.TestReport;
import com.crm.entity.User;
import com.crm.repository.AppointmentRepository;
import com.crm.repository.CurrencyRepository;
import com.crm.repository.InvoiceRepository;
import com.crm.repository.OrganizationRepository;
import com.crm.repository.TestReportRepository;
import com.crm.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository repo;
    private final OrganizationRepository orgRepo;
    private final CurrencyRepository currencyRepo;
    private final AppointmentRepository appointmentRepo;
    private final UserRepository userRepository;
    private final TestReportRepository testReportRepo;
    
    
//    public List<InvoiceResponse> getAll() {
//
//        return repo.findAll()
//                .stream()
//                .map(this::mapToResponse)
//                .toList();
//    }
    public List<InvoiceResponse> getAll(
            Authentication authentication
    ) {

        User user = userRepository.findByUsername(
                authentication.getName()
        ).orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin")
                );

        List<Invoice> invoices;

        if (isAdmin) {

            invoices = repo.findAll();

        } else {

            if (user.getOrganization() == null) {
                throw new RuntimeException(
                        "Organization not assigned to user"
                );
            }

            invoices = repo.findByOrganizationId(
                    user.getOrganization().getId()
            );
        }

        return invoices.stream()
                .map(this::mapToResponse)
                .toList();
    }
    private InvoiceResponse mapToResponse(Invoice inv) {

        return InvoiceResponse.builder()

                .invoiceId(inv.getId())

                .invoiceNo(inv.getInvoiceNo())

                .invoiceDate(inv.getInvoiceDate().toString())

                .dueDate(inv.getDueDate().toString())

                .status(inv.getStatus())

                .totalAmount(inv.getTotalAmount())

                .paidAmount(inv.getPaidAmount())

                .dueAmount(inv.getDueAmount())

                .organizationName(
                        inv.getOrganization() != null
                                ? inv.getOrganization().getOrganizationName()
                                : null
                )

                // 🔥 ITEMS
                .items(
                        inv.getItems() != null
                                ? inv.getItems().stream().map(item ->

                                InvoiceItemResponse.builder()

                                        .appointmentId(
                                                item.getAppointment().getId()
                                        )

                                        .patientName(
                                                item.getAppointment()
                                                        .getPatient()
                                                        .getPatientName()
                                        )

                                        .visitDate(
                                                item.getAppointment()
                                                        .getVisitDate()
                                                        .toString()
                                        )

                                        .packageAmount(
                                                item.getPackageAmount()
                                        )

                                        .build()

                        ).toList()

                                : List.of()
                )

                .build();
    }

    public InvoiceResponse create(InvoiceRequest req, Authentication authentication) {
    	
    	User user = userRepository.findByUsername(
    	        authentication.getName()
    	).orElseThrow(() -> new RuntimeException("User not found"));

    	boolean isAdmin = user.getRoles()
    	        .stream()
    	        .anyMatch(role ->
    	                role.getName().equalsIgnoreCase("Admin")
    	        );

//        Organization org = orgRepo.findById(req.getOrganizationId())
//        		.orElseThrow(() -> new RuntimeException("Organization not found"));
    	Organization org;

    	if (isAdmin) {

    	    org = orgRepo.findById(req.getOrganizationId())
    	            .orElseThrow(() ->
    	                    new RuntimeException("Organization not found"));

    	} else {

    	    if (user.getOrganization() == null) {
    	        throw new RuntimeException(
    	                "Organization not assigned to user"
    	        );
    	    }

    	    org = user.getOrganization();
    	}

        Currency currency = currencyRepo.findById(req.getCurrencyId())
        		.orElseThrow(() -> new RuntimeException("Currency not found"));

        Invoice invoice = new Invoice();

        invoice.setOrganization(org);
        invoice.setCurrency(currency);

        invoice.setInvoiceDate(LocalDate.parse(req.getInvoiceDate()));
        invoice.setDueDate(LocalDate.parse(req.getDueDate()));

        invoice.setRemark(req.getRemark());

        // 🔥 Invoice No generate
        invoice.setInvoiceNo("INV-" + System.currentTimeMillis());

        List<InvoiceItem> items = req.getItems().stream().map(i -> {

            Appointment a = appointmentRepo.findById(i.getAppointmentId())
                    .orElseThrow(() ->
                            new RuntimeException("Appointment not found"));

            // ==========================================
            // QC APPROVAL CHECK
            // Any ONE report APPROVED = Invoice Eligible
            // ==========================================

            List<TestReport> reports =
                    testReportRepo.findByAppointmentId(a.getId());

            boolean qcApproved = reports.stream()
                    .anyMatch(report ->
                            "APPROVED".equalsIgnoreCase(report.getQcStatus())
                    );

            if (!qcApproved) {
                throw new RuntimeException(
                        "Invoice cannot be generated because QC is not approved for patient: "
                        + a.getPatient().getPatientName()
                );
            }

            InvoiceItem item = new InvoiceItem();
            item.setInvoice(invoice);
            item.setAppointment(a);
            item.setPackageAmount(i.getPackageAmount());

            return item;

        }).toList();

        invoice.setItems(items);

        // 🔥 Calculate total
        double total = items.stream()
                .mapToDouble(InvoiceItem::getPackageAmount)
                .sum();

        invoice.setTotalAmount(total);
        invoice.setPaidAmount(0.0);
        invoice.setDueAmount(total);
        invoice.setStatus("DRAFT");

        Invoice saved = repo.save(invoice);

        return map(saved);
    }
    
    public InvoiceResponse update(Long id, InvoiceRequest req, Authentication authentication) {

        Invoice invoice = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
        
        User user = userRepository.findByUsername(
                authentication.getName()
        ).orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin")
                );

        if (!isAdmin) {

            if (user.getOrganization() == null) {
                throw new RuntimeException(
                        "Organization not assigned to user"
                );
            }

            if (!invoice.getOrganization().getId()
                    .equals(user.getOrganization().getId())) {

                throw new RuntimeException(
                        "You are not allowed to edit this invoice"
                );
            }
        }

        // ✅ update only paid amount (main logic)
        if (req.getPaidAmount() != null) {
            invoice.setPaidAmount(req.getPaidAmount());

            double due = invoice.getTotalAmount() - req.getPaidAmount();

            invoice.setDueAmount(due);

            // 🔥 status auto update
            if (due <= 0) {
                invoice.setStatus("PAID");
                invoice.setDueAmount(0.0);
            } else if (req.getPaidAmount() > 0) {
                invoice.setStatus("PARTIAL");
            } else {
                invoice.setStatus("DRAFT");
            }
        }

        Invoice updated = repo.save(invoice);

        return map(updated);
    }
    
    public void delete(Long id, Authentication authentication) {

        Invoice invoice = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
        
        User user = userRepository.findByUsername(
                authentication.getName()
        ).orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName().equalsIgnoreCase("Admin")
                );

        if (!isAdmin) {

            if (user.getOrganization() == null) {
                throw new RuntimeException(
                        "Organization not assigned to user"
                );
            }

            if (!invoice.getOrganization().getId()
                    .equals(user.getOrganization().getId())) {

                throw new RuntimeException(
                        "You are not allowed to delete this invoice"
                );
            }
        }

        repo.delete(invoice);
    }

    private InvoiceResponse map(Invoice i) {

        return InvoiceResponse.builder()

                .invoiceId(i.getId())

                .invoiceNo(i.getInvoiceNo())

                .organizationName(
                        i.getOrganization().getOrganizationName()
                )

                .invoiceDate(
                        i.getInvoiceDate().toString()
                )

                .dueDate(
                        i.getDueDate().toString()
                )

                .totalAmount(i.getTotalAmount())

                .paidAmount(i.getPaidAmount())

                .dueAmount(i.getDueAmount())

                .status(i.getStatus())

                // 🔥 ITEMS
                .items(
                        i.getItems() != null
                                ? i.getItems().stream().map(item ->

                                InvoiceItemResponse.builder()

                                        .appointmentId(
                                                item.getAppointment().getId()
                                        )

                                        .patientName(
                                                item.getAppointment()
                                                        .getPatient()
                                                        .getPatientName()
                                        )

                                        .visitDate(
                                                item.getAppointment()
                                                        .getVisitDate()
                                                        .toString()
                                        )

                                        .packageAmount(
                                                item.getPackageAmount()
                                        )

                                        .build()

                        ).toList()

                                : List.of()
                )

                .build();
    }
}
