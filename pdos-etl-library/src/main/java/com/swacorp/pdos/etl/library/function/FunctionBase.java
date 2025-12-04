package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;

abstract class FunctionBase<R> implements Function<R> {

    protected <T> T getParameterField(Node<?> parameter, Document input, FunctionLibrary functionLibrary, Class<T> type) throws DSLTransformException {
        try{
            Object transformedField = parameter.transformFields(input, functionLibrary);
            return type.cast(transformedField);
        } catch(ClassCastException e){
            throw new DSLTransformException(String.format(getErrorMessage(), e));
        }
    }

    protected <T> T getParameterMetaData(Node<?> parameter, List<Document> inputs, FunctionLibrary functionLibrary, Class<T> type) throws DSLTransformException {
        try{
            Object transformedField = parameter.transformMetadata(inputs, functionLibrary);
            return type.cast(transformedField);
        } catch(ClassCastException e){
            throw new DSLTransformException(String.format(getErrorMessage(), e));
        }
    }

    protected final String getParameterFieldsStringConvertible (Node<?> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        Object transformedField = parameters.transformFields(input, functionLibrary);
        return getStringConvertible(transformedField);
    }

    protected final String getParameterMetaDataStringConvertible (Node<?> parameters, List<Document> input, FunctionLibrary functionLibrary) throws DSLTransformException {
        Object transformedField = parameters.transformMetadata(input, functionLibrary);
        return getStringConvertible(transformedField);
    }

    private String getStringConvertible(Object transformedField) throws DSLTransformException {
        if (transformedField == null) {
            return null;
        }
        if(transformedField instanceof Boolean || transformedField instanceof Character || transformedField instanceof String){
            return transformedField.toString();
        }
        if(transformedField instanceof Number){
            Number num = (Number)transformedField;
            return String.format("%.0f", num.doubleValue());
        }
        throw new DSLTransformException("Type not convertible to String");
    }


    protected abstract String getErrorMessage();
}
