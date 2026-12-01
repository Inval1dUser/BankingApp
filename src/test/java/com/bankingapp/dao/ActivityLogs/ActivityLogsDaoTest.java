package com.bankingapp.dao.ActivityLogs;

import com.bankingapp.model.ActivityLog;
import com.bankingapp.util.MongoDB.MongoCollectionHandler;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ActivityLogsDaoTest {

    private static ActivityLog getDefaultActivityLog() {
        return new ActivityLog(
                1L,                          // employeeId
                1L,                          // customerId (Alice in sample_data.sql)
                "TEST_" + UUID.randomUUID(), // actionType (unique, so cleanup only removes this log)
                null,                        // timestamp (set by create())
                "test log"                   // details
        );
    }

    /// matches on actionType, which updateLogsById doesn't change
    private void deleteLogsWithActionType(String actionType) throws IOException {
        try (MongoCollectionHandler handler = new MongoCollectionHandler("BankingDB")) {
            handler.getCollection("activityLogs").deleteMany(Filters.eq("actionType", actionType));
        }
    }

    @Test
    void create() throws IOException {
        /** sudo code
         * get count of existing logs by an account ID (oldCount)
         * create new activity log by that accountID (log1)
         * assertNotNull(log1)
         *
         * get new count of existing logs by that account ID (newCount)
         *
         * tests
         * assertEquals(1, newcount-oldcount)
         */
        ActivityLog log1 = getDefaultActivityLog();

        try (ActivityLogsDao logsDao = new ActivityLogsDaoImpl()) {
            int oldCount = logsDao.getLogsByAccountId(log1.getCustomerId()).size();

            Document created = logsDao.create(log1);
            assertNotNull(created);

            int newCount = logsDao.getLogsByAccountId(log1.getCustomerId()).size();

            assertEquals(1, newCount - oldCount);
        } finally {
            //safely remove even if assertion fails
            deleteLogsWithActionType(log1.getActionType());
        }
    }

    @Test
    void updateLogsById() throws IOException {
        /** sudo code
         * get logs associated with an existing accountID in db (List<ActivityLogs> idLogs)
         * update all logs with a set string (newString)
         * get new List<activityLogs> (newLogs) of all associated activityLogs
         *
         * check through .stream() they are updated with the new string and match previous fields throuhg assertEquals()
         *
         * tests
         * forEach(log in newLogs
         *         assertEqual(newLog.customerId, oldLog.customerId),
         *         assertEqual(newLog.employeeId, oldLog.employeeId),
         *         assertNotEqual(newLog.log, oldLog.log)
         *         assertEqual(newLog.log, newString)
         *        )
         */
        // used a fake customer ID, so we can't overwrite real logs
        long customerId = ThreadLocalRandom.current().nextLong(9_000_000_000L, 10_000_000_000L);
        ActivityLog first = getDefaultActivityLog(), second = getDefaultActivityLog();

        first.setCustomerId(customerId);
        second.setCustomerId(customerId);
        String newString = "updated details";

        try (ActivityLogsDao logsDao = new ActivityLogsDaoImpl()) {
            Document createdFirst = logsDao.create(first);
            Document createdSecond = logsDao.create(second);
            assertNotNull(createdFirst);
            assertNotNull(createdSecond);

            List<ActivityLog> idLogs = logsDao.getLogsByAccountId(customerId);
            assertEquals(2, idLogs.size());

            // the returned logs have no IDs, so take them from the created documents
            for (Document created : List.of(createdFirst, createdSecond)) {
                assertTrue(logsDao.updateLogsById(created.getObjectId("_id").toHexString(), newString));
            }

            List<ActivityLog> newLogs = logsDao.getLogsByAccountId(customerId);
            assertEquals(idLogs.size(), newLogs.size());

            // actionType is unique per test log, so it pairs each new log with its old one
            Map<String, ActivityLog> oldByType = idLogs.stream()
                    .collect(Collectors.toMap(ActivityLog::getActionType, Function.identity()));

            newLogs.forEach(newLog -> {
                ActivityLog oldLog = oldByType.get(newLog.getActionType());
                assertNotNull(oldLog);
                assertAll(
                        () -> assertEquals(oldLog.getCustomerId(), newLog.getCustomerId()),
                        () -> assertEquals(oldLog.getEmployeeId(), newLog.getEmployeeId()),
                        () -> assertEquals(oldLog.getTimestamp(), newLog.getTimestamp()),
                        () -> assertNotEquals(oldLog.getDetails(), newLog.getDetails()),
                        () -> assertEquals(newString, newLog.getDetails())
                );
            });
        } finally {
            deleteLogsWithActionType(first.getActionType());
            deleteLogsWithActionType(second.getActionType());
        }
    }
}
