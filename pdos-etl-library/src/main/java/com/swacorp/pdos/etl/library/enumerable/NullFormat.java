package com.swacorp.pdos.etl.library.enumerable;

import lombok.Getter;

@Getter
public enum NullFormat {
    BLANK(""),
    NULL("NULL"),
    NA("NA"),
    NUMBER_SIGN_N_FORWARD_SLASH_A("#N/A");

    private NullFormat(String placeholder) {
        this.placeholder = placeholder;
    }

    private final String placeholder;
}
