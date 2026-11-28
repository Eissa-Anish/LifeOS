package com.lifeos.config;

import com.lifeos.model.SystemNote;
import com.lifeos.repository.SystemNoteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Startup verification runner for Stage 2 MySQL read/write persistence.
 */
@Component
public class DatabaseVerificationRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseVerificationRunner.class);

    private final SystemNoteRepository systemNoteRepository;

    public DatabaseVerificationRunner(SystemNoteRepository systemNoteRepository) {
        this.systemNoteRepository = systemNoteRepository;
    }

    @Override
    public void run(String... args) {
        if (systemNoteRepository.count() == 0) {
            SystemNote initialNote = new SystemNote("Stage 2 MySQL persistence check", LocalDateTime.now());
            systemNoteRepository.save(initialNote);
            log.info("Inserted initial SystemNote: {}", initialNote);
        }

        List<SystemNote> notes = systemNoteRepository.findAll();
        log.info("Retrieved {} SystemNote record(s) from MySQL:", notes.size());
        notes.forEach(note -> log.info(" -> {}", note));
    }
}
