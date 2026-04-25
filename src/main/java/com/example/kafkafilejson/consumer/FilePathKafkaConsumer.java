package com.example.kafkafilejson.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.kafkafilejson.entity.PremiumInMsgsAct;
import com.example.kafkafilejson.service.FileParserService;
import com.example.kafkafilejson.service.JsonKafkaProducerService;

@Component
public class FilePathKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(FilePathKafkaConsumer.class);

    private final FileParserService fileParserService;
    private final JsonKafkaProducerService producerService;

    public FilePathKafkaConsumer(FileParserService fileParserService,
                                 JsonKafkaProducerService producerService) {
        this.fileParserService = fileParserService;
        this.producerService = producerService;
    }

    @KafkaListener(topics = "${app.kafka.topic.input}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(String filePath) {
        log.info("Received file path from Kafka: {}", filePath);

        PremiumInMsgsAct result = fileParserService.processFile(filePath);

        if ("SUCCESS".equals(result.getStatus()) && result.getProcessedJson() != null) {
            producerService.sendJson(result.getProcessedJson());
            log.info("Published parsed JSON to output topic for file: {}", filePath);
        } else {
            log.warn("File processing failed for: {} - {}", filePath, result.getErrorMessage());
        }
    }
}
