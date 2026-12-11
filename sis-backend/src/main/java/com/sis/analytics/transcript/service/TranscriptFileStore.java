package com.sis.analytics.transcript.service;

import com.sis.analytics.support.config.AnalyticsProperties;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Stores issued transcript PDFs under {@code ${app.storage.base-path}/transcripts}
 * (default {@code ./uploads/transcripts}, which the team keeps out of git).
 */
@Component
public class TranscriptFileStore {

    private static final String FOLDER = "transcripts";

    private final AnalyticsProperties properties;

    public TranscriptFileStore(AnalyticsProperties properties) {
        this.properties = properties;
    }

    /** Saves the PDF and returns its path relative to the storage base path. */
    public String save(String transcriptNo, byte[] pdf) throws IOException {
        String fileName = safeName(transcriptNo) + ".pdf";
        Path folder = basePath().resolve(FOLDER);
        Files.createDirectories(folder);
        Files.write(folder.resolve(fileName), pdf);
        return FOLDER + "/" + fileName;
    }

    /** Reads a stored PDF, or empty when the path is missing or the file is gone. */
    public Optional<byte[]> read(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return Optional.empty();
        }
        Path base = basePath();
        Path file = base.resolve(relativePath).normalize();
        if (!file.startsWith(base) || !Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Files.readAllBytes(file));
        } catch (IOException ex) {
            return Optional.empty();
        }
    }

    private Path basePath() {
        return Path.of(properties.getStorage().getBasePath()).toAbsolutePath().normalize();
    }

    private static String safeName(String value) {
        return value.replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
