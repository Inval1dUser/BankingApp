package com.bankingapp.dao.AccountNote;

import com.bankingapp.model.AccountNote;
import org.bson.BsonDocument;
import org.bson.BsonObjectId;
import org.bson.conversions.Bson;

import java.util.ArrayList;

public interface AccountNotesDao {
    AccountNote create(AccountNote note); // creates / adds a new note
    BsonDocument getNotesByAccountID(Long accountId); // this might have to be a list of notes
    BsonDocument getNotesByTags(Long accountId, String tag);
    boolean updateNoteById(BsonObjectId noteId, String note); //note id will be the MongoDB object ID
    boolean addTagByNoteId(String tag, BsonObjectId noteId);
    ArrayList<String> getTagsByNoteId(BsonObjectId noteId);
}


