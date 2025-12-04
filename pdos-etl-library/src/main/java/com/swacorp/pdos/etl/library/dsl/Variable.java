package com.swacorp.pdos.etl.library.dsl;

import com.jayway.jsonpath.JsonPathException;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;

import java.util.Collection;
import java.util.List;

abstract class Variable<R> extends Node<R> {

    private static final int TYPE_KEY_ENDING_INDEX = 1;

    String pathToValue;

    Variable(String pathToValue) {
        this.pathToValue = "$." + pathToValue.stripLeading().stripTrailing().substring(TYPE_KEY_ENDING_INDEX);
    }

    protected String getVariableString(Document input) throws DSLTransformException {
        try {
            Object variableString = input.read(pathToValue);
            if (variableString == null || variableString instanceof String) {
                return (String) variableString;
            }
            else if (variableString instanceof Collection) {
                List<Object> results = (List<Object>) variableString;
                if (results.isEmpty()) {
                    return null;
                }
                else if (results.size() == 1) {
                    if (results.get(0) == null || results.get(0) instanceof String) {
                        return (String) results.get(0);
                    } else {
                        throw new DSLTransformException(String.format(
                                "Value returned from variable at %s was not null, a String, or a Collection of strings",
                                pathToValue));
                    }
                }
                else {
                    throw new DSLTransformException(String.format(
                            "Value returned from variable at %s was a collection of values not a value", pathToValue));
                }
            }
            else {
                throw new DSLTransformException(String.format(
                        "Value returned from variable at %s was not null, a String, or a Collection of strings",
                                pathToValue));
            }
        } catch (JsonPathException e) {
            return null;
        }
    }

    @Override
    public R transformMetadata(List<Document> inputs, FunctionLibrary functionLibrary) {
        // not supported currently
        return null;
    }

    public String getOriginalPathToValue() {
        // Remove "$." from pathToValue
        return this.pathToValue.substring(2);
    }
}
