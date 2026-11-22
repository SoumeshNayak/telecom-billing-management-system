
package com.telecom.billing.event;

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
