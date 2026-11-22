package com.telecom.usage.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.telecom.usage.entity.OutboxEvent;
import com.telecom.usage.entity.Usage;
import com.telecom.usage.event.UsageRecordedEvent;
import com.telecom.usage.producer.UsageEventProducer;
import com.telecom.usage.repository.OutboxEventRepository;
import com.telecom.usage.repository.UsageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class UsageService {

    private final UsageRepository usageRepository;
    private final UsageEventProducer usageEventProducer;
    private final ObjectMapper objectMapper;
    private final OutboxEventRepository outboxEventRepository;

    public UsageService(UsageRepository usageRepository, UsageEventProducer usageEventProducer, ObjectMapper objectMapper,
                        OutboxEventRepository outboxEventRepository) {

        this.usageRepository = usageRepository;
        this.usageEventProducer = usageEventProducer;
        this.objectMapper = objectMapper;
        this.outboxEventRepository = outboxEventRepository;
    }
    @Transactional
    public Usage createUsage(Usage usage) {

        Usage savedUsage  = usageRepository.save(usage);
        String eventId = UUID.randomUUID().toString();
        UsageRecordedEvent event = new UsageRecordedEvent(
                eventId,
                savedUsage.getId(),
                savedUsage.getCustomerId(),
                savedUsage.getSubscriptionId(),
                savedUsage.getUsageType(),
                savedUsage.getQuantity(),
                savedUsage.getUsageDate()
        );
        String payload;
        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to serialize usage event", e
            );
        }
        OutboxEvent outboxEvent=new OutboxEvent();
        outboxEvent.setEventId(eventId);
        outboxEvent.setEventType("USAGE_RECORD");
        outboxEvent.setPayload(payload);
        outboxEvent.setStatus("PENDING");
        outboxEvent.setCreatedAt(LocalDateTime.now());

        outboxEventRepository.save(outboxEvent);
       //usageEventProducer.publishUsageEvent(event);
        return  savedUsage;
    }

    public List<Usage> getAllUsages() {
        return usageRepository.findAll();
    }

    public Usage getUsageById(Long id) {
        return usageRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Usage record not found with ID: " + id));
    }

    public List<Usage> getUsageByCustomerId(Long customerId) {
        return usageRepository.findByCustomerId(customerId);
    }

    public List<Usage> getUsageBySubscriptionId(Long subscriptionId) {
        return usageRepository.findBySubscriptionId(subscriptionId);
    }
}