package com.lifeos.service;

import com.lifeos.model.JournalEntry;
import com.lifeos.repository.JournalEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class JournalService {

    private final JournalEntryRepository repo;

    public JournalService(JournalEntryRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<JournalEntry> getAllEntries() {
        return repo.findAllByOrderByEntryDateDescCreatedAtDesc();
    }

    public JournalEntry createEntry(String title, String content, String mood, LocalDate entryDate) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Journal title must not be empty.");
        }
        JournalEntry e = new JournalEntry();
        e.setTitle(title.trim());
        e.setContent(content != null ? content.trim() : null);
        e.setMood(mood != null && !mood.trim().isEmpty() ? mood.trim() : null);
        e.setEntryDate(entryDate != null ? entryDate : LocalDate.now());
        return repo.save(e);
    }

    public boolean deleteEntry(Long id) {
        if (id == null || !repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }
}
