package com.example.kafkaproblem1.service;

import com.example.kafkaproblem1.dto.TransferNotification;
import com.example.kafkaproblem1.dto.TransferRequest;
import com.example.kafkaproblem1.entity.Account;
import com.example.kafkaproblem1.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;

@Service
public class LedgerService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "transfers.requests", groupId = "ledger-service-group")
    @Transactional
    public void processTransfer(TransferRequest request,
                                @Header(KafkaHeaders.RECEIVED_KEY) String transferId) {

        System.out.println("💰 Processing transfer: " + transferId);

        try {
            // Step 1: Fetch accounts
            Account fromAccount = accountRepository.findById(request.getFromAccountId())
                    .orElseThrow(() -> new RuntimeException("From account not found: " + request.getFromAccountId()));

            Account toAccount = accountRepository.findById(request.getToAccountId())
                    .orElseThrow(() -> new RuntimeException("To account not found: " + request.getToAccountId()));

            // Step 2: Check balance
            if (fromAccount.getBalance() < request.getAmount()) {
                throw new RuntimeException("Insufficient balance. Available: $" + fromAccount.getBalance() +
                        ", Required: $" + request.getAmount());
            }

            // 🚨 UNCOMMENT THE NEXT 3 LINES TO SIMULATE A FAILURE FOR TESTING 🚨
             if (toAccount.getAccountHolder().equals("Bob Smith")) {
                 throw new RuntimeException("Simulating a processing failure for Bob!");
             }

            // Step 3: Perform transfer
            fromAccount.setBalance(fromAccount.getBalance() - request.getAmount());
            toAccount.setBalance(toAccount.getBalance() + request.getAmount());

            accountRepository.save(fromAccount);
            accountRepository.save(toAccount);

            System.out.println("✅ Database updated successfully");

            // Step 4: Publish notification
            TransferNotification notification = new TransferNotification(
                    transferId,
                    "SUCCESS",
                    "Transfer of $" + request.getAmount() + " completed successfully"
            );

            kafkaTemplate.send("transfers.notifications", transferId, notification);
            System.out.println("✅ Success notification published to Kafka");

        } catch (Exception e) {
            System.err.println("❌ Transfer failed: " + e.getMessage());

            TransferNotification notification = new TransferNotification(
                    transferId,
                    "FAILURE",
                    "Transfer failed: " + e.getMessage()
            );

            kafkaTemplate.send("transfers.notifications", transferId, notification);

            throw new RuntimeException("Transfer processing failed", e);
        }
    }
}
