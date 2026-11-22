package com.telecom.invoice.controller;

import com.telecom.invoice.entity.Invoice;
import com.telecom.invoice.service.InvoiceService;
import org.springframework.web.bind.annotation.*;

import com.telecom.invoice.service.InvoicePdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoicePdfService invoicePdfService;

    public InvoiceController(InvoiceService invoiceService,InvoicePdfService invoicePdfService) {
        this.invoiceService = invoiceService;
        this.invoicePdfService=invoicePdfService;
    }

    // Generate invoice from bill ID
    @PostMapping("/generate/{billId}")
    public Invoice generateInvoice(@PathVariable Long billId) {
        return invoiceService.generateInvoice(billId);
    }

    // Get invoice by ID
    @GetMapping("/{id}")
    public Invoice getInvoiceById(@PathVariable Long id) {
        return invoiceService.getInvoiceById(id);
    }

    // Get all invoices of a customer
    @GetMapping("/customer/{customerId}")
    public List<Invoice> getInvoicesByCustomerId(
            @PathVariable Long customerId
    ) {
        return invoiceService.getInvoicesByCustomerId(customerId);
    }
    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadInvoicePdf(@PathVariable Long id) {

        Invoice invoice = invoiceService.getInvoiceById(id);

        byte[] pdf = invoicePdfService.generatePdf(invoice);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=" + invoice.getInvoiceNumber() + ".pdf"
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}