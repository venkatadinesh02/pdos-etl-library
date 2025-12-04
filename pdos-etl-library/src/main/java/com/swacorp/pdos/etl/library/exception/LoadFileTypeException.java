package com.swacorp.pdos.etl.library.exception;

/**
 * LoadFileTypeException is used if an unrecognized file type outside of the FileType enum is used for loading transformed documents
 */
public class LoadFileTypeException extends Exception {
    public LoadFileTypeException(final String message) { super(message); }

    public LoadFileTypeException(final String message, final Throwable throwable) { super(message, throwable); }
}
