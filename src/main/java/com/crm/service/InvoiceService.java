package com.crm.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.crm.dto.InvoiceRequest;
import com.crm.dto.InvoiceResponse;
import com.crm.entity.Appointment;
import com.crm.entity.Currency;
import com.crm.entity.Invoice;
import com.crm.entity.InvoiceItem;
import com.crm.entity.Organization;
import com.crm.repository.AppointmentRepository;
import com.crm.repository.CurrencyRepository;
import com.crm.repository.InvoiceRepository;
import com.crm.repository.OrganizationRepository;

import com.crm.dto.InvoiceItemResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository repo;
    private final OrganizationRepository orgRepo;
    private final CurrencyRepository currencyRepo;
    private final AppointmentRepository appointmentRepo;
    
    
    public List<InvoiceResponse> getAll() {

        return repo.findAll()
                .stream()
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

    public InvoiceResponse create(InvoiceRequest req) {

        Organization org = orgRepo.findById(req.getOrganizationId())
        		.orElseThrow(() -> new RuntimeException("Organization not found"));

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
            		.orElseThrow(() -> new RuntimeException("Appointment not found"));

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
    
    public InvoiceResponse update(Long id, InvoiceRequest req) {

        Invoice invoice = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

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
    
    public void delete(Long id) {

        Invoice invoice = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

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
