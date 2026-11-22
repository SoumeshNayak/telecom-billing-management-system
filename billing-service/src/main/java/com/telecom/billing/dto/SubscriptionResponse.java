
package com.telecom.billing.dto;

import lombok.Data;

import java.time.LocalDate;


public record SubscriptionResponse(
        Long id,
        Long customerId,
        Long planId,
        String subscriptionType,
        String status,
        LocalDate startDate
) {}
