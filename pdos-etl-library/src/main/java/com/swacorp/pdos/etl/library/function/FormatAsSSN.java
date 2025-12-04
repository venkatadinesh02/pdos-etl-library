package com.swacorp.pdos.etl.library.function;

class FormatAsSSN extends FormatStringAs{
    @Override
    protected String format(String input) {
        if(input.length() != 9){
            throw new IllegalArgumentException("Invalid SSN length");
        }
        return input.replaceFirst("(\\d{3})(\\d{2})(\\d+)", "$1-$2-$3");
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot format as SSN due to error:%s";
    }
}
