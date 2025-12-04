package com.swacorp.pdos.etl.library.dsl;

class BooleanLiteral extends Literal<Boolean> {

    private static final int TYPE_KEY_ENDING_INDEX = 1;

    BooleanLiteral(String value) {
        super.value = Boolean.parseBoolean(value.substring(TYPE_KEY_ENDING_INDEX));
    }
}
