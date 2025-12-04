package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.document.JSONDocument;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.ZoneId;
import java.time.ZonedDateTime;

@SpringJUnitConfig()
public class  DateLiteralTest {

    private final Document exampleDocument = new JSONDocument("{\"test\":\"test\"}");

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    @Test
    public void givenValidDate_whenDateLiteralConstructed_thenDateLiteralReturned() throws DSLParseException {
        String dateString = "^2020-10-29T12:00:00Z";
        DateLiteral dateLiteral = new DateLiteral(dateString);
        ZonedDateTime date = ZonedDateTime.of(2020, 10, 29, 12, 0, 0, 0, ZoneId.of("UTC"));
        Assertions.assertThat(dateLiteral.transformFields(exampleDocument, functionLibrary)).isEqualTo(date);
    }

    @Test
    public void givenInValidDate_whenDateLiteralConstructed_thenDSLExceptionThrown() {
        String dateString = "^2020-10-29T1";
        Assertions.assertThatThrownBy(() -> new DateLiteral(dateString)).isInstanceOf(DSLParseException.class);
    }

    @Test
    public void givenValidDateWithNoTime_whenDateLiteralConstructed_thenDateLiteralReturned() throws DSLParseException {
        String dateString = "^2020-10-29";
        DateLiteral dateLiteral = new DateLiteral(dateString);
        ZonedDateTime date = ZonedDateTime.of(2020, 10, 29, 12, 0, 0, 0, ZoneId.of("UTC"));
        Assertions.assertThat(dateLiteral.transformFields(exampleDocument, functionLibrary)).isEqualTo(date);
    }
}
