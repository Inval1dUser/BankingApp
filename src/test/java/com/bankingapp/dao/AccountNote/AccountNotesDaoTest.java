package com.bankingapp.dao.AccountNote;

import com.bankingapp.model.Account;
import com.bankingapp.model.AccountNote;
import com.bankingapp.util.MongoDB.MongoCollectionHandler;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AccountNotesDaoTest {

    private static AccountNote getDefaultAccountNote() {
        return new AccountNote(
                1000000001L,                      // accountId (exists in sample_data.sql)
                1L,                               // employeeId
                "test note " + UUID.randomUUID(), // unique
                List.of("test"),
                null                              // timestamp (set by create())
        );
    }

    /// the DAO has no delete, so remove the test note through the collection
    private void deleteNotesWithText(String text) throws IOException {
        try (MongoCollectionHandler handler = new MongoCollectionHandler("BankingDB")) {
            handler.getCollection("accountNotes").deleteMany(Filters.eq("note", text));
        }
    }

    private Document findNoteById(ObjectId id) throws IOException {
        try (MongoCollectionHandler handler = new MongoCollectionHandler("BankingDB")) {
            return handler.getCollection("accountNotes").find(Filters.eq("_id", id)).first();
        }
    }

    private void deleteNoteById(ObjectId id) throws IOException {
        try (MongoCollectionHandler handler = new MongoCollectionHandler("BankingDB")) {
            handler.getCollection("accountNotes").deleteOne(Filters.eq("_id", id));
        }
    }

    @Test
    @Order(1)
    void create() throws IOException {
        /** sudo code
         * to do
         * get Notes by an existing account ID
         * get count of them
         * create new account note by that accountID
         *
         * get new count of notes by the initial ID
         *
         *
         * assertEquals(1, newCount-oldcount)
         * get leftover notes mongodb objectId (_id)
         */
        AccountNote note = getDefaultAccountNote();

        try (AccountNotesDao notesDao = new AccountNotesDaoImpl()) {
            int oldCount = notesDao.getNotesByAccountID(note.getAccountId()).size();

            Document created = notesDao.create(note);
            assertNotNull(created);
            assertNotNull(created.getObjectId("_id"));

            List<AccountNote> notes = notesDao.getNotesByAccountID(note.getAccountId());

            assertAll(
                    () -> assertEquals(1, notes.size() - oldCount),
                    () -> assertTrue(notes.stream().anyMatch(n -> note.getNote().equals(n.getNote())))
            );
        } finally {
            //safely remove even if assertion fails
            deleteNotesWithText(note.getNote());
        }
    }

    @Test
    void updateNoteById() throws IOException {
        /** sudo code
         * to do
         * create a new account note by an existing ID
         * get that notes mongoDB object ID (objID)
         * updateNoteById(id, "somethingNew")
         *
         * assertEquals(getNotesByAccountID.note where _id = objID, "somethingNew)
         */
        AccountNote note = getDefaultAccountNote();
        ObjectId objID = null;

        try (AccountNotesDao notesDao = new AccountNotesDaoImpl()) {
            Document created = notesDao.create(note);
            assertNotNull(created);
            objID = created.getObjectId("_id");

            assertTrue(notesDao.updateNoteById(objID.toHexString(), "somethingNew"));

            // getNotesByAccountID doesn't return IDs, so look the note up by _id
            Document updated = findNoteById(objID);
            assertNotNull(updated);
            assertEquals("somethingNew", updated.getString("note"));
        } finally {
            if (objID != null) {
                deleteNoteById(objID);
            }
        }
    }

    @Test
    void addTagByNoteId() throws IOException {
        /** sudo code
         * create new note by existing ID
         * get current list of note tags (tagList)
         * assertNotNull(tagList)
         *
         * int oldSize = tagList.size();
         * String newTag = "newTag"
         * addTagByNoteId(newTag);
         * int newSize = tagList.size();
         *
         * get new list of note tags (newTagList)
         * newTagList.removeAll(tagList)
         * tests
         *
         * assertEquals(1, newSize - oldSize)
         * assertEquals(newTag, newTagList.at(0))
         */
        AccountNote note = getDefaultAccountNote();
        ObjectId objID = null;

        try (AccountNotesDao notesDao = new AccountNotesDaoImpl()) {
            Document created = notesDao.create(note);
            assertNotNull(created);
            objID = created.getObjectId("_id");
            String noteId = objID.toHexString();

            List<String> tagList = notesDao.getTagsByNoteId(noteId);
            assertNotNull(tagList);

            int oldSize = tagList.size();
            String newTag = "newTag";
            assertTrue(notesDao.addTagByNoteId(newTag, noteId));

            // fetch again, since tagList doesn't update itself
            List<String> newTagList = new ArrayList<>(notesDao.getTagsByNoteId(noteId));
            int newSize = newTagList.size();
            newTagList.removeAll(tagList);

            assertAll(
                    () -> assertEquals(1, newSize - oldSize),
                    () -> assertEquals(List.of(newTag), newTagList)
            );
        } finally {
            if (objID != null) {
                deleteNoteById(objID);
            }
        }
    }

    @Test
    @DisplayName("Add tags, skips duplicates and rejects blanks")
    void addTagTestEdgecases() throws IOException {
        AccountNote note = getDefaultAccountNote();
        ObjectId objID = null;

        try (AccountNotesDao notesDao = new AccountNotesDaoImpl()) {
            Document created = notesDao.create(note);
            assertNotNull(created);
            objID = created.getObjectId("_id");
            String noteId = objID.toHexString();

            assertTrue(notesDao.addTagByNoteId("newTag", noteId));
            List<String> tagList = notesDao.getTagsByNoteId(noteId);
            assertTrue(tagList.contains("newTag"));

            // a duplicate still returns true, because the note was matched
            assertTrue(notesDao.addTagByNoteId("newTag", noteId));

            assertAll(
                    () -> assertFalse(notesDao.addTagByNoteId("", noteId)),
                    () -> assertFalse(notesDao.addTagByNoteId("   ", noteId)),
                    () -> assertFalse(notesDao.addTagByNoteId(null, noteId))
            );

            // neither the duplicate nor the blanks changed the tags
            assertEquals(tagList, notesDao.getTagsByNoteId(noteId));
        } finally {
            if (objID != null) {
                deleteNoteById(objID);
            }
        }
    }
}
