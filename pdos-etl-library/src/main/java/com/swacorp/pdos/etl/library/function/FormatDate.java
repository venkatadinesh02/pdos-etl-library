package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.swacorp.pdos.etl.library.dsl.DateVariable.getDateFromString;

class FormatDate extends FunctionBase<String> {

    private static final ZonedDateTime ZONED_DATE_TIME_NULL = ZonedDateTime.of(1111,1,1,1,1,1,1, ZoneId.of("UTC"));

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String format = getParameterField(parameters.get(0), input, functionLibrary, String.class);
        String timezone = getParameterField(parameters.get(1), input, functionLibrary, String.class);
        String nullReplacement = getParameterField(parameters.get(2), input, functionLibrary, String.class);
        ZonedDateTime date;
        try {
            date = getParameterField(parameters.get(3), input, functionLibrary, ZonedDateTime.class);
        } catch (DSLTransformException e) {
            String dateString = getParameterFieldsStringConvertible(parameters.get(3), input, functionLibrary);
            date = getDateFromString(dateString);
        }
        return formatDate(format, timezone, nullReplacement, date);
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        String format = getParameterMetaData(parameters.get(0), inputs, functionLibrary, String.class);
        String timezone = getParameterMetaData(parameters.get(1), inputs, functionLibrary, String.class);
        String nullReplacement = getParameterMetaData(parameters.get(2), inputs, functionLibrary, String.class);
        ZonedDateTime date;
        try {
            date = getParameterMetaData(parameters.get(3), inputs, functionLibrary, ZonedDateTime.class);
        } catch (DSLTransformException e) {
            String dateString = getParameterMetaDataStringConvertible(parameters.get(3), inputs, functionLibrary);
            date = getDateFromString(dateString);
        }
        return formatDate(format, timezone, nullReplacement, date);
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot format date due to error: %s";
    }

    private final String formatDate(String format, String timezone, String nullReplacement, ZonedDateTime date) throws DSLTransformException {
        if (date == null || ZONED_DATE_TIME_NULL.isEqual(date)) {
            return nullReplacement;
        } else {
            try {
                DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(format).withZone(ZoneId.of(timezone));
                return dateTimeFormatter.format(date);
            } catch (IllegalArgumentException e) {
                throw new DSLTransformException(String.format(getErrorMessage(), e.getMessage()));
            }
        }
    }
}
