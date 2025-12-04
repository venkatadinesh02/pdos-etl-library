package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

class RegexString extends GetRegex {

    @Override
    protected String getRegexString(String regex, String input) throws DSLTransformException {
        if (StringUtils.isBlank(input)) {
            return null;
        }
        try {
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(input);
            matcher.find();
            return matcher.group();
        } catch (IllegalStateException e) {
            throw new DSLTransformException(String.format(getErrorMessage(), "No match found on input ", input, "for expression ", regex));
        }
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot get regex due to error: %s";
    }
}
