package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;
import org.apache.commons.lang3.StringUtils;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateVariable extends Variable<ZonedDateTime> {

    private static final ZonedDateTime ZONED_DATE_TIME_NULL = ZonedDateTime.of(1111,1,1,1,1,1,1, ZoneId.of("UTC"));

    private static final String DATE_TIME_PATTERN_FORMAT = "yyyy-MM-dd'T'HH:mm:ssX";

    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN_FORMAT)
            .withZone(ZoneId.of("UTC"));

    private static final String DATE_TIME_ZONE_PATTERN_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX";

    private static final DateTimeFormatter dateTimeZoneFormatter = DateTimeFormatter.ofPattern(DATE_TIME_ZONE_PATTERN_FORMAT)
            .withZone(ZoneId.of("UTC"));

    private static final String DATE_TIME_SUFFIX = "T12:00:00Z";

    private static final int DATE_TIME_PREFIX_LENGTH = 10;

    private static final int DATE_ZONE_LENGTH = 16;

    DateVariable(String pathToValue) {
        super(pathToValue);
    }

    @Override
    public ZonedDateTime transformFields(Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String value = getVariableString(input);
        return getDateFromString(value);
    }

    public static final ZonedDateTime getDateFromString(String date) throws DSLTransformException {
        if (StringUtils.isBlank(date)) {
            return ZONED_DATE_TIME_NULL;
        } else if (date.length() > DATE_TIME_PATTERN_FORMAT.length()) {
            return ZonedDateTime.parse(date, dateTimeZoneFormatter);
        } else if (date.length() == DATE_ZONE_LENGTH) {
            date = date.substring(0, DATE_TIME_PREFIX_LENGTH) + DATE_TIME_SUFFIX;
        } else if (date.length() == DATE_TIME_PREFIX_LENGTH) {
            date += DATE_TIME_SUFFIX;
        }

        try {
            return ZonedDateTime.parse(date, dateTimeFormatter);
        } catch (DateTimeParseException ex) {
            throw new DSLTransformException("Issue encountered parsing date text");
        }
    }

}
