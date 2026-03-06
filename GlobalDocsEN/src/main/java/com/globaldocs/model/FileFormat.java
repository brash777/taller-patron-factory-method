package com.globaldocs.model;

public enum FileFormat {
    PDF(".pdf"),
    DOC(".doc"),
    DOCX(".docx"),
    MD(".md"),
    CSV(".csv"),
    TXT(".txt"),
    XLSX(".xlsx");

    private final String extension;

    FileFormat(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    public static FileFormat fromExtension(String ext) {
        for (FileFormat f : values()) {
            if (f.extension.equalsIgnoreCase(ext)) {
                return f;
            }
        }
        throw new IllegalArgumentException("Unsupported format: " + ext);
    }

    @Override
    public String toString() {
        return extension;
    }
}
