package com.telecom.invoice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BillResponse(
        Long id,
        Long customerId,
        Long subscriptionId,
        String billingMonth,
        BigDecimal planCharge,
        BigDecimal extraDataCharge,
        BigDecimal extraCallCharge,
        BigDecimal extraSmsCharge,
        BigDecimal subtotal,
        BigDecimal taxPercentage,
        BigDecimal taxAmount,
        BigDecimal totalAmount,
        String status,
        LocalDateTime createdAt
) {}