package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.Objects;

class GetFirstCharacters extends GetSubString {

    @Override
    protected String getSpecifiedSubString(int length, int end, String str) throws DSLTransformException {
        if(Objects.isNull(str)) {
            return null;
        } else if (length < 0) {
            throw new DSLTransformException("Negative numbers not allowed for getFirstCharacters");
        }
        else {
            return getFirstCharacters(length, str);
        }
    }

    protected static String getFirstCharacters(int length, String str) {
        if (str.length() < length) {
            return str;
        }
        else {
            return str.substring(0, length);
        }
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot get first characters due to error: %s";
    }
}
