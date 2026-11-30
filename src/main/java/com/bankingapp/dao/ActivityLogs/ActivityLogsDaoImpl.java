package com.bankingapp.dao.ActivityLogs;

import com.bankingapp.model.ActivityLog;
import com.bankingapp.util.MongoDB.MongoCollectionHandler;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ActivityLogsDaoImpl implements ActivityLogsDao {
    private final MongoCollectionHandler handler;
    private final MongoCollection<Document> collection;

    public ActivityLogsDaoImpl() throws IOException {
        handler = new MongoCollectionHandler("BankingDB");
        collection = handler.getCollection("activityLogs");
    }

    @Override
    public void close() {
        handler.close();
    }

    @Override
    public Document create(ActivityLog log) throws IOException {
        Document activityLog = new Document()
                .append("_id", new ObjectId())
                .append("employeeId", log.getEmployeeId())
                .append("customerId", log.getCustomerId())
                .append("actionType", log.getActionType())
                .append("timestamp", (log.getTimestamp() != null) ?
                        log.getTimestamp() : Date.from(Instant.now()))
                .append("details", log.getDetails());
        InsertOneResult result = collection.insertOne(activityLog);
        return result.wasAcknowledged() ? activityLog : null;
    }

    @Override
    public List<ActivityLog> getLogsByAccountId(Long accountId) {
        List<ActivityLog> logs = new ArrayList<>();
        for (Document document : collection.find(Filters.eq("customerId", accountId))) {
            logs.add(toActivityLog(document));
        }

        return logs;
    }

    private ActivityLog toActivityLog(Document doc) {
        Date timestamp = doc.getDate("timestamp");
        ActivityLog log = new ActivityLog(
                doc.getLong("employeeId"),
                doc.getLong("customerId"),
                doc.getString("actionType"),
                (timestamp == null) ? null : LocalDateTime.ofInstant(timestamp.toInstant(), ZoneOffset.UTC),
                doc.getString("details"));

        return log;
    }

    @Override
    public List<ActivityLog> getLogsByActionType(String actionType) {
        List<ActivityLog> logs = new ArrayList<>();
        for (Document document : collection.find(Filters.eq("actionType", actionType))) {
            logs.add(toActivityLog(document));
        }

        return logs;
    }

    @Override
    public boolean updateLogsById(String logId, String log) {
        if (!isValidId(logId)) { return false; }
        UpdateResult result = collection.updateOne(
                Filters.eq("_id", new ObjectId(logId)),
                Updates.set("details", log));

        return result.getMatchedCount() > 0;
    }

    private boolean isValidId(String logId) {
        return logId != null && ObjectId.isValid(logId);
    }
}
