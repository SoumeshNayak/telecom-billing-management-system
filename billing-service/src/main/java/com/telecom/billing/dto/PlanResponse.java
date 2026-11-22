
package com.telecom.billing.dto;

import java.math.BigDecimal;

public record PlanResponse(
        Long id,
        String planName,
        BigDecimal price,
        Integer dataLimitGb,
        Integer callingMinutes,
        Integer smsLimit,
        Integer validityDays,
        String status
) {}
