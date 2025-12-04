package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.List;

class BooleanVariable extends Variable<Boolean> {

    BooleanVariable(String pathToValue) {
        super(pathToValue);
    }

    @Override
    public Boolean transformFields(Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        try {
            String value = getVariableString(input);
            if (StringUtils.isBlank(value)) {
                return null;
            } else {
                return Boolean.parseBoolean(value);
            }
        } catch (DSLTransformException ex) {
            Object variableString = input.read(pathToValue);
            if (variableString instanceof Boolean) {
                return (Boolean) variableString;
            } else if (variableString instanceof Collection) {
                List<Object> results = (List<Object>) variableString;
                if (results.isEmpty()) {
                    return null;
                }
                else if (results.size() == 1) {
                    if (results.get(0) == null || results.get(0) instanceof Boolean) {
                        return (Boolean) results.get(0);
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
