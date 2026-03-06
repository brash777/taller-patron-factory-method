package com.globaldocs.exception;

public class ProcessingException extends RuntimeException {

    private final String documentId;

    public ProcessingException(String message, String documentId) {
        super(message);
        this.documentId = documentId;
    }

    public ProcessingException(String message, String documentId, Throwable cause) {
        super(message, cause);
        this.documentId = documentId;
    }

    public String getDocumentId() { return documentId; }
}
