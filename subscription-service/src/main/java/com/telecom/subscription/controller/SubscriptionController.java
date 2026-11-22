package com.telecom.subscription.controller;

import com.telecom.subscription.dto.CreateSubscriptionRequest;
import com.telecom.subscription.entity.Subscription;
import com.telecom.subscription.service.SubscriptionService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(
            SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    public Subscription createSubscription(
            @RequestBody CreateSubscriptionRequest request) {

        return subscriptionService.createSubscription(request);
    }
    @GetMapping
    public List<Subscription> getAllSubscriptions() {
        return subscriptionService.getAllSubscriptions();
    }

    @GetMapping("/{id}")
    public Subscription getSubscriptionById(@PathVariable Long id) {
        return subscriptionService.getSubscriptionById(id);
    }
}