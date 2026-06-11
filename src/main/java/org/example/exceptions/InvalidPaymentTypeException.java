package org.example.exceptions;

public final class InvalidPaymentTypeException extends FilterException {
    public InvalidPaymentTypeException(String message) {
        super(message, 89);
    }
}