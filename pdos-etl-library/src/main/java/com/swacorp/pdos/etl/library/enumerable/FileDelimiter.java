package com.swacorp.pdos.etl.library.enumerable;
import lombok.Getter;

@Getter
public enum FileDelimiter {
    COMMA(","),
    NONE(""),
    PIPE("|"),
    TAB("\t");

    private FileDelimiter(String delimiterType) {
        this.delimiterType = delimiterType;
    }

    private final String delimiterType;

}
