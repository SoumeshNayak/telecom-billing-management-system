package com.telecom.invoice.repository;

import com.telecom.invoice.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByBillId(Long billId);

    List<Invoice> findByCustomerId(Long customerId);

}