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
import java.util.ArrayList;
import java.util.List;

public class ReplaceIfMatchTest {

    private List<Document> documentContexts;

    private List<Document> nullFieldDocuments;

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final ReplaceIfMatch function = new ReplaceIfMatch();

    @BeforeEach
    public void setup() throws IOException {
        documentContexts = TestUtils.createInputDocuments();
        nullFieldDocuments = new ArrayList<>();
        nullFieldDocuments.add(documentContexts.get(3));
    }

    @Test
    public void giveReplaceIfMatchWithMatch_whenFieldTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`first`"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`first`"));
        Object result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo("matched");
    }

    @Test
    public void giveReplaceIfMatchWithNonMatch_whenFieldTransformed_thenFirstReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`first`"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`second`"));
        Object result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo("first");
    }

    @Test
    public void giveReplaceIfMatchWithOnlyFirstNull_whenFieldTransformed_thenFirstReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("$Job.workingcity"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`second`"));
        Object result = function.transformFields(parameters, documentContexts.get(3), functionLibrary);
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void giveReplaceIfMatchWithMatch_whenMetadataTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`first`"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`first`"));
        Object result = function.transformMetadata(parameters, documentContexts, functionLibrary);
        Assertions.assertThat(result).isEqualTo("matched");
    }

    @Test
    public void giveReplaceIfMatchWithNonMatch_whenMetadataTransformed_thenFirstReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`first`"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`second`"));
        Object result = function.transformMetadata(parameters, documentContexts, functionLibrary);
        Assertions.assertThat(result).isEqualTo("first");
    }

    @Test
    public void giveReplaceIfMatchWithOnlyFirstNull_whenMetadataTransformed_thenFirstReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("$Job.workingcity"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`second`"));
        Object result = function.transformMetadata(parameters, nullFieldDocuments, functionLibrary);
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void giveReplaceIfMatchWithANullMatch_whenMetaDataTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("^PPI.effectiveDate"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("^PPI.effectiveDate"));
        Object result = function.transformMetadata(parameters, nullFieldDocuments, functionLibrary);
        Assertions.assertThat(result).isEqualTo("matched");
    }

    @Test
    public void giveReplaceIfMatchWithMissingField_whenMetadataTransformed_thenReturnNull() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("$Job.notafield"));
        parameters.add(Node.parse("`first`"));
        parameters.add(Node.parse("`second`"));
        Object result = function.transformMetadata(parameters, nullFieldDocuments, functionLibrary);
        Assertions.assertThat(result).isNull();
    }
}
