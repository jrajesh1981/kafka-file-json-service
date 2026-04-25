package com.example.kafkafilejson.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.kafkafilejson.entity.PremiumInMsgsAct;

@Repository
public interface PremiumInMsgsActRepository extends JpaRepository<PremiumInMsgsAct, Long> {

    Optional<PremiumInMsgsAct> findByFilePath(String filePath);

    List<PremiumInMsgsAct> findByStatus(String status);
}
