package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;

public class GetElementFromArray extends FunctionBase<String>{

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        List<String> array = getParameterField(parameters.get(0), input, functionLibrary, List.class);
        if (array == null || array.isEmpty()) {
            return null;
        }
        String elementToRetrieve = getParameterFieldsStringConvertible(parameters.get(1), input, functionLibrary);
        for(String field: array){
            if (field.equals(elementToRetrieve)){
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
            if (field.equals(elementToRetrieve)){
                return field;
            }
        }
        return null;
    }

    @Override
    protected String getErrorMessage() {
        return null;
    }
}
