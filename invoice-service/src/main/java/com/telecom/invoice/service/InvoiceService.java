package com.telecom.invoice.service;

import com.telecom.invoice.client.BillClient;
import com.telecom.invoice.dto.BillResponse;
import com.telecom.invoice.entity.Invoice;
import com.telecom.invoice.repository.InvoiceRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final BillClient billClient;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            BillClient billClient
    ) {
        this.invoiceRepository = invoiceRepository;
        this.billClient = billClient;
    }

    @Transactional
    public Invoice generateInvoice(Long billId) {

        // 1. Check whether invoice already exists
        var existingInvoice = invoiceRepository.findByBillId(billId);

        if (existingInvoice.isPresent()) {
            return existingInvoice.get();
        }

        // 2. Fetch bill details from Billing Service
        BillResponse bill = billClient.getBillById(billId);

        // 3. Validate bill status
        if (!"GENERATED".equalsIgnoreCase(bill.status())) {
            throw new IllegalStateException(
                    "Invoice can only be generated for a GENERATED bill"
            );
        }

        // 4. Create invoice
        Invoice invoice = new Invoice();

        invoice.setBillId(bill.id());
        invoice.setCustomerId(bill.customerId());
        invoice.setSubscriptionId(bill.subscriptionId());
        invoice.setBillingMonth(bill.billingMonth());

        invoice.setSubtotal(bill.subtotal());
        invoice.setTaxPercentage(bill.taxPercentage());
        invoice.setTaxAmount(bill.taxAmount());
        invoice.setTotalAmount(bill.totalAmount());

        invoice.setStatus("ISSUED");
        invoice.setCreatedAt(LocalDateTime.now());

        // 5. Save invoice to generate database ID
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // 6. Generate unique invoice number using database ID
        String invoiceNumber = String.format(
                "INV-%s-%06d",
                bill.billingMonth().substring(0, 4),
                savedInvoice.getId()
        );

        savedInvoice.setInvoiceNumber(invoiceNumber);

        // 7. Save invoice number
        return invoiceRepository.save(savedInvoice);
    }
    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Invoice not found with ID: " + id)
                );
    }

    public List<Invoice> getInvoicesByCustomerId(Long customerId) {
        return invoiceRepository.findByCustomerId(customerId);
    }
}