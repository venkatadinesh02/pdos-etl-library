package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.enumerable.TimeType;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.swacorp.pdos.etl.library.dsl.DateVariable.getDateFromString;

public class TimeSince extends FunctionBase<String> {

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        ZonedDateTime date;
        try {
            date = getParameterField(parameters.get(0), input, functionLibrary, ZonedDateTime.class);
        } catch (DSLTransformException e) {
            String dateString = getParameterFieldsStringConvertible(parameters.get(0), input, functionLibrary);
            date = getDateFromString(dateString);
        }
        String timeType = getParameterField(parameters.get(1), input, functionLibrary, String.class);

        return calculateTimeSince(date, TimeType.valueOf(timeType));
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        ZonedDateTime date;
        try {
            date = getParameterMetaData(parameters.get(0), inputs, functionLibrary, ZonedDateTime.class);
        } catch (DSLTransformException e) {
            String dateString = getParameterMetaDataStringConvertible(parameters.get(0), inputs, functionLibrary);
            date = getDateFromString(dateString);
        }
        String timeType = getParameterMetaData(parameters.get(1), inputs, functionLibrary, String.class);

        return calculateTimeSince(date, TimeType.valueOf(timeType));
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot calculate the time since the provided date";
    }

    private String calculateTimeSince(ZonedDateTime date, TimeType timeType) throws DSLTransformException {
        ZonedDateTime now = ZonedDateTime.now();

        long valueBetween;

        switch (timeType) {
            case DAYS:
                valueBetween = ChronoUnit.DAYS.between(date, now);
                break;
            case MONTHS:
                valueBetween = ChronoUnit.MONTHS.between(date, now);
                break;
            case YEARS:
                valueBetween = ChronoUnit.YEARS.between(date, now);
                break;
            default:
                throw new DSLTransformException("Time type for time since function is not valid");
        }

        return Long.toString(valueBetween);
    }
}
