package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.exception.DSLParseException;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

class DateLiteral extends Literal<ZonedDateTime> {

    private static final int TYPE_KEY_ENDING_INDEX = 1;

    public static final String DATE_TIME_PATTERN_FORMAT = "yyyy-MM-dd'T'HH:mm:ssX";

    public static final String DATE_TIME_SUFFIX = "T12:00:00Z";

    private static final int DATE_TIME_PREFIX_LENGTH = 10;

    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN_FORMAT)
            .withZone(ZoneId.of("UTC"));

    DateLiteral(String value) throws DSLParseException {
        if (value.length() == DATE_TIME_PREFIX_LENGTH + TYPE_KEY_ENDING_INDEX) {
            value += DATE_TIME_SUFFIX;
        }
        try {
            super.value = ZonedDateTime.parse(value.substring(TYPE_KEY_ENDING_INDEX), DATE_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new DSLParseException("Issue encountered parsing date text");
        }
    }

}
