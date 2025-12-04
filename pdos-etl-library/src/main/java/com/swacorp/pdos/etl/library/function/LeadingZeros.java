package com.swacorp.pdos.etl.library.function;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

class LeadingZeros extends Pad {

    @Override
    protected String pad(int padLength, String stringToPad, Optional<String> padChar) {
        if (StringUtils.isBlank(stringToPad)){
            return null;
        } else{
            return StringUtils.leftPad(stringToPad, padLength, "0");
        }
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot add leading zeros due to error: %s";
    }
}
