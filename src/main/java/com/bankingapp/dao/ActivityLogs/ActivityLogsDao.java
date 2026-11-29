package com.bankingapp.dao.ActivityLogs;

import com.bankingapp.model.AccountNote;
import com.bankingapp.model.ActivityLog;
import org.bson.BsonObjectId;

import java.util.List;

public interface ActivityLogsDao extends AutoCloseable {
    @Override
    void close(); // closes the MongoDB connection
    boolean create(ActivityLog log);
    List<ActivityLog> getLogsByAccountId(Long accountId); // override with accountId and employeeId options
    List<ActivityLog> getLogsByActionType(String actionType);
    boolean updateLogsById(String logId, String log); // logId is the MongoDB object ID
}
