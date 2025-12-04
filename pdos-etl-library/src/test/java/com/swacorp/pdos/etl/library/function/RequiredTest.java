package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.TestUtils;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class RequiredTest {

    private List<Document> documentContexts;

    private List<Document> nullFieldDocuments;

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final Required function = new Required();

    @BeforeEach
    public void setup() throws IOException {
        documentContexts = TestUtils.createInputDocuments();
        nullFieldDocuments = new ArrayList<>();
        nullFieldDocuments.add(documentContexts.get(3));
    }

    @Test
    public void givenMissingObjectThenThrowException() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("^PPI.effectiveDate"));
        Assertions.assertThatThrownBy(() -> function.transformFields(parameters, documentContexts.get(3), functionLibrary));
    }

    @Test
    public void givenMissingFieldThenThrowException() throws DSLParseException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("$Job.workingcity"));
        Assertions.assertThatThrownBy(() -> function.transformFields(parameters, documentContexts.get(3), functionLibrary));
    }

    @Test
    public void givenEmptyStringThenThrowException() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("``"));
        Assertions.assertThatThrownBy(() -> function.transformFields(parameters, documentContexts.get(3), functionLibrary));
    }

    @Test
    public void givenFoundValueThenReturnValue() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`test`"));
        Object result = function.transformFields(parameters, documentContexts.get(3), functionLibrary);
        Assertions.assertThat(result.toString()).isEqualTo("test");
    }

    @Test
    public void givenFoundObjectThenReturnObject() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`^2020-10-29T12:00:00Z`"));
        Object result = function.transformFields(parameters, documentContexts.get(3), functionLibrary);
        Assertions.assertThat(result).isInstanceOf(ZonedDateTime.class);
        ZonedDateTime date = ZonedDateTime.of(2020, 10, 29, 12, 0, 0, 0, ZoneId.of("UTC"));
        Assertions.assertThat(result).isEqualTo(date);
    }
}
