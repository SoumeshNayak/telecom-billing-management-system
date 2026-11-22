package com.telecom.usage.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UsageRecordedEvent(
        String eventId,
        Long usageId,
        Long customerId,
        Long subscriptionId,
        String usageType,
        BigDecimal quantity,
        LocalDateTime usageDate
) {}
//       EXAMPLE
//{
//        "eventId": "EVT-1001",
//        "usageId": 15,
//        "customerId": 1,
//        "subscriptionId": 1,
//        "usageType": "DATA",
//        "quantity": 2.50,
//        "usageDate": "2026-11-16T10:30:00"
//        }