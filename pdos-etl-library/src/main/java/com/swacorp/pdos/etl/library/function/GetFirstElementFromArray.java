package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;

public class GetFirstElementFromArray extends FunctionBase<String>{
    @Override
    protected String getErrorMessage() {
        return "Cannot get first field from array matching regex due to error: %s";
    }

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        List<String> array = getParameterField(parameters.get(0), input, functionLibrary, List.class);
        if (array == null || array.isEmpty()) {
            return null;
        }
        return array.get(0);
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        List<String> array = getParameterMetaData(parameters.get(0), inputs, functionLibrary, List.class);
        if (array == null || array.isEmpty()) {
            return null;
        }
        return array.get(0);
    }
}
