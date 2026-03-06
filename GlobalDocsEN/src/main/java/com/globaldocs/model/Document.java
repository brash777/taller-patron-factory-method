package com.globaldocs.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Document {

    private final String id;
    private final String name;
    private final DocumentType type;
    private final FileFormat format;
    private final Country country;
    private final long sizeBytes;
    private final LocalDateTime createdAt;
    private DocumentStatus status;
    private String validationCode;
    private String processingResult;

    public Document(String name, DocumentType type, FileFormat format, Country country, long sizeBytes) {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.name = name;
        this.type = type;
        this.format = format;
        this.country = country;
        this.sizeBytes = sizeBytes;
        this.createdAt = LocalDateTime.now();
        this.status = DocumentStatus.PENDING;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public DocumentType getType() { return type; }
    public FileFormat getFormat() { return format; }
    public Country getCountry() { return country; }
    public long getSizeBytes() { return sizeBytes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public DocumentStatus getStatus() { return status; }
    public String getValidationCode() { return validationCode; }
    public String getProcessingResult() { return processingResult; }

    public void setStatus(DocumentStatus status) { this.status = status; }
    public void setValidationCode(String code) { this.validationCode = code; }
    public void setProcessingResult(String result) { this.processingResult = result; }

    public String getFormattedSize() {
        if (sizeBytes >= 1_048_576) {
            return String.format("%.1f MB", sizeBytes / 1_048_576.0);
        } else if (sizeBytes >= 1024) {
            return String.format("%.1f KB", sizeBytes / 1024.0);
        }
        return sizeBytes + " B";
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s | %s | %s",
                id, name, type.getDisplayName(),
                format.getExtension(), country.getName(), status.getDisplayName());
    }
}
