package com.globaldocs.exception;

public class InvalidDocumentException extends Exception {

    private final String errorCode;
    private final String country;

    public InvalidDocumentException(String message, String errorCode, String country) {
        super(message);
        this.errorCode = errorCode;
        this.country = country;
    }

    public String getErrorCode() { return errorCode; }
    public String getCountry() { return country; }

    @Override
    public String toString() {
        return String.format("[%s][%s] %s", country, errorCode, getMessage());
    }
}
