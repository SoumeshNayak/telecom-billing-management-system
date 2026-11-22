package com.telecom.billing.config;

import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfig {
    @Bean
    public DefaultErrorHandler errorHandler(
            KafkaTemplate<String,Object> kafkaTemplate
    ){

        DeadLetterPublishingRecoverer recoverer=
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate,
                        (record, exception)->
                                new TopicPartition(
                                        "usage-events-dlq",
                                        record.partition()
                                )
                );
        // 3 retries, with 2 seconds between attempts
        FixedBackOff fixedBackOff=new FixedBackOff(
                2000L,3L
        );
        return new DefaultErrorHandler(recoverer,fixedBackOff);
    }
}
