package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.apache.commons.lang3.StringUtils;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

class IfMissingThenReplace extends FunctionBase<Object> {

    private static final ZonedDateTime ZONED_DATE_TIME_NULL = ZonedDateTime.of(1111,1,1,1,1,1,1, ZoneId.of("UTC"));

    @Override
    public Object transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        Object potentialNullField = parameters.get(0).transformFields(input, functionLibrary);
        if (potentialNullField == null) {
            return parameters.get(1).transformFields(input, functionLibrary);
        }
        else if (potentialNullField.equals(ZONED_DATE_TIME_NULL)) {
            return parameters.get(1).transformFields(input, functionLibrary);
        }
        else if (StringUtils.isBlank(potentialNullField.toString())) {
            return parameters.get(1).transformFields(input, functionLibrary);
        }
        else {
            return potentialNullField;
        }
    }

    @Override
    public Object transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        Object potentialNullField = parameters.get(0).transformMetadata(inputs, functionLibrary);
        if (potentialNullField == null) {
            return parameters.get(1).transformMetadata(inputs, functionLibrary);
        }
        else if (potentialNullField.equals(ZONED_DATE_TIME_NULL)) {
            return parameters.get(1).transformMetadata(inputs, functionLibrary);
        }
        else if (StringUtils.isBlank(potentialNullField.toString())) {
            return parameters.get(1).transformMetadata(inputs, functionLibrary);
        }
        else {
            return potentialNullField;
        }
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot check for missing field due to error: %s";
    }

}
