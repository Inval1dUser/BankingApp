package com.bankingapp.service;

import com.bankingapp.dao.ActivityLogs.ActivityLogsDao;
import com.bankingapp.model.ActivityLog;
import org.bson.Document;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

public class ActivityLogService {
    private final ActivityLogsDao logDao;

    // the actions employees do that get logged
    public static final String VIEW_ACCOUNTS = "VIEW_ACCOUNTS";
    public static final String WIRE_TRANSFER = "WIRE_TRANSFER";
    public static final String FREEZE_ACCOUNT = "FREEZE_ACCOUNT";
    public static final String UNFREEZE_ACCOUNT = "UNFREEZE_ACCOUNT";
    public static final String CREATE_NOTE = "CREATE_NOTE";

    public ActivityLogService(ActivityLogsDao logDao) {
        this.logDao = logDao;
    }

    // records one employee action
    // logs are never edited or deleted from here, so the history can be trusted
    public Document log(Long employeeId, Long customerId, String actionType, String details) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee is required.");
        }
        if (actionType == null || actionType.trim().isEmpty()) {
            throw new IllegalArgumentException("Action type is required.");
        }

        try {
            // the timestamp is left null so the dao stamps the time it was saved
            return logDao.create(new ActivityLog(
                employeeId,
                customerId,
                actionType.trim().toUpperCase(),   // so VIEW_ACCOUNTS is never saved in two forms
                null,
                details
            ));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // everything done for one customer
    public List<ActivityLog> getLogsByCustomerId(Long customerId) {
        if (customerId == null) {
            return List.of();
        }
        return logDao.getLogsByAccountId(customerId);
    }

    // everything of one kind, e.g. every WIRE_TRANSFER
    public List<ActivityLog> getLogsByActionType(String actionType) {
        if (actionType == null || actionType.trim().isEmpty()) {
            return List.of();
        }
        return logDao.getLogsByActionType(actionType.trim().toUpperCase());
    }
}
