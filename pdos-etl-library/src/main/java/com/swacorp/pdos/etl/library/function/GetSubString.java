package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;
import java.util.Objects;

class GetSubString extends FunctionBase<String>{

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String param2 = getParameterFieldsStringConvertible(parameters.get(1), input, functionLibrary);
        int param1 = getParameterField(parameters.get(0), input, functionLibrary, Integer.class);
        if (parameters.size() == 3) {
            int param3 = getParameterField(parameters.get(2), input, functionLibrary, Integer.class);
            return getSpecifiedSubString(param1, param3, param2);
        } else {
            return getSpecifiedSubString(param1, 0, param2);
        }
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        String param2 = getParameterMetaDataStringConvertible(parameters.get(1), inputs, functionLibrary);
        int param1 = getParameterMetaData(parameters.get(0), inputs, functionLibrary, Integer.class);
        if (parameters.size() == 3){
            int param3 = getParameterMetaData(parameters.get(2), inputs, functionLibrary, Integer.class);
            return getSpecifiedSubString(param1, param3, param2);
        } else {
            return getSpecifiedSubString(param1, 0, param2);
        }
    }

    protected String getSpecifiedSubString(int start, int end, String str) throws  DSLTransformException {
        if(Objects.isNull(str)) {
            return null;
        }

        try {
            return str.substring(start, end);
        } catch (IndexOutOfBoundsException ex) {
            throw new DSLTransformException("Index issues with fetching substring: " + ex.getMessage(), ex);
        }
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot get first characters due to error: %s";
    }
}
