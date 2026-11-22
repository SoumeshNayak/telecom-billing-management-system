package com.telecom.subscription.service;

import com.telecom.subscription.client.CustomerClient;
import com.telecom.subscription.client.PlanClient;
import com.telecom.subscription.dto.CreateSubscriptionRequest;
import com.telecom.subscription.dto.CustomerResponse;
import com.telecom.subscription.dto.PlanResponse;
import com.telecom.subscription.entity.Subscription;
import com.telecom.subscription.exception.*;
import com.telecom.subscription.repository.SubscriptionRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;
    private final CustomerClient customerClient;
    private final PlanClient planClient;

    public SubscriptionService(SubscriptionRepository subscriptionRepository, CustomerClient customerClient, PlanClient planClient) {
        this.subscriptionRepository = subscriptionRepository;
        this.customerClient = customerClient;
        this.planClient = planClient;
    }
    public Subscription createSubscription(
            CreateSubscriptionRequest request) {

        // 1. Validate customer
        CustomerResponse customer;
            try {
                customer=customerClient.getCustomerById(request.customerId());
                // Validate customer status
                if (!"ACTIVE".equalsIgnoreCase(customer.status())) {
                    throw new InactiveCustomerException(
                            "Customer is not active. Customer ID: "
                                    + customer.id()
                    );
                }

            }catch (FeignException.NotFound ex){
                throw  new CustomerNotFoundException(
                        "Customer not found with id "+ request.customerId()
                );
            }


        // 2. Validate plan
        PlanResponse plan;
        try {
            plan = planClient.getPlanById(
                    request.planId()
            );
            if (!"ACTIVE".equalsIgnoreCase(plan.status())) {
                throw new InactivePlanException(
                        "Plan is not active. Plan ID: "
                                + plan.id()
                );
            }
        } catch (FeignException.NotFound ex) {
            throw new PlanNotFoundException(
                    "Plan not found with ID: " + request.planId()
            );
        }

        // 3. Create subscription object
        Subscription subscription = new Subscription();

        subscription.setCustomerId(customer.id());
        subscription.setPlanId(plan.id());
        subscription.setSubscriptionType(request.subscriptionType());
        subscription.setStatus("ACTIVE");
        subscription.setStartDate(LocalDate.now());

        // 4. Save subscription in MySQL
        return subscriptionRepository.save(subscription);
    }

    public List<Subscription> getAllSubscriptions() {
        return subscriptionRepository.findAll();
    }

    public Subscription getSubscriptionById(Long id) {
        return subscriptionRepository.findById(id)
                .orElseThrow(() ->
                        new SubscriptionNotFoundException(
                                "Subscription not found with ID: " + id
                        ));
    }
}
