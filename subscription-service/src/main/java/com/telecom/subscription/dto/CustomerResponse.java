package com.telecom.subscription.dto;

public record CustomerResponse(
        Long id,
        String name,
        String mobileNumber,
        String email,
        String status
) {
}
