package com.telecom.subscription.dto;

public record CreateSubscriptionRequest(
        Long customerId,
        Long planId,
        String subscriptionType
) {
}
