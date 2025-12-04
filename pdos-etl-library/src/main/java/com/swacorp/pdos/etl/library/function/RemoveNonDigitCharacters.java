package com.swacorp.pdos.etl.library.function;

public class RemoveNonDigitCharacters extends RemoveStringCharacters {

    @Override
    protected String getErrorMessage() {
        return "Cannot remove non-digit characters to due to error:%s";
    }

    @Override
    protected String removeStringCharacters(String str) {
        return str.replaceAll("[^\\d]", "");
    }
}
