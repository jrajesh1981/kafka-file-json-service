package com.example.kafkafilejson.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "premium_in_msgs_Act")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PremiumInMsgsAct {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "premium_msgs_seq")
    @SequenceGenerator(name = "premium_msgs_seq", sequenceName = "PREMIUM_MSGS_SEQ", allocationSize = 1)
    private Long id;

    @Column(name = "file_path", length = 500)
    private String filePath;

    @Lob
    @Column(name = "message_data", columnDefinition = "BLOB")
    private byte[] messageData;

    @Column(name = "processed_json", columnDefinition = "CLOB")
    private String processedJson;

    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
