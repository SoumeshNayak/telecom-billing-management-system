package com.telecom.billing.consumer;

import com.telecom.billing.event.UsageRecordedEvent;
import com.telecom.billing.serice.UsageAggregationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UsageEventConsumer {
    private final UsageAggregationService aggregationService;

    public UsageEventConsumer(UsageAggregationService aggregationService) {
        this.aggregationService = aggregationService;
    }

    @KafkaListener(
            topics = "usage-events",
            groupId = "billing-service-group"
    )
    public void consumeUsageEvent(UsageRecordedEvent event) {

        System.out.println("========== USAGE EVENT RECEIVED ==========");

        System.out.println("Event ID: " + event.eventId());
        System.out.println("Customer ID: " + event.customerId());
        System.out.println("Subscription ID: " + event.subscriptionId());
        System.out.println("Usage Type: " + event.usageType());
        System.out.println("Quantity: " + event.quantity());
        System.out.println("Usage Date: " + event.usageDate());

        System.out.println("==========================================");
        System.out.println("Received usage event: " + event.eventId());

        aggregationService.processUsageEvent(event);
    }
}
