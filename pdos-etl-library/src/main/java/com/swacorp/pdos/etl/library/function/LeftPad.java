package com.swacorp.pdos.etl.library.function;

import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

public class LeftPad extends Pad{
    @Override
    protected String getErrorMessage() {
        return "Cannot add left pad characters due to error: %s";
    }

    @Override
    protected String pad(int padLength, String stringToPad, Optional<String> padChar) {
        if (StringUtils.isBlank(stringToPad) || padChar.isEmpty()){
            return null;
        } else{
            return StringUtils.leftPad(stringToPad, padLength, padChar.get());
        }
    }
}
