package com.telecom.billing.client;

import com.telecom.billing.dto.SubscriptionResponse;
import com.telecom.billing.exception.SubscriptionServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

@Service
public class ResilientSubscriptionClient {

    private final SubscriptionClient subscriptionClient;

    public ResilientSubscriptionClient(
            SubscriptionClient subscriptionClient) {
        this.subscriptionClient = subscriptionClient;
    }

    @Retry(name = "subscriptionServiceRetry")
    @CircuitBreaker(
            name = "subscriptionService",
            fallbackMethod = "getSubscriptionFallback"
    )
    public SubscriptionResponse getSubscriptionById(Long id) {
        return subscriptionClient.getSubscriptionById(id);
    }

    public SubscriptionResponse getSubscriptionFallback(
            Long id, Throwable ex) {

        throw new SubscriptionServiceUnavailableException(
                "Subscription Service is currently unavailable. Please try again later.",
                ex
        );
    }
}