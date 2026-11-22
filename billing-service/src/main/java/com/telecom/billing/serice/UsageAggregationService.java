 package com.telecom.billing.serice;

import com.telecom.billing.entity.ProcessedUsageEvent;
import com.telecom.billing.entity.UsageSummary;
import com.telecom.billing.event.UsageRecordedEvent;
import com.telecom.billing.repository.ProcessedUsageEventRepository;
import com.telecom.billing.repository.UsageSummaryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;

 @Service
public class UsageAggregationService {

    private final ProcessedUsageEventRepository eventRepository;
    private final UsageSummaryRepository summaryRepository;

    public UsageAggregationService(
            ProcessedUsageEventRepository eventRepository,
            UsageSummaryRepository summaryRepository) {

        this.eventRepository = eventRepository;
        this.summaryRepository = summaryRepository;
    }

    @Transactional
    public void processUsageEvent(UsageRecordedEvent event) {

        //  Testing for Dead Letter Queue
//        if ("TEST_FAILURE".equals(event.usageType())) {
//            throw new RuntimeException("Testing Kafka retry and DLQ");
//        }

        // Check whether this event was already processed
        boolean alreadyProcessed =
                eventRepository.existsByEventId(event.eventId());

        if (alreadyProcessed) {
            System.out.println(
                    "Duplicate event ignored: " + event.eventId()
            );
            return;
        }

        System.out.println(
                "New usage event received: " + event.eventId()
        );

        ProcessedUsageEvent processedEvent = new ProcessedUsageEvent();

        processedEvent.setEventId(event.eventId());
        processedEvent.setUsageId(event.usageId());
        processedEvent.setCustomerId(event.customerId());
        processedEvent.setSubscriptionId(event.subscriptionId());
        processedEvent.setUsageType(event.usageType());
        processedEvent.setQuantity(event.quantity());
        processedEvent.setUsageDate(event.usageDate());
        processedEvent.setProcessedAt(LocalDateTime.now());

        eventRepository.save(processedEvent);

        System.out.println("Usage event saved in MySQL");

        // Get or create monthly summary
        UsageSummary summary = getOrCreateSummary(event);
        // 4. Add usage quantity
        updateUsageSummary(summary, event);
        // 5. Save summary
        summaryRepository.save(summary);
        System.out.println("Usage event processed successfully");
    }


     private UsageSummary getOrCreateSummary(UsageRecordedEvent event) {

         String billingMonth =
                 YearMonth.from(event.usageDate()).toString();

         return summaryRepository
                 .findByCustomerIdAndSubscriptionIdAndBillingMonth(
                         event.customerId(),
                         event.subscriptionId(),
                         billingMonth
                 )
                 .orElseGet(() -> {

                     UsageSummary summary = new UsageSummary();

                     summary.setCustomerId(event.customerId());
                     summary.setSubscriptionId(event.subscriptionId());
                     summary.setBillingMonth(billingMonth);

                     summary.setTotalDataGb(BigDecimal.ZERO);
                     summary.setTotalCallMinutes(BigDecimal.ZERO);
                     summary.setTotalSms(0L);

                     summary.setCreatedAt(LocalDateTime.now());
                     summary.setUpdatedAt(LocalDateTime.now());

                     return summary;
                 });
     }
     private void updateUsageSummary(UsageSummary summary,
             UsageRecordedEvent event) {

         if ("DATA".equalsIgnoreCase(event.usageType())) {
             summary.setTotalDataGb(
                     summary.getTotalDataGb().add(event.quantity())
             );

         } else if ("CALL".equalsIgnoreCase(event.usageType())) {
             summary.setTotalCallMinutes(
                     summary.getTotalCallMinutes().add(event.quantity())
             );

         } else if ("SMS".equalsIgnoreCase(event.usageType())) {
             summary.setTotalSms(
                     summary.getTotalSms() + event.quantity().longValueExact()
             );

         } else {
             throw new IllegalArgumentException(
                     "Invalid usage type: " + event.usageType()
             );
         }

         summary.setUpdatedAt(LocalDateTime.now());
     }
}