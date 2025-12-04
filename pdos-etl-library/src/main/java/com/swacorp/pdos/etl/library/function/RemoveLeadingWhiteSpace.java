package com.swacorp.pdos.etl.library.function;

public class RemoveLeadingWhiteSpace extends RemoveStringCharacters{
    @Override
    protected String getErrorMessage() {
        return "Cannot remove leading white space due to error: %s";
    }

    @Override
    protected String removeStringCharacters(String str) {
        return str.stripLeading();
    }
}
