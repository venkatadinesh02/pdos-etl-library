package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.exception.DSLParseException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.ZoneId;
import java.time.ZonedDateTime;

@SpringJUnitConfig()
public class LiteralTest {

    @Test
    public void givenABooleanLiteral_whenCreateCalled_thenABooleanLiteralIsReturned() throws DSLParseException {
        String booleanLiteralString = "`%true`";
        Literal<?> literal = Literal.create(booleanLiteralString);
        Assertions.assertThat(literal).isInstanceOf(BooleanLiteral.class);
        Assertions.assertThat(literal.value).isEqualTo(true);
    }

    @Test
    public void givenANumberLiteral_whenCreateCalled_thenANumberLiteralIsReturned() throws DSLParseException {
        String numberLiteralString = "`#10`";
        Literal<?> literal = Literal.create(numberLiteralString);
        Assertions.assertThat(literal).isInstanceOf(NumberLiteral.class);
        Assertions.assertThat(literal.value).isEqualTo(10);
    }

    @Test
    public void givenADateLiteral_whenCreateCalled_thenADateLiteralIsReturned() throws DSLParseException {
        String dateLiteralString = "`^2020-10-29T12:00:00Z`";
        Literal<?> literal = Literal.create(dateLiteralString);
        Assertions.assertThat(literal).isInstanceOf(DateLiteral.class);
        ZonedDateTime date = ZonedDateTime.of(2020, 10, 29, 12, 0, 0, 0, ZoneId.of("UTC"));
        Assertions.assertThat(literal.value).isEqualTo(date);
    }

    @Test
    public void givenAStringLiteral_whenCreateCalled_thenAStringLiteralIsReturned() throws DSLParseException {
        String literalString = "`Apple`";
        Literal<?> literal = Literal.create(literalString);
        Assertions.assertThat(literal).isInstanceOf(StringLiteral.class);
        Assertions.assertThat(literal.value).isEqualTo("Apple");
    }

    @Test
    public void givenAStringLiteralWithTypeKey_whenCreateCalled_thenAStringLiteralIsReturnedWithoutTypeKey() throws DSLParseException {
        String literalString = "`$Apple`";
        Literal<?> literal = Literal.create(literalString);
        Assertions.assertThat(literal).isInstanceOf(StringLiteral.class);
        Assertions.assertThat(literal.value).isEqualTo("Apple");
    }

    @Test
    public void givenAMissingEndingBackTick_whenCreateCalled_thenDSLParseExceptionThrown() {
        String literalString = "`Apple";
        Assertions.assertThatThrownBy(() -> Literal.create(literalString)).isInstanceOf(DSLParseException.class);

    }
}
