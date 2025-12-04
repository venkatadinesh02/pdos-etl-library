package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.exception.DSLParseException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig()
public class NumberLiteralTest {

    @Test
    public void givenInteger_whenNumberLiteralConstructed_thenNumberLiteralValueIsInteger() throws DSLParseException {
        String integerString = "#10";
        NumberLiteral numberLiteral = new NumberLiteral(integerString);
        Assertions.assertThat(numberLiteral.value).isInstanceOf(Integer.class);
        Assertions.assertThat(numberLiteral.value).isEqualTo(10);
    }

    @Test
    public void givenDouble_whenNumberLiteralConstructed_thenNumberLiteralValueIsIDouble() throws DSLParseException {
        String integerString = "#10.0";
        NumberLiteral numberLiteral = new NumberLiteral(integerString);
        Assertions.assertThat(numberLiteral.value).isInstanceOf(Double.class);
        Assertions.assertThat(numberLiteral.value).isEqualTo(10.0);
    }

    @Test
    public void givenInvalidNumber_whenNumberLiteralConstructed_thenDSLExceptionThrown() {
        String integerString = "#Apple";
        Assertions.assertThatThrownBy(() -> new NumberLiteral(integerString)).isInstanceOf(DSLParseException.class);
    }

    @Test
    public void givenEmpty_whenNumberLiteralConstructed_thenDSLExceptionThrown() {
        String integerString = "#";
        Assertions.assertThatThrownBy(() -> new NumberLiteral(integerString)).isInstanceOf(DSLParseException.class);
    }
}
