package com.swacorp.pdos.etl.library.function;

import org.apache.commons.lang3.StringUtils;

class FormatAsDashPhoneNumber extends FormatStringAs{
    @Override
    protected String getErrorMessage() {
        return "Cannot format as dashed phone number xxx-xxx-xxxx due to error: %s";
    }

    @Override
    protected String format(String input){
        if (StringUtils.isBlank(input)) {
            return null;
        }
        if (StringUtils.isNumeric(input)) {
            if (input.length() == 7) {
                //missing area code
                return input.replaceFirst("(\\d{3})(\\d+)", "$1-$2");
            }
            else if (input.length() >= 10) {
                return input.replaceFirst("(\\d{3})(\\d{3})(\\d+)", "$1-$2-$3");
            }
            else {
                // malformed input, cannot format as dash phone number
                return input;
            }
        }
        else {
            // malformed input, cannot format as dash phone number
            return input;
        }
    }
}
