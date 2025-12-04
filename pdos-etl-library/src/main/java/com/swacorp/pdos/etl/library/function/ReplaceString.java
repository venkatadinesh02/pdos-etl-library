package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class ReplaceString extends FunctionBase<Object> {
    @Override
    public Object transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String searchForString = getParameterFieldsStringConvertible(parameters.get(0), input, functionLibrary);
        String searchInString = getParameterFieldsStringConvertible(parameters.get(1), input, functionLibrary);
        String replaceString = getParameterFieldsStringConvertible(parameters.get(2), input, functionLibrary);

        return replaceString(searchInString, searchForString, replaceString);
    }

    @Override
    public Object transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        String searchForString = getParameterMetaDataStringConvertible(parameters.get(0), inputs, functionLibrary);
        String searchInString = getParameterMetaDataStringConvertible(parameters.get(1), inputs, functionLibrary);
        String replaceString = getParameterMetaDataStringConvertible(parameters.get(2), inputs, functionLibrary);

        return replaceString(searchInString, searchForString, replaceString);
    }

    private String replaceString(String searchInString, String searchForString, String replaceString) {
        if (StringUtils.isEmpty(searchInString) || replaceString == null) {
            return null;
        }

        if (StringUtils.isEmpty(searchForString)) {
            return searchInString;
        }

        return searchInString.replace(searchForString, replaceString);
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot replace a string inside of the provide string: %s";
    }
}
