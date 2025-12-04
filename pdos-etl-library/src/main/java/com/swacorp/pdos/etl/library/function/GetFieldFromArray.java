package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;
import java.util.Map;

public abstract class GetFieldFromArray extends FunctionBase<String> {
    @Override
    protected abstract String getErrorMessage();

    private static final int NUMBER_OF_FIELDS_IN_NON_SORTING_FUNCTIONS = 2;

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        List<Map<String, String>> array = getParameterField(parameters.get(0), input, functionLibrary, List.class);
        if (array == null) {
            return null;
        }
        String fieldToRetrieve = getParameterFieldsStringConvertible(parameters.get(1), input, functionLibrary);
        String fieldToSortOn = null;
        String directionToSort = null;
        if (parameters.size() > NUMBER_OF_FIELDS_IN_NON_SORTING_FUNCTIONS) {
            fieldToSortOn = getParameterFieldsStringConvertible(parameters.get(2), input, functionLibrary);
            directionToSort = getParameterFieldsStringConvertible(parameters.get(3), input, functionLibrary);
        }
        return getFieldFromArray(array, fieldToSortOn, directionToSort, fieldToRetrieve);
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        List<Map<String, String>> array = getParameterMetaData(parameters.get(0), inputs, functionLibrary, List.class);
        if (array == null) {
            return null;
        }
        String fieldToRetrieve = getParameterMetaDataStringConvertible(parameters.get(1), inputs, functionLibrary);
        String fieldToSortOn = null;
        String directionToSort = null;
        if (parameters.size() > NUMBER_OF_FIELDS_IN_NON_SORTING_FUNCTIONS) {
            fieldToSortOn = getParameterMetaDataStringConvertible(parameters.get(2), inputs, functionLibrary);
            directionToSort = getParameterMetaDataStringConvertible(parameters.get(3), inputs, functionLibrary);
        }
        return getFieldFromArray(array, fieldToSortOn, directionToSort, fieldToRetrieve);
    }

    protected abstract String getFieldFromArray(List<Map<String, String>> array, String fieldToSortOn, String directionToSort, String fieldToRetrieve);

}
