package com.immersiveconvergence.core.manual.validate;

public final class ValidationIssue {

    public enum Severity { ERROR, WARNING }

    private final Severity severity;
    private final String entryId;
    private final String language;
    private final int blockIndex;
    private final int spanIndex;
    private final String message;

    public ValidationIssue(Severity severity, String entryId, String language, int blockIndex, int spanIndex, String message) {
        this.severity = severity;
        this.entryId = entryId;
        this.language = language;
        this.blockIndex = blockIndex;
        this.spanIndex = spanIndex;
        this.message = message;
    }

    public Severity severity() {
        return severity;
    }

    public String entryId() {
        return entryId;
    }

    public int blockIndex() {
        return blockIndex;
    }

    public int spanIndex() {
        return spanIndex;
    }

    public String message() {
        return message;
    }

    @Override public String toString() {
        return entryId + " [" + language + "] block " + blockIndex + ": " + message;
    }
}
