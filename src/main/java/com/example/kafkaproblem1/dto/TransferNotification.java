package com.example.kafkaproblem1.dto;

import java.time.LocalDateTime;

public class TransferNotification {
    private String transferId;
    private String status; // SUCCESS or FAILURE
    private String message;
    private LocalDateTime timestamp;

    // Constructors
    public TransferNotification() {}

    public TransferNotification(String transferId, String status, String message) {
        this.transferId = transferId;
        this.status = status;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public String getTransferId() { return transferId; }
    public void setTransferId(String transferId) { this.transferId = transferId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
