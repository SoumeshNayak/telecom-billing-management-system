
package com.telecom.billing.controller;

import com.telecom.billing.client.PlanClient;
import com.telecom.billing.client.SubscriptionClient;
import com.telecom.billing.dto.PlanResponse;
import com.telecom.billing.dto.SubscriptionResponse;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/billing/test")
public class FeignTestController {

    private final SubscriptionClient subscriptionClient;
    private final PlanClient planClient;

    public FeignTestController(
            SubscriptionClient subscriptionClient,
            PlanClient planClient) {
        this.subscriptionClient = subscriptionClient;
        this.planClient = planClient;
    }

    @GetMapping("/feign/{subscriptionId}")
    public Map<String, Object> testFeign(
            @PathVariable Long subscriptionId) {

        SubscriptionResponse subscription =
                subscriptionClient.getSubscriptionById(subscriptionId);

        PlanResponse plan =
                planClient.getPlanById(subscription.planId());

        return Map.of(
                "subscription", subscription,
                "plan", plan
        );
    }
}
