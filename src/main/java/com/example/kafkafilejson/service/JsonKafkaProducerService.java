package com.example.kafkafilejson.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class JsonKafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(JsonKafkaProducerService.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.kafka.topic.output}")
    private String outputTopic;

    public JsonKafkaProducerService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendJson(String json) {
        kafkaTemplate.send(outputTopic, json)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish JSON to topic {}: {}", outputTopic, ex.getMessage());
                    } else {
                        log.info("Published JSON to topic {} at offset {}",
                                outputTopic,
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
