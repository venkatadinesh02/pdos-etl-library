package com.swacorp.pdos.etl.library.function;

import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

public class RightPad extends Pad {

    @Override
    protected String getErrorMessage() {
        return "Cannot add right pad characters due to error: %s";
    }

    @Override
    protected String pad(int padLength, String stringToPad, Optional<String> padChar) {
        if (StringUtils.isBlank(stringToPad) || padChar.isEmpty()){
            return null;
        } else{
            return StringUtils.rightPad(stringToPad, padLength, padChar.get());
        }
    }

}
