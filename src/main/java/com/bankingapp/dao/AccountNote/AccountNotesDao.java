package com.bankingapp.dao.AccountNote;

import com.bankingapp.model.AccountNote;
import org.bson.Document;

import java.io.IOException;
import java.util.List;

public interface AccountNotesDao extends AutoCloseable {
    @Override
    void close(); // closes the MongoDB connection
    Document create(AccountNote note) throws IOException; // creates / adds a new note
    List<AccountNote> getNotesByAccountID(Long accountId); // this might have to be a list of notes
    List<AccountNote> getNotesByTags(Long accountId, String tag);
    boolean updateNoteById(String noteId, String note); //note id will be the MongoDB object ID
    boolean addTagByNoteId(String tag, String noteId);
    List<String> getTagsByNoteId(String noteId);
}


