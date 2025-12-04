package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;
import java.util.Optional;

abstract class Pad extends FunctionBase<String> {
    @Override
    protected abstract String getErrorMessage();

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        int padLength = getParameterField(parameters.get(0), input, functionLibrary, Integer.class);
        String stringToPad = getParameterFieldsStringConvertible(parameters.get(1), input, functionLibrary);
        Optional<String> padString = Optional.empty();
        if(parameters.size() == 3) {
            padString = Optional.ofNullable(getParameterFieldsStringConvertible(parameters.get(2), input, functionLibrary));
        }
        return pad(padLength, stringToPad, padString);
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        int padLength = getParameterMetaData(parameters.get(0), inputs, functionLibrary, Integer.class);
        String stringToPad = getParameterMetaDataStringConvertible(parameters.get(1), inputs, functionLibrary);
        Optional<String> padString = Optional.empty();
        if(parameters.size() == 3) {
            padString = Optional.ofNullable(getParameterMetaDataStringConvertible(parameters.get(2), inputs, functionLibrary));
        }
        return pad(padLength, stringToPad, padString);
    }

    protected abstract String pad(int padLength, String stringToPad, Optional<String> padString) throws DSLTransformException;

}
