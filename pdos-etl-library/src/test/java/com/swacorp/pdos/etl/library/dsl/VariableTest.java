package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.document.JSONDocument;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

public class VariableTest {

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    @Test
    public void givenAStringVariableInsideArray_whenTransformCalled_thenStringReturned() throws DSLTransformException {
        String json = makeJSON("\"Apple\"", "\"Test\"");
        StringVariable variable = new StringVariable("$fields[?(@.first)].first");
        String value = variable.transformFields(new JSONDocument(json), functionLibrary);
        Assertions.assertThat(value).isInstanceOf(String.class);
        Assertions.assertThat(value).isEqualTo("Apple");
    }

    @Test
    public void givenABooleanVariableInsideArray_whenTransformCalled_thenBooleanReturned() throws DSLTransformException {
        String json = makeJSON(true, "\"Test\"");
        BooleanVariable variable = new BooleanVariable("$fields[?(@.first)].first");
        Boolean value = variable.transformFields(new JSONDocument(json), functionLibrary);
        Assertions.assertThat(value).isInstanceOf(Boolean.class);
        Assertions.assertThat(value).isEqualTo(true);
    }

    @Test
    public void givenANumberVariableInsideArray_whenTransformCalled_thenNumberReturned() throws DSLTransformException {
        String json = makeJSON(5, "\"Test\"");
        NumberVariable variable = new NumberVariable("$fields[?(@.first)].first");
        Number value = variable.transformFields(new JSONDocument(json), functionLibrary);
        Assertions.assertThat(value).isInstanceOf(Number.class);
        Assertions.assertThat(value).isEqualTo(5);
    }

    @Test
    public void givenAStringVariableMissingFromArray_whenTransformCalled_thenNullReturned() throws DSLTransformException {
        String json = makeJSON("\"Apple\"", "\"Test\"");
        StringVariable variable = new StringVariable("$fields[?(@.third)].third");
        String value = variable.transformFields(new JSONDocument(json), functionLibrary);
        Assertions.assertThat(value).isNull();
    }

    @Test
    public void givenAStringVariableMissingFromDocument_whenTransformCalled_thenNullReturned() throws DSLTransformException {
        String json = makeJSON("\"Apple\"", "\"Test\"");
        StringVariable variable = new StringVariable("$missingField");
        String value = variable.transformFields(new JSONDocument(json), functionLibrary);
        Assertions.assertThat(value).isNull();
    }

    @Test
    public void givenAStringVariableWithIncorrectPath_whenTransformCalled_thenNullReturned() throws DSLTransformException {
        String json = makeJSON("\"Apple\"", "\"Test\"");
        StringVariable variable = new StringVariable("$missingField[?(@.first)].first");
        String value = variable.transformFields(new JSONDocument(json), functionLibrary);
        Assertions.assertThat(value).isNull();
    }

    private String makeJSON(Object first, Object second) {
        StringBuilder json = new StringBuilder();
        json.append("{").append("\"fields\": [").append("{\"first\":").append(first).append("},");
        json.append("{\"second\":").append(second).append("},").append("]}");
        return json.toString();
    }
}
