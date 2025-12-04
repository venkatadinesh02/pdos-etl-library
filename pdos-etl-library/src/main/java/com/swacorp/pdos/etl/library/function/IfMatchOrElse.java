package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;

public class IfMatchOrElse extends ReplaceIfMatch {

    @Override
    protected Object handleElseCondition(Object potentialMatch, List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        return parameters.get(3).transformFields(input, functionLibrary);
    }

    @Override
    protected Object handleElseCondition(Object potentialMatch, List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        return parameters.get(3).transformMetadata(inputs, functionLibrary);
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot match field or respond with an else: %s";
    }
}
