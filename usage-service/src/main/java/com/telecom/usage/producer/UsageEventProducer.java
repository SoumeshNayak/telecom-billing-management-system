package com.telecom.usage.producer;

import com.telecom.usage.event.UsageRecordedEvent;
import lombok.extern.apachecommons.CommonsLog;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class UsageEventProducer {
    private static final String TOPIC = "usage-events";
    private final KafkaTemplate<String, UsageRecordedEvent> kafkaTemplate;

    public UsageEventProducer(KafkaTemplate<String, UsageRecordedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishUsageEvent(UsageRecordedEvent event) {
        try {
            kafkaTemplate.send(
                    TOPIC,
                    event.eventId(),
                    event
            ).get();
            System.out.println(
                    "Kafka acknowledged event: " + event.eventId()
            );
        }catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Kafka publishing interrupted", e
            );
        }catch (java.util.concurrent.ExecutionException e) {

            throw new IllegalStateException(
                    "Failed to publish usage event to Kafka", e
            );
        }



        System.out.println("Usage event sent to Kafka: " + event.eventId());
    }
}
