package org.example.exceptions;

import java.io.Serial;

public final class ChooseException extends FilterException {
    @Serial
    public static final long serialVersionID = -34563413253223342L;
    public ChooseException(String message) {
        super(message, 0x785);
    }
}