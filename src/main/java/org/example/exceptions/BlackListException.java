package org.example.exceptions;

public final class BlackListException extends TerminalException {
    public BlackListException(String message) {
        super(message, 78);
    }
}