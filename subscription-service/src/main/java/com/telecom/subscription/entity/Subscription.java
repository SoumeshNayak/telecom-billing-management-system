package com.telecom.subscription.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "subscriptions")
@Data
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Long planId;

    @Column(nullable = false)
    private String subscriptionType;

    @Column(nullable = false)
    private String status;

    private LocalDate startDate;
}