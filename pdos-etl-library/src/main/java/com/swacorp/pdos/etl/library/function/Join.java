package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class Join extends JoinWithDelimiter {
    @Override
    protected String joinStrings(List<String> stringsToJoin) {
        return String.join("", stringsToJoin);
    }

    @Override
    protected void parseFirstParameter(String firstParameter, List<String> parameterList) throws DSLTransformException {
        if (StringUtils.isNotBlank(firstParameter)) {
            parameterList.add(firstParameter);
        }
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot join provided strings with an null string delimiter due to error: %s";
    }
}
