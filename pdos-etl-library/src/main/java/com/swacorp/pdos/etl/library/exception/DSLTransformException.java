package com.swacorp.pdos.etl.library.exception;

/**
 * DSLTransformException is used when a transformation fails due to errors such as a type cast error, date time parse exception, or json path exception.
 */
public class DSLTransformException extends Exception {
    public DSLTransformException(final String message) { super(message); }

    public DSLTransformException(final String message, final Throwable throwable) { super(message, throwable); }
}
