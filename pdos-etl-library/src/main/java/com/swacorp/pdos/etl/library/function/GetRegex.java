package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;

abstract class GetRegex extends FunctionBase<String>{
    @Override
    protected abstract String getErrorMessage();

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String param1 = getParameterFieldsStringConvertible(parameters.get(0), input, functionLibrary);
        String param2 = getParameterFieldsStringConvertible(parameters.get(1), input, functionLibrary);
        return getRegexString(param1, param2);
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        String param1 = getParameterMetaDataStringConvertible(parameters.get(0), inputs, functionLibrary);
        String param2 = getParameterMetaDataStringConvertible(parameters.get(1), inputs, functionLibrary);
        return getRegexString(param1, param2);
    }

    protected abstract String getRegexString(String input, String regex) throws DSLTransformException;
}
