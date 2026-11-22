package com.telecom.plan.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name="plans")
@Data
public class Plan implements java.io.Serializable{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String planName;

    @Column(nullable = false)
    private BigDecimal price;

    private Integer dataLimitGb;

    private Integer callingMinutes;

    private Integer smsLimit;

    private Integer validityDays;

    private String status;
}
