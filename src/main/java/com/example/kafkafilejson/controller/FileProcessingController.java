package com.example.kafkafilejson.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.kafkafilejson.entity.PremiumInMsgsAct;
import com.example.kafkafilejson.repository.PremiumInMsgsActRepository;
import com.example.kafkafilejson.service.FileParserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/v1/files")
public class FileProcessingController {

    private final FileParserService fileParserService;
    private final PremiumInMsgsActRepository repository;
    private final ObjectMapper objectMapper;

    public FileProcessingController(FileParserService fileParserService,
                                     PremiumInMsgsActRepository repository,
                                     ObjectMapper objectMapper) {
        this.fileParserService = fileParserService;
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    /**
     * Manually trigger file processing by providing a file path.
     * POST /api/v1/files/process
     * Body: { "filePath": "/path/to/file.txt" }
     */
    @PostMapping("/process")
    public ResponseEntity<PremiumInMsgsAct> processFile(@RequestBody Map<String, String> request) {
        String filePath = request.get("filePath");
        if (filePath == null || filePath.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        PremiumInMsgsAct result = fileParserService.processFile(filePath);
        return ResponseEntity.ok(result);
    }

    /**
     * Get parsed JSON by record ID.
     * GET /api/v1/files/{id}/json
     */
    @GetMapping("/{id}/json")
    public ResponseEntity<Map<String, String>> getJsonById(@PathVariable Long id) {
        var optionalEntity = repository.findById(id)
                .filter(entity -> entity.getProcessedJson() != null);

        if (optionalEntity.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {
            Map<String, String> json = objectMapper.readValue(
                    optionalEntity.get().getProcessedJson(),
                    new TypeReference<Map<String, String>>() {});
            return ResponseEntity.ok(json);
        } catch (JsonProcessingException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get the full record by ID.
     * GET /api/v1/files/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<PremiumInMsgsAct> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get all records, optionally filtered by status.
     * GET /api/v1/files?status=SUCCESS
     */
    @GetMapping
    public ResponseEntity<List<PremiumInMsgsAct>> getAll(@RequestParam(required = false) String status) {
        List<PremiumInMsgsAct> results;
        if (status != null && !status.isBlank()) {
            results = repository.findByStatus(status);
        } else {
            results = repository.findAll();
        }
        return ResponseEntity.ok(results);
    }
}
