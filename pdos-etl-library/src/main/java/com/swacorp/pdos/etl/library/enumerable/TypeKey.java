package com.swacorp.pdos.etl.library.enumerable;

import java.util.Arrays;

public enum TypeKey {
    StringType('$'),
    NumberType('#'),
    BooleanType('%'),
    DateType('^'),
    CollectionType('|'),
    Literal('`'),
    Function(' ');

    private Character key = ' ';

    TypeKey(Character key) {
        this.key = key;
    }

    Character getKey() {
        return key;
    }

    public static TypeKey findByKey(char key) {
        return Arrays.stream(TypeKey.values()).filter(v ->
                v.getKey().equals(key)).findFirst().orElse(Function);

    }
}
