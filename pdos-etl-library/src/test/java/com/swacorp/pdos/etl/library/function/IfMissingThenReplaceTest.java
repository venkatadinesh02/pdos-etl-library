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

public class IfMissingThenReplaceTest {

    private List<Document> documentContexts;

    private List<Document> nullFieldDocuments;

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final IfMissingThenReplace function = new IfMissingThenReplace();

    @BeforeEach
    public void setup() throws IOException {
        documentContexts = TestUtils.createInputDocuments();
        nullFieldDocuments = new ArrayList<>();
        nullFieldDocuments.add(documentContexts.get(3));
    }

    @Test
    public void givenIfMissingThenReplaceWithANullDate_whenFieldTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("^PPI.effectiveDate"));
        parameters.add(Node.parse("`^2020-10-29T12:00:00Z`"));
        Object result = function.transformFields(parameters, documentContexts.get(3), functionLibrary);
        Assertions.assertThat(result).isInstanceOf(ZonedDateTime.class);
        ZonedDateTime date = ZonedDateTime.of(2020, 10, 29, 12, 0, 0, 0, ZoneId.of("UTC"));
        Assertions.assertThat(result).isEqualTo(date);
    }

    @Test
    public void givenIfMissingThenReplaceWitNullParameter_whenFieldTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("$Job.workingcity"));
        parameters.add(Node.parse("`DAL`"));
        Object result = function.transformFields(parameters, documentContexts.get(3), functionLibrary);
        Assertions.assertThat(result.toString()).isEqualTo("DAL");
    }

    @Test
    public void givenIfMissingThenReplaceWithEmptyString_whenFieldTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("``"));
        parameters.add(Node.parse("`DAL`"));
        Object result = function.transformFields(parameters, documentContexts.get(3), functionLibrary);
        Assertions.assertThat(result.toString()).isEqualTo("DAL");
    }

    @Test
    public void givenIfMissingThenReplaceWithPresentValue_whenFieldTransformed_thenFirstReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`test`"));
        parameters.add(Node.parse("`DAL`"));
        Object result = function.transformFields(parameters, documentContexts.get(3), functionLibrary);
        Assertions.assertThat(result.toString()).isEqualTo("test");
    }

    @Test
    public void givenIfMissingThenReplaceWithANullDate_whenMetadataTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("^PPI.effectiveDate"));
        parameters.add(Node.parse("`^2020-10-29T12:00:00Z`"));
        Object result = function.transformMetadata(parameters, nullFieldDocuments, functionLibrary);
        Assertions.assertThat(result).isInstanceOf(ZonedDateTime.class);
        ZonedDateTime date = ZonedDateTime.of(2020, 10, 29, 12, 0, 0, 0, ZoneId.of("UTC"));
        Assertions.assertThat(result).isEqualTo(date);
    }

    @Test
    public void givenIfMissingThenReplaceWitNullParameter_whenMetadataTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("^Job.workingcity"));
        parameters.add(Node.parse("`DAL`"));
        Object result = function.transformMetadata(parameters, nullFieldDocuments, functionLibrary);
        Assertions.assertThat(result.toString()).isEqualTo("DAL");
    }

    @Test
    public void givenIfMissingThenReplaceWithEmptyString_whenMetadataTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("``"));
        parameters.add(Node.parse("`DAL`"));
        Object result = function.transformMetadata(parameters, documentContexts, functionLibrary);
        Assertions.assertThat(result.toString()).isEqualTo("DAL");
    }

    @Test
    public void givenIfMissingThenReplaceWithPresentValue_whenMetadataTransformed_thenFirstReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`test`"));
        parameters.add(Node.parse("`DAL`"));
        Object result = function.transformMetadata(parameters, documentContexts, functionLibrary);
        Assertions.assertThat(result.toString()).isEqualTo("test");
    }
}
