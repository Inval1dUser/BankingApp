package com.bankingapp.model;


import org.bson.Document;

import java.time.LocalDateTime;
import java.util.List;

public class AccountNote extends Document {
    private Long accountId;
    private Long employeeId;
    private String note;
    private List<String> tags;
    private LocalDateTime timestamp;

    public AccountNote() {}

    public AccountNote(Long accountId, Long employeeId,
                       String note, List<String> tags,
                       LocalDateTime timestamp) {
        this.accountId = accountId;
        this.employeeId = employeeId;
        this.note = note;
        this.tags = tags;
        this.timestamp = timestamp;
    }

    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }




}
