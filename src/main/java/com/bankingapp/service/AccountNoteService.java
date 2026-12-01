package com.bankingapp.service;

import com.bankingapp.dao.AccountNote.AccountNotesDao;
import com.bankingapp.model.AccountNote;
import org.bson.Document;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AccountNoteService {
    private final AccountNotesDao noteDao;

    // starter tags to suggest to employees (US-35), they can still type their own
    public static final List<String> SUGGESTED_TAGS = List.of(
        "general", "suspicious-activity", "customer-request", "wire-transfer",
        "identity-verified", "fraud-review", "account-frozen", "account-unfrozen",
        "customer-contact", "follow-up-required", "resolved"
    );

    public AccountNoteService(AccountNotesDao noteDao) {
        this.noteDao = noteDao;
    }

    // US-36 - one format for every tag: "Suspicious  Activity " -> "suspicious-activity"
    protected static List<String> normalizeTags(List<String> tags) {
        Set<String> clean = new LinkedHashSet<>();
        if (tags != null) {
            for (String tag : tags) {
                String normalized = normalizeTag(tag);
                if (normalized != null) {
                    clean.add(normalized);
                }
            }
        }
        return new ArrayList<>(clean);
    }

    // returns null for a blank tag
    protected static String normalizeTag(String tag) {
        if (tag == null) {
            return null;
        }
        String normalized = tag.trim().toLowerCase().replaceAll("[\\s_-]+", "-").replaceAll("^-|-$", "");
        return normalized.isEmpty() ? null : normalized;
    }

    // US-27, US-28, US-32 - add a note with one or more tags
    // a note with no usable tags is saved as "general"
    public Document addNote(Long accountId, Long employeeId, String note, List<String> tags) {
        if (accountId == null) {
            throw new IllegalArgumentException("Account is required.");
        }
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee is required.");
        }
        if (note == null || note.trim().isEmpty()) {
            throw new IllegalArgumentException("Note text is required.");
        }

        List<String> clean = normalizeTags(tags);
        if (clean.isEmpty()) {
            clean.add("general");
        }

        try {
            // the timestamp is left null so the dao stamps the time it was saved
            return noteDao.create(new AccountNote(accountId, employeeId, note.trim(), clean, null));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // US-30 - all notes on an account, newest first
    public List<AccountNote> getNotes(Long accountId) {
        if (accountId == null) {
            return List.of();
        }
        List<AccountNote> notes = new ArrayList<>(noteDao.getNotesByAccountID(accountId));
        notes.sort(Comparator.comparing(AccountNote::getTimestamp,
                Comparator.nullsLast(Comparator.<LocalDateTime>reverseOrder())));
        return notes;
    }

    // US-34 - notes on one account that have a tag
    public List<AccountNote> getNotesByTag(Long accountId, String tag) {
        String clean = normalizeTag(tag);
        if (accountId == null || clean == null) {
            return List.of();
        }
        // checked here as well, the dao query only looks at the tag
        return getNotes(accountId).stream()
                .filter(n -> n.getTags() != null && n.getTags().contains(clean))
                .toList();
    }

    // US-38 - notes are never overwritten, so this only adds a tag to an existing note
    public boolean addTag(String noteId, String tag) {
        String clean = normalizeTag(tag);
        if (noteId == null || clean == null) {
            return false;
        }
        return noteDao.addTagByNoteId(clean, noteId);
    }

    // US-33 - the tags on one note
    public List<String> getTags(String noteId) {
        if (noteId == null) {
            return List.of();
        }
        return noteDao.getTagsByNoteId(noteId);
    }
}
