package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

class IfNotRegexStringReturnEmptyString extends GetRegex {

    @Override
    protected String getRegexString(String regex, String input) throws DSLTransformException {
        if (StringUtils.isBlank(input)) {
            return null;
        }
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
                return matcher.group();
        }
        return "";
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot get regex due to error: %s";
    }
}
