package com.example.kafkafilejson.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.kafkafilejson.entity.PremiumInMsgsAct;
import com.example.kafkafilejson.repository.PremiumInMsgsActRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class FileParserService {

    private static final Logger log = LoggerFactory.getLogger(FileParserService.class);

    private final PremiumInMsgsActRepository repository;
    private final ObjectMapper objectMapper;

    public FileParserService(PremiumInMsgsActRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    /**
     * Reads a txt file at the given path, parses key:value lines,
     * stores the raw content as BLOB in the database, and returns the parsed JSON.
     */
    public PremiumInMsgsAct processFile(String filePath) {
        Path path = Paths.get(filePath.trim());

        if (!Files.exists(path)) {
            log.error("File not found: {}", filePath);
            return saveError(filePath, null, "File not found: " + filePath);
        }

        if (!Files.isReadable(path)) {
            log.error("File is not readable: {}", filePath);
            return saveError(filePath, null, "File is not readable: " + filePath);
        }

        try {
            byte[] rawContent = Files.readAllBytes(path);
            List<String> lines = Files.readAllLines(path);

            Map<String, String> keyValuePairs = parseKeyValuePairs(lines);
            String jsonOutput = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(keyValuePairs);

            log.info("Parsed {} key-value pairs from {}", keyValuePairs.size(), filePath);

            PremiumInMsgsAct entity = PremiumInMsgsAct.builder()
                    .filePath(filePath.trim())
                    .messageData(rawContent)
                    .processedJson(jsonOutput)
                    .status("SUCCESS")
                    .processedAt(LocalDateTime.now())
                    .build();

            return repository.save(entity);

        } catch (IOException e) {
            log.error("Error reading file {}: {}", filePath, e.getMessage());
            return saveError(filePath, null, "Error reading file: " + e.getMessage());
        }
    }

    /**
     * Parses lines in key:value format into a Map.
     * Blank lines and lines without a colon are skipped.
     */
    private Map<String, String> parseKeyValuePairs(List<String> lines) {
        Map<String, String> keyValuePairs = new LinkedHashMap<>();

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || !trimmed.contains(":")) {
                log.warn("Skipping invalid line: '{}'", trimmed);
                continue;
            }

            int colonIndex = trimmed.indexOf(':');
            String key = trimmed.substring(0, colonIndex).trim();
            String value = trimmed.substring(colonIndex + 1).trim();

            if (!key.isEmpty()) {
                keyValuePairs.put(key, value);
            }
        }

        return keyValuePairs;
    }

    private PremiumInMsgsAct saveError(String filePath, byte[] rawContent, String errorMessage) {
        PremiumInMsgsAct entity = PremiumInMsgsAct.builder()
                .filePath(filePath != null ? filePath.trim() : null)
                .messageData(rawContent)
                .status("ERROR")
                .errorMessage(errorMessage)
                .processedAt(LocalDateTime.now())
                .build();

        return repository.save(entity);
    }
}
