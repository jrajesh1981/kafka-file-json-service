package com.example.kafkafilejson.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.kafkafilejson.entity.PremiumInMsgsAct;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
class FileParserServiceTest {

    @Autowired
    private FileParserService fileParserService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldParseKeyValueFile(@TempDir Path tempDir) throws IOException {
        Path testFile = tempDir.resolve("test.txt");
        Files.writeString(testFile, """
                name:John Doe
                age:30
                city:New York
                email:john@example.com
                """);

        PremiumInMsgsAct result = fileParserService.processFile(testFile.toString());

        assertThat(result.getStatus()).isEqualTo("SUCCESS");
        assertThat(result.getProcessedJson()).isNotNull();
        assertThat(result.getMessageData()).isNotNull();

        Map<String, String> parsed = objectMapper.readValue(
                result.getProcessedJson(),
                new TypeReference<Map<String, String>>() {});

        assertThat(parsed).containsEntry("name", "John Doe");
        assertThat(parsed).containsEntry("age", "30");
        assertThat(parsed).containsEntry("city", "New York");
        assertThat(parsed).containsEntry("email", "john@example.com");
    }

    @Test
    void shouldHandleFileNotFound() {
        PremiumInMsgsAct result = fileParserService.processFile("/nonexistent/path/file.txt");

        assertThat(result.getStatus()).isEqualTo("ERROR");
        assertThat(result.getErrorMessage()).contains("File not found");
    }

    @Test
    void shouldSkipBlankAndInvalidLines(@TempDir Path tempDir) throws IOException {
        Path testFile = tempDir.resolve("test.txt");
        Files.writeString(testFile, """
                key1:value1
                
                invalid-line-without-colon
                key2:value2
                """);

        PremiumInMsgsAct result = fileParserService.processFile(testFile.toString());

        assertThat(result.getStatus()).isEqualTo("SUCCESS");

        Map<String, String> parsed = objectMapper.readValue(
                result.getProcessedJson(),
                new TypeReference<Map<String, String>>() {});

        assertThat(parsed).hasSize(2);
        assertThat(parsed).containsEntry("key1", "value1");
        assertThat(parsed).containsEntry("key2", "value2");
    }

    @Test
    void shouldHandleValuesWithColons(@TempDir Path tempDir) throws IOException {
        Path testFile = tempDir.resolve("test.txt");
        Files.writeString(testFile, """
                url:https://example.com
                time:10:30:00
                """);

        PremiumInMsgsAct result = fileParserService.processFile(testFile.toString());

        assertThat(result.getStatus()).isEqualTo("SUCCESS");

        Map<String, String> parsed = objectMapper.readValue(
                result.getProcessedJson(),
                new TypeReference<Map<String, String>>() {});

        assertThat(parsed).containsEntry("url", "https://example.com");
        assertThat(parsed).containsEntry("time", "10:30:00");
    }
}
