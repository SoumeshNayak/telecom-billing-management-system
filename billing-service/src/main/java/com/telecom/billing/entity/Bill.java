
package com.telecom.billing.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "bills",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_customer_subscription_billing_month",
                        columnNames = {
                                "customer_id",
                                "subscription_id",
                                "billing_month"
                        }
                )
        }
)
@Data
public class Bill {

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
    private BigDecimal planCharge;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal extraDataCharge;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal extraCallCharge;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal extraSmsCharge;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal taxPercentage;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal taxAmount;
}
