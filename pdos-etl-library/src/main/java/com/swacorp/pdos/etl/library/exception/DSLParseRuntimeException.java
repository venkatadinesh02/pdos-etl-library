package com.swacorp.pdos.etl.library.exception;

public class DSLParseRuntimeException extends RuntimeException {
    public DSLParseRuntimeException(final String message) { super(message); }

    public DSLParseRuntimeException(final String message, final Throwable throwable) { super(message, throwable); }
}
