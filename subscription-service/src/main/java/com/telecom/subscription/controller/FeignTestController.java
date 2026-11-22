package com.telecom.subscription.controller;

import com.telecom.subscription.client.CustomerClient;
import com.telecom.subscription.client.PlanClient;
import com.telecom.subscription.dto.CustomerResponse;
import com.telecom.subscription.dto.PlanResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/feign-test")
public class FeignTestController {
    private final CustomerClient customerClient;
    private final PlanClient planClient;

    public FeignTestController(CustomerClient customerClient,
                               PlanClient planClient) {

        this.customerClient = customerClient;
        this.planClient = planClient;
    }
    @GetMapping("/customers/{id}")
    public CustomerResponse getCustomer(@PathVariable Long id) {
        return customerClient.getCustomerById(id);
    }
    @GetMapping("/plans/{id}")
    public PlanResponse getPlan(@PathVariable Long id) {
        return planClient.getPlanById(id);
    }
}
