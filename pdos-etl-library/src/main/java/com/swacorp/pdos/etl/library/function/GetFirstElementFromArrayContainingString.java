package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;
import java.util.Map;

public class GetFirstElementFromArrayContainingString extends FunctionBase<String>{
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
        String elementToRetrieve = getParameterFieldsStringConvertible(parameters.get(1), input, functionLibrary);
        for(String field: array){
            if (field.contains(elementToRetrieve)){
                return field;
            }
        }
        return null;
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        List<String> array = getParameterMetaData(parameters.get(0), inputs, functionLibrary, List.class);
        if (array == null || array.isEmpty()) {
            return null;
        }
        String elementToRetrieve = getParameterMetaDataStringConvertible(parameters.get(1), inputs, functionLibrary);
        for(String field: array){
            if (field.contains(elementToRetrieve)){
                return field;
            }
        }
        return null;
    }
}
