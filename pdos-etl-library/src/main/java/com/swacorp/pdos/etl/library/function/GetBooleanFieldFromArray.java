package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;
import java.util.Map;

public class GetBooleanFieldFromArray extends FunctionBase<Boolean> {

    @Override
    protected String getErrorMessage() {
        return "Cannot get first boolean field from array due to error: %s";
    }


    @Override
    public Boolean transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        List<Map<String, Boolean>> array = getParameterField(parameters.get(0), input, functionLibrary, List.class);
        if (array == null) {
            return null;
        }
        String fieldToRetrieve = getParameterFieldsStringConvertible(parameters.get(1), input, functionLibrary);
        return getFieldFromArray(array, fieldToRetrieve);
    }

    @Override
    public Boolean transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        List<Map<String, Boolean>> array = getParameterMetaData(parameters.get(0), inputs, functionLibrary, List.class);
        if (array == null) {
            return null;
        }
        String fieldToRetrieve = getParameterMetaDataStringConvertible(parameters.get(1), inputs, functionLibrary);
        return getFieldFromArray(array, fieldToRetrieve);
    }


    protected Boolean getFieldFromArray(List<Map<String, Boolean>> array, String fieldToRetrieve) {
        for (Map<String, Boolean> map : array) {
            if (map.containsKey(fieldToRetrieve)){
                return map.get(fieldToRetrieve);
            }
        }
        return null;
    }
}

