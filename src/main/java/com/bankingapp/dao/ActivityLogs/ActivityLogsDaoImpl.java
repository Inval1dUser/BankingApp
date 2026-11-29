package com.bankingapp.dao.ActivityLogs;

import com.bankingapp.model.ActivityLog;

import java.util.List;

public class ActivityLogsDaoImpl implements ActivityLogsDao {
    @Override
    public ActivityLog create(ActivityLog log) {
        return null;
    }

    @Override
    public List<ActivityLog> getLogsByAccountId(Long accountId) {
        return List.of();
    }

    @Override
    public List<ActivityLog> getLogsByActionType(Long actionType) {
        return List.of();
    }

    @Override
    public boolean updateLogsById(Long accountId, String log) {
        return false;
    }
}
