package com.swacorp.pdos.etl.library.exception;

/**
 * DSLParseException is used when a transformation string cannot be parsed correctly into an Node.
 */
public class DSLParseException extends Exception {
    public DSLParseException(final String message) { super(message); }

    public DSLParseException(final String message, final Throwable throwable) { super(message, throwable); }
}
