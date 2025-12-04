package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;

import java.util.Collection;
import java.util.List;

class NumberVariable extends Variable<Number> {

    NumberVariable(String pathToValue) {
        super(pathToValue);
    }

    @Override
    public Number transformFields(Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        try {
            String value = getVariableString(input);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                try {
                    return Double.parseDouble(value);
                } catch (NumberFormatException ex) {
                    throw new DSLTransformException(String.join(" ",
                            "Document did not have number at",
                            pathToValue));
                }
            }
        } catch (DSLTransformException ex) {
            Object variableString = input.read(pathToValue);
            if (variableString instanceof Number) {
                return (Number) variableString;
            } else if (variableString instanceof Collection) {
                List<Object> results = (List<Object>) variableString;
                if (results.isEmpty()) {
                    return null;
                }
                else if (results.size() == 1) {
                    if (results.get(0) == null || results.get(0) instanceof Number) {
                        return (Number) results.get(0);
                    } else {
                        throw new DSLTransformException(String.format(
                                "Value returned from variable at %s was not null, a Boolean, or a Collection of booleans",
                                pathToValue));
                    }
                }
                else {
                    throw new DSLTransformException(String.format(
                            "Value returned from variable at %s was a collection of values not a value", pathToValue));
                }
            } else {
                throw ex;
            }
        }
    }
}
