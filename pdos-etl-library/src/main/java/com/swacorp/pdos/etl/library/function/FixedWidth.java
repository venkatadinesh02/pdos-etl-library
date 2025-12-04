package com.swacorp.pdos.etl.library.function;

import java.util.Objects;

class FixedWidth extends GetSubString{

    private static final String SPACE = " ";

    @Override
    protected String getErrorMessage() {
        return "Cannot form fixed with string due to error: %s";
    }

    @Override
    protected String getSpecifiedSubString(int width, int end, String str){
        if(Objects.isNull(str)) {
            return SPACE.repeat(width);
        } else if(width > str.length()){
            return String.format("%-" + (width) + "s", str);
        }
        return str.substring(0, width);
    }

}
