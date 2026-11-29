package com.bankingapp.model;

import org.bson.Document;

import java.time.LocalDateTime;

public class ActivityLog extends Document {

    private Long employeeId;
    private Long customerId;
    private String actionType;
    private LocalDateTime timestamp;
    private String details;

    public ActivityLog() {}

    public ActivityLog(Long employeeId, Long customerId,
                       String actionType, LocalDateTime timestamp,
                       String details) {
        this.employeeId = employeeId;
        this.customerId = customerId;
        this.actionType = actionType;
        this.timestamp = timestamp;
        this.details = details;
    }

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
