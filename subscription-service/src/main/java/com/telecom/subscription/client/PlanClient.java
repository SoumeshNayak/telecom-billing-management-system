package com.telecom.subscription.client;

import com.telecom.subscription.dto.PlanResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "plan-service")
public interface PlanClient {
    @GetMapping("/api/plans/{id}")
    PlanResponse getPlanById(@PathVariable("id") Long id);
}
