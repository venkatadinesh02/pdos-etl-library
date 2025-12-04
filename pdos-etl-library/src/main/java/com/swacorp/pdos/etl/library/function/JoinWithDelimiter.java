package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

class JoinWithDelimiter extends FunctionBase<String> {

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        List<String> transformedParameters = new ArrayList<>();
        for (Node<?> parameter: parameters) {
            String transformedParameter = getParameterFieldsStringConvertible(parameter, input, functionLibrary);
            if (transformedParameters.isEmpty()) {
                parseFirstParameter(transformedParameter, transformedParameters);
            } else {
                if (StringUtils.isNotBlank(transformedParameter)) {
                    transformedParameters.add(transformedParameter);
                }
            }
        }

        return joinStrings(transformedParameters);
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        List<String> transformedParameters = new ArrayList<>();
        for (Node<?> parameter: parameters) {
            String transformedParameter = getParameterMetaDataStringConvertible(parameter, inputs, functionLibrary);
            if (transformedParameters.isEmpty()) {
                parseFirstParameter(transformedParameter, transformedParameters);
            } else {
                if (StringUtils.isNotBlank(transformedParameter)) {
                    transformedParameters.add(transformedParameter);
                }
            }
        }

        return joinStrings(transformedParameters);
    }

    protected void parseFirstParameter(String firstParameter, List<String> parameterList) throws DSLTransformException {
        if (StringUtils.isNotEmpty(firstParameter)) {
            parameterList.add(firstParameter);
        } else {
            throw new DSLTransformException("Joining with an empty delimiter, use the Join command instead");
        }
    }

    protected String joinStrings(List<String> stringsToJoin) {
        String delimiter = stringsToJoin.remove(0);
        return String.join(delimiter, stringsToJoin);
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot join provided strings with a delimiter due to error: %s";
    }
}
