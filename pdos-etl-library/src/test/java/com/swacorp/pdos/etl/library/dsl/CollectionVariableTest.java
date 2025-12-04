package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.document.JSONDocument;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.ZoneId;
import java.time.ZonedDateTime;

@SpringJUnitConfig()
public class CollectionVariableTest {

    private final String pathToValue = "$fields[*].field";

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    @Test
    public void givenAStringArrayVariable_whenTransformCalled_thenStringArrayReturned() throws DSLTransformException {
        String json = makeJSON("Apple", "Test");
        CollectionVariable variable = new CollectionVariable(pathToValue);
        Object[] array = variable.transformFields(new JSONDocument(json), functionLibrary).toArray();
        Assertions.assertThat(array[0]).isInstanceOf(String.class);
        Assertions.assertThat(array[0]).isEqualTo("Apple");
    }

    @Test
    public void givenAIntegerArrayVariable_whenTransformCalled_thenIntegerArrayReturned() throws DSLTransformException {
        String json = makeJSON("10", "20");
        CollectionVariable variable = new CollectionVariable(pathToValue);
        Object[] array = variable.transformFields(new JSONDocument(json), functionLibrary).toArray();
        Assertions.assertThat(array[0]).isInstanceOf(Integer.class);
        Assertions.assertThat(array[0]).isEqualTo(10);
    }

    @Test
    public void givenADoubleArrayVariable_whenTransformCalled_thenDoubleArrayReturned() throws DSLTransformException {
        String json = makeJSON("10.0", "20.0");
        CollectionVariable variable = new CollectionVariable(pathToValue);
        Object[] array = variable.transformFields(new JSONDocument(json), functionLibrary).toArray();
        Assertions.assertThat(array[0]).isInstanceOf(Double.class);
        Assertions.assertThat(array[0]).isEqualTo(10.0);
    }

    @Test
    public void givenABooleanArrayVariable_whenTransformCalled_thenBooleanArrayReturned() throws DSLTransformException {
        String json = makeJSON("true", "false");
        CollectionVariable variable = new CollectionVariable(pathToValue);
        Object[] array = variable.transformFields(new JSONDocument(json), functionLibrary).toArray();
        Assertions.assertThat(array[0]).isInstanceOf(Boolean.class);
        Assertions.assertThat(array[0]).isEqualTo(true);
    }

    @Test
    public void givenADateArrayVariable_whenTransformCalled_thenDateArrayReturned() throws DSLTransformException {
        String json = makeJSON("2020-10-29T12:00:00Z", "2019-10-29T12:00:00Z");
        CollectionVariable variable = new CollectionVariable(pathToValue);
        Object[] array = variable.transformFields(new JSONDocument(json), functionLibrary).toArray();
        Assertions.assertThat(array[0]).isInstanceOf(ZonedDateTime.class);
        ZonedDateTime date = ZonedDateTime.of(2020, 10, 29, 12, 0, 0, 0, ZoneId.of("UTC"));
        Assertions.assertThat(array[0]).isEqualTo(date);
    }

    @Test
    public void givenAMismatchedArray_whenTransformCalled_thenStringArrayReturned() throws DSLTransformException {
        String json = makeJSON("10.0", "2019-10-29T12:00:00Z");
        CollectionVariable variable = new CollectionVariable(pathToValue);
        Object[] array = variable.transformFields(new JSONDocument(json), functionLibrary).toArray();
        Assertions.assertThat(array[0]).isInstanceOf(String.class);
        Assertions.assertThat(array[0]).isEqualTo("10.0");
    }

    @Test
    public void givenAnEmptyArray_whenTransformCalled_thenNullReturned() throws DSLTransformException {
        String json = makeJSON("Apple", "Test");
        CollectionVariable variable = new CollectionVariable("$fields[*].field2");
        Object array = variable.transformFields(new JSONDocument(json), functionLibrary);
        Assertions.assertThat(array).isNull();
    }

    @Test
    public void givenAnInvalidPath_whenTransformCalled_thenNullReturned() throws DSLTransformException {
        String json = makeJSON("Apple", "Test");
        CollectionVariable variable = new CollectionVariable("$test[*].field");
        Object array = variable.transformFields(new JSONDocument(json), functionLibrary);
        Assertions.assertThat(array).isNull();
    }

    private String makeJSON(String first, String second) {
        StringBuilder json = new StringBuilder();
        json.append("{").append("\"fields\": [").append("{\"field\":\"").append(first).append("\"},");
        json.append("{\"field\":\"").append(second).append("\"},").append("]}");
        return json.toString();
    }
}

