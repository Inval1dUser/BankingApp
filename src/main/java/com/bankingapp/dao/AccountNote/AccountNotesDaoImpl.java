package com.bankingapp.dao.AccountNote;

import com.bankingapp.model.AccountNote;
import com.bankingapp.util.MongoDB.MongoCollectionHandler;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


public class AccountNotesDaoImpl implements AccountNotesDao {
    private static MongoCollectionHandler handler;
    private static MongoCollection<Document> collection;


    @Override
    public void AccountNotes() throws IOException {
        handler = new MongoCollectionHandler("BankingDB");
        collection = handler.getCollection("accountNotes");
    }

    @Override
    public boolean create(AccountNote note) throws IOException {
        MongoCollectionHandler handler = new MongoCollectionHandler("BankingDB");
        MongoCollection<Document> collection = handler.getCollection("accountNotes");

        Document accountNote = new Document()
                .append("_id", new ObjectId()) // optional; MongoDB can generate this automatically
                .append("accountId", note.getAccountId())
                .append("employeeId", note.getEmployeeId())
                .append("note", note.getNote())
                .append("tags", note.getTags())
                .append("timestamp", (note.getTimestamp() != null) ?
                        note.getTimestamp() : Date.from(Instant.now()
                ));

        InsertOneResult result = collection.insertOne(accountNote);
        return result.wasAcknowledged();
    }

    @Override
    public List<AccountNote> getNotesByAccountID(Long accountId) {
        List<AccountNote> notes = new ArrayList<>();
        for (Document doc : collection.find(Filters.eq("accountId", accountId))) {
            notes.add(toAccountNote(doc));
        }

        return notes;
    }

    private AccountNote toAccountNote(Document doc) {
        Date timestamp = doc.getDate("timestamp");
        AccountNote note = new AccountNote(
                doc.getLong("accountId"),
                doc.getLong("employeeId"),
                doc.getString("note"),
                doc.getList("tags", String.class, new ArrayList<>()),
                (timestamp == null) ? null : LocalDateTime.ofInstant(timestamp.toInstant(), ZoneOffset.UTC));
        return note;
    }

    @Override
    public List<AccountNote> getNotesByTags(Long accountId, String tag) {
        List<AccountNote> notes = List.of();
        for (Document doc : collection.find(Filters.eq("tags", tag))) {
            notes.add(toAccountNote(doc));
        }

        return notes;
    }

    public List<AccountNote> getNotesByTags(Long accountId, List<String> tags) {
        List<AccountNote> notes = List.of();
        for (Document doc : collection.find(Filters.eq("tags", tags))) {
            notes.add(toAccountNote(doc));
        }

        return notes;
    }

    @Override
    public boolean updateNoteById(String noteId, String note) {
        if (!isValidId(noteId)) { return false; }
        UpdateResult result = collection.updateOne(
                Filters.eq("_id", new ObjectId(noteId)),
                Updates.set("note", note));
        return result.getMatchedCount() > 0;
    }

    @Override
    public boolean addTagByNoteId(String tag, String noteId) {
        if (!isValidId(noteId) || tag == null || tag.isBlank()) {
            return false;
        }
        // addToSet skips the tag if the note already has it
        UpdateResult result = collection.updateOne(
                Filters.eq("_id", new ObjectId(noteId)),
                Updates.addToSet("tags", tag));
        return result.getMatchedCount() > 0;
    }

    @Override
    public List<String> getTagsByNoteId(String noteId) {
        if (!isValidId(noteId)) {
            return new ArrayList<>();
        }

        Document doc = collection.find(Filters.eq("_id", new ObjectId(noteId)))
                .projection(Projections.include("tags"))
                .first();

        if (doc == null) {
            return new ArrayList<>();
        }
        return doc.getList("tags", String.class, new ArrayList<>());
    }

    private boolean isValidId(String noteId) {
        return noteId != null && ObjectId.isValid(noteId);
    }

}
