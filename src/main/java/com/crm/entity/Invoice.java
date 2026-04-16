package com.crm.entity;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "invoices")
@Getter @Setter
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String invoiceNo;

    private LocalDate invoiceDate;
    private LocalDate dueDate;

    private Double totalAmount;
    private Double paidAmount;
    private Double dueAmount;

    private String status; // DRAFT / PAID / PARTIAL

    private String remark;

    // 🔗 Organization
    @ManyToOne
    @JoinColumn(name = "organization_id")
    private Organization organization;

    // 🔗 Currency
    @ManyToOne
    @JoinColumn(name = "currency_id")
    private Currency currency;

    // 🔗 Invoice Items
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL)
    private List<InvoiceItem> items;
}
