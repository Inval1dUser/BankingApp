package com.bankingapp.dao.AccountNote;

import com.bankingapp.model.AccountNote;
import org.bson.BsonObjectId;

import java.util.ArrayList;
import java.util.List;

public interface AccountNotesDao {
    AccountNote create(AccountNote note); // creates / adds a new note
    List<AccountNote> getNotesByAccountID(Long accountId); // this might have to be a list of notes
    List<AccountNote> getNotesByTags(Long accountId, String tag);
    boolean updateNoteById(String noteId, String note); //note id will be the MongoDB object ID
    boolean addTagByNoteId(String tag, BsonObjectId noteId);
    List<String> getTagsByNoteId(String noteId);
}


