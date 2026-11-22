package com.telecom.usage.service;

import com.telecom.usage.entity.OutboxEvent;
import com.telecom.usage.event.UsageRecordedEvent;
import com.telecom.usage.producer.UsageEventProducer;
import com.telecom.usage.repository.OutboxEventRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Component
public class OutboxPublisher {
    private final OutboxEventRepository outboxEventRepository;
    private final UsageEventProducer usageEventProducer;
    private final ObjectMapper objectMapper;

    public OutboxPublisher(OutboxEventRepository outboxEventRepository, UsageEventProducer usageEventProducer, ObjectMapper objectMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.usageEventProducer = usageEventProducer;
        this.objectMapper = objectMapper;
    }
    @Scheduled(fixedDelay = 5000)
    public void publisPendingEvent(){
        for (OutboxEvent outboxEvent : outboxEventRepository.findByStatusOrderByCreatedAtAsc("PENDING")) {
            try {
                UsageRecordedEvent event = objectMapper.readValue(outboxEvent.getPayload(), UsageRecordedEvent.class);
                // Publish event and wait for Kafka acknowledgement
                usageEventProducer.publishUsageEvent(event);
                // Mark as published only after acknowledgement
                outboxEvent.setStatus("PUBLISHED");
                outboxEvent.setPublishedAt(LocalDateTime.now());

                outboxEventRepository.save(outboxEvent);
                System.out.println(
                        "Outbox event published: "
                                + outboxEvent.getEventId()
                );
            } catch (Exception e) {
                System.err.println(
                        "Failed to publish outbox event: "
                                + outboxEvent.getEventId()
                );

                e.printStackTrace();
            }
        }

    }
}
