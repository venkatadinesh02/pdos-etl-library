package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;

abstract class RemoveStringCharacters extends FunctionBase<String> {
    @Override
    protected abstract String getErrorMessage();

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String param1 = getParameterFieldsStringConvertible(parameters.get(0), input, functionLibrary);
        if (param1 == null) {
            return null;
        }
        else {
            return removeStringCharacters(param1);
        }
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        String param1 = getParameterMetaDataStringConvertible(parameters.get(0), inputs, functionLibrary);
        if (param1 == null) {
            return null;
        }
        else {
            return removeStringCharacters(param1);
        }
    }

    protected abstract String removeStringCharacters(String str);
}