package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;

public class ReplaceRegex extends FunctionBase<String>{
    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String stringMatch = getParameterFieldsStringConvertible(parameters.get(0), input, functionLibrary);
        String regexMatch = getParameterFieldsStringConvertible(parameters.get(1), input, functionLibrary);
        String replaceMatch = getParameterFieldsStringConvertible(parameters.get(2), input, functionLibrary);
        if (regexMatch.equals("")) { return ""; }
        return stringMatch.replaceAll(regexMatch, replaceMatch);
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        String stringMatch = getParameterMetaDataStringConvertible(parameters.get(0), inputs, functionLibrary);
        String regexMatch = getParameterMetaDataStringConvertible(parameters.get(1), inputs, functionLibrary);
        String replaceMatch = getParameterMetaDataStringConvertible(parameters.get(2), inputs, functionLibrary);
        if (regexMatch.equals("")) { return ""; }
        return stringMatch.replaceAll(regexMatch, replaceMatch);
    }

    @Override
    protected String getErrorMessage()  {
        return "Cannot replace regex due to error: %s";
    }
}
