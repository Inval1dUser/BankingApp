package com.bankingapp.dao.ActivityLogs;

import com.bankingapp.model.AccountNote;
import com.bankingapp.model.ActivityLog;
import org.bson.BsonObjectId;

import java.util.List;

public interface ActivityLogsDao {
    ActivityLog create(ActivityLog log);
    List<ActivityLog> getLogsByAccountId(Long accountId); // override with accountId and employeeId options
    List<ActivityLog> getLogsByActionType(Long actionType);
    boolean updateLogsById(Long accountId, String log);
}
