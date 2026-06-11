package org.example.exceptions;

public final class ProductNotFoundException extends FilterException {
    public ProductNotFoundException(String message) {
        super(message, 0x6745);
    }
}