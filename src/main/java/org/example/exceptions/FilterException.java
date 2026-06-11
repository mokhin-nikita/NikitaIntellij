package org.example.exceptions;

public abstract class FilterException extends Exception {
    private final int code;
    public FilterException(String message, int code) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}