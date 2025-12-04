package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.apache.commons.lang3.StringUtils;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

/*
This function is intended to throw an exception if an object is null, the null date, or an empty string. It can be used
in the future to clean up exception handling in es-mgmt.
 */
public class Required extends FunctionBase<Object> {
    private static final ZonedDateTime ZONED_DATE_TIME_NULL = ZonedDateTime.of(1111,1,1,1,1,1,1, ZoneId.of("UTC"));

    @Override
    public Object transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        Object potentialNullField = parameters.get(0).transformFields(input, functionLibrary);
        if (potentialNullField == null) {
            throw new DSLTransformException(String.format(getErrorMessage(), "Required field, ", input, ", not found"));
        }
        else if (potentialNullField.equals(ZONED_DATE_TIME_NULL)) {
            throw new DSLTransformException(String.format(getErrorMessage(), "Required field, ", input, ", not found"));
        }
        else if (StringUtils.isBlank(potentialNullField.toString())) {
            throw new DSLTransformException(String.format(getErrorMessage(), "Required field, ", input, ", not found"));
        }
        else {
            return potentialNullField;
        }
    }

    @Override
    public Object transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        Object potentialNullField = parameters.get(0).transformMetadata(inputs, functionLibrary);
        if (potentialNullField == null) {
            throw new DSLTransformException(String.format(getErrorMessage(), "Required field, ", inputs, ", not found"));
        }
        else if (potentialNullField.equals(ZONED_DATE_TIME_NULL)) {
            throw new DSLTransformException(String.format(getErrorMessage(), "Required field, ", inputs, ", not found"));
        }
        else if (StringUtils.isBlank(potentialNullField.toString())) {
            throw new DSLTransformException(String.format(getErrorMessage(), "Required field, ", inputs, ", not found"));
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
