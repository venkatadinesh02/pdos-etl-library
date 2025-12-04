package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.exception.DSLParseException;

class NumberLiteral extends Literal<Number> {

    private static final int TYPE_KEY_ENDING_INDEX = 1;

    NumberLiteral(String value) throws DSLParseException {
        try {
            super.value = Integer.parseInt(value.substring(TYPE_KEY_ENDING_INDEX));
        } catch(NumberFormatException e) {
            try {
                super.value = Double.parseDouble(value.substring(TYPE_KEY_ENDING_INDEX));
            } catch (NumberFormatException ex) {
                throw new DSLParseException("Issue encountered parsing number text");
            }
        }
    }
}
