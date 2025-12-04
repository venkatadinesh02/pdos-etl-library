package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;
import java.util.Objects;

class ReplaceIfMatch extends FunctionBase<Object> {

    @Override
    public Object transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        Object potentialMatch = parameters.get(0).transformFields(input, functionLibrary);
        Object match = parameters.get(2).transformFields(input, functionLibrary);
        if (Objects.equals(match, potentialMatch)){
            return parameters.get(1).transformFields(input, functionLibrary);
        }
        else {
            return handleElseCondition(potentialMatch, parameters, input, functionLibrary);
        }
    }

    @Override
    public Object transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        Object potentialMatch = parameters.get(0).transformMetadata(inputs, functionLibrary);
        Object match = parameters.get(2).transformMetadata(inputs, functionLibrary);
        if (Objects.equals(match, potentialMatch)){
            return parameters.get(1).transformMetadata(inputs, functionLibrary);
        }
        else {
            return handleElseCondition(potentialMatch, parameters, inputs, functionLibrary);
        }
    }

    protected Object handleElseCondition(Object potentialMatch, List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        return potentialMatch;
    }

    protected Object handleElseCondition(Object potentialMatch, List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        return potentialMatch;
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot replace field due to error: %s";
    }
}
