package com.priyansu.user.logging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class KafkaLogProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper;

    @Autowired
    public KafkaLogProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }


    @Async("virtualThreadExecutor")
    public CompletableFuture<SendResult<String, String>> sendLog(String topic, Map<String, Object> logData) {
        try {
            String logMessage = objectMapper.writeValueAsString(logData);
            return kafkaTemplate.send(topic, logMessage)
                                .whenComplete((result, ex) -> {
                                    if (ex != null) {
                                        log.error("Failed to send log to Kafka", ex);
                                    }
                                });
        } catch (Exception e) {
            log.error("Failed to serialize log data", e);
            return CompletableFuture.failedFuture(e);
        }
    }
}
