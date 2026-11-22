
package com.telecom.billing.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "usage_summaries",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_customer_subscription_month",
                        columnNames = {
                                "customer_id",
                                "subscription_id",
                                "billing_month"
                        }
                )
        }
)
@Data
public class UsageSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Long subscriptionId;

    @Column(nullable = false, length = 7)
    private String billingMonth;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalDataGb = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCallMinutes = BigDecimal.ZERO;

    @Column(nullable = false)
    private Long totalSms = 0L;

    @Column(nullable = false, length = 20)
    private String status = "IN_PROGRESS";

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
