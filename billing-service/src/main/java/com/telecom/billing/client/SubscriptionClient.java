package com.telecom.billing.client;

import com.telecom.billing.dto.SubscriptionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name="subscription-service")
public interface SubscriptionClient {
    @GetMapping("/api/subscriptions/{id}")
    SubscriptionResponse getSubscriptionById(@PathVariable("id") Long id);
}
