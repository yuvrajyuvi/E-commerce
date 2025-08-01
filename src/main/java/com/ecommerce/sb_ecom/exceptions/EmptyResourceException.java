package com.ecommerce.sb_ecom.exceptions;

public class EmptyResourceException extends RuntimeException {
    private static final Long serialVersionUID=2L;

    public EmptyResourceException() {
    }

    public EmptyResourceException(String message) {
        super(message);
    }
}
