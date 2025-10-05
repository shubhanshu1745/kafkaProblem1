package com.example.kafkaproblem1.controller;

import com.example.kafkaproblem1.dto.TransferRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class TransferController {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @PostMapping("/transfer")
    public String initiateTransfer(@RequestBody TransferRequest request) {
        String transferId = "TXN-" + UUID.randomUUID().toString().substring(0, 8);

        System.out.println("🚀 Initiating transfer: " + transferId);
        System.out.println("   From Account: " + request.getFromAccountId());
        System.out.println("   To Account: " + request.getToAccountId());
        System.out.println("   Amount: $" + request.getAmount());

        // Publish to Kafka topic for processing
        kafkaTemplate.send("transfers.requests", transferId, request);

        return "Transfer initiated with ID: " + transferId;
    }
}
