package org.example.exceptions;

public abstract class TerminalException extends Exception {
    private final int code;
    public TerminalException(String message, int code) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}