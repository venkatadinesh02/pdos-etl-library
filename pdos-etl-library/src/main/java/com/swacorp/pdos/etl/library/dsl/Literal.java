package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.enumerable.TypeKey;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;

import java.util.List;

abstract class Literal<R> extends Node<R> {

    R value;

    @Override
    public R transformFields(Document input, FunctionLibrary functionLibrary) {
        return value;
    }

    @Override
    public R transformMetadata(List<Document> inputs, FunctionLibrary functionLibrary) {
        return value;
    }

    static Literal<?> create(String description) throws DSLParseException {
        if (description.charAt(description.length()-1) != '`') {
            throw new DSLParseException(String.join(" ", "Literal does not end with `:", description));
        }
        String strippedExpression = description.substring(1, description.length() - 1);
        if (strippedExpression.isEmpty()) {
            return new StringLiteral("");
        }
        TypeKey typeKey = TypeKey.findByKey(strippedExpression.charAt(0));
        switch(typeKey) {
            case BooleanType:
                return new BooleanLiteral(strippedExpression);
            case NumberType:
                return new NumberLiteral(strippedExpression);
            case DateType:
                return new DateLiteral(strippedExpression);
            default:
                return new StringLiteral(strippedExpression);
        }
    }
}
