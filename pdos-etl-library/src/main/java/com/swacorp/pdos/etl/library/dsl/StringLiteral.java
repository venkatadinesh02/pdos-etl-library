package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.enumerable.TypeKey;

class StringLiteral extends Literal<String> {

    private static final int TYPE_KEY_ENDING_INDEX = 1;

    StringLiteral(String value) {
        if (!value.isEmpty() && TypeKey.findByKey(value.charAt(0)).equals(TypeKey.StringType)) {
            super.value = value.substring(TYPE_KEY_ENDING_INDEX);
        } else {
            super.value = value;
        }
    }
}
