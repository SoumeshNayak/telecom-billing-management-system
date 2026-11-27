package com.telecom.billing.client;

import com.telecom.billing.dto.PlanResponse;
import com.telecom.billing.exception.PlanServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

@Service
public class ResilientPlanClient {
    private final PlanClient planClient;

    public ResilientPlanClient(PlanClient planClient) {
        this.planClient = planClient;
    }
    @Retry(name = "planServiceRetry")
    @CircuitBreaker(name = "planService",
            fallbackMethod = "getPlanFallback"
    )
    public PlanResponse getPlanById(Long id) {
        return planClient.getPlanById(id);
    }
    public PlanResponse getPlanFallback(Long id, Throwable ex) {
        throw new PlanServiceUnavailableException(
                "Plan Service is currently unavailable. Please try again later.",
                ex
        );
    }

}
