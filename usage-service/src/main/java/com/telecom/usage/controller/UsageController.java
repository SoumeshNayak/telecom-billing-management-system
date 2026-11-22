package com.telecom.usage.controller;

import com.telecom.usage.entity.Usage;
import com.telecom.usage.service.UsageService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usages")
public class UsageController {

    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    // Create a usage record
    @PostMapping
    public Usage createUsage(@RequestBody Usage usage) {
        return usageService.createUsage(usage);
    }

    // Get all usage records
    @GetMapping
    public List<Usage> getAllUsages() {
        return usageService.getAllUsages();
    }

    // Get usage by ID
    @GetMapping("/{id}")
    public Usage getUsageById(@PathVariable Long id) {
        return usageService.getUsageById(id);
    }

    // Get usage by customer ID
    @GetMapping("/customer/{customerId}")
    public List<Usage> getUsageByCustomerId(
            @PathVariable Long customerId) {
        return usageService.getUsageByCustomerId(customerId);
    }

    // Get usage by subscription ID
    @GetMapping("/subscription/{subscriptionId}")
    public List<Usage> getUsageBySubscriptionId(
            @PathVariable Long subscriptionId) {
        return usageService.getUsageBySubscriptionId(subscriptionId);
    }
}