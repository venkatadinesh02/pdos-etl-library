package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.Objects;

class GetLastCharacters extends GetSubString{

    @Override
    protected String getSpecifiedSubString(int length, int end, String str) throws DSLTransformException {
        if(Objects.isNull(str)) {
            return null;
        } else if (length < 0) {
            throw new DSLTransformException("Negative numbers not allowed for getLastCharacters");
        }
        else {
            return str.substring(str.length() - length);
        }
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot get last characters due to error: %s";
    }
}
