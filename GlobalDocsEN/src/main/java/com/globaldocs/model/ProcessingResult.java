package com.globaldocs.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProcessingResult {

    private final Document document;
    private final boolean successful;
    private final List<String> logs;
    private final List<String> errors;
    private final LocalDateTime processedAt;
    private final long processingTimeMs;

    public ProcessingResult(Document document, boolean successful,
                            List<String> logs, List<String> errors,
                            long processingTimeMs) {
        this.document = document;
        this.successful = successful;
        this.logs = new ArrayList<>(logs);
        this.errors = new ArrayList<>(errors);
        this.processedAt = LocalDateTime.now();
        this.processingTimeMs = processingTimeMs;
    }

    public Document getDocument() { return document; }
    public boolean isSuccessful() { return successful; }
    public List<String> getLogs() { return Collections.unmodifiableList(logs); }
    public List<String> getErrors() { return Collections.unmodifiableList(errors); }
    public LocalDateTime getProcessedAt() { return processedAt; }
    public long getProcessingTimeMs() { return processingTimeMs; }
}
