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

public class IfMatchOrElseTest {
    private List<Document> documentContexts;

    private List<Document> nullFieldDocuments;

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final IfMatchOrElse function = new IfMatchOrElse();

    @BeforeEach
    public void setup() throws IOException {
        documentContexts = TestUtils.createInputDocuments();
        nullFieldDocuments = new ArrayList<>();
        nullFieldDocuments.add(documentContexts.get(3));
    }

    @Test
    public void giveIfMatchOrElseWithMatch_whenFieldTransformed_thenFirstReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`first`"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`first`"));
        parameters.add(Node.parse("`nope`"));
        Object result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo("matched");
    }

    @Test
    public void giveIfMatchOrElseWithNonMatch_whenFieldTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`first`"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`second`"));
        parameters.add(Node.parse("`nope`"));
        Object result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo("nope");
    }

    @Test
    public void giveIfMatchOrElseWithMatchInDocument_whenFieldTransformed_thenFirstReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("$PPI.first"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`John`"));
        parameters.add(Node.parse("`nope`"));
        Object result = function.transformFields(parameters, documentContexts.get(2), functionLibrary);
        Assertions.assertThat(result).isEqualTo("matched");
    }

    @Test
    public void giveIfMatchOrElseWithNonMatchInDocument_whenFieldTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("$PPI.first"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`Johnny`"));
        parameters.add(Node.parse("`nope`"));
        Object result = function.transformFields(parameters, documentContexts.get(2), functionLibrary);
        Assertions.assertThat(result).isEqualTo("nope");
    }

    @Test
    public void giveIfMatchOrElseWithFirstNull_whenFieldTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("$Job.workingcity"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`second`"));
        parameters.add(Node.parse("`nope`"));
        Object result = function.transformFields(parameters, documentContexts.get(3), functionLibrary);
        Assertions.assertThat(result).isEqualTo("nope");
    }

    @Test
    public void giveIfMatchOrElseWithMatch_whenMetadataTransformed_thenFirstReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`first`"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`first`"));
        parameters.add(Node.parse("`nope`"));
        Object result = function.transformMetadata(parameters, nullFieldDocuments, functionLibrary);
        Assertions.assertThat(result).isEqualTo("matched");
    }

    @Test
    public void giveIfMatchOrElseWithNonMatch_whenMetadataTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`first`"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`second`"));
        parameters.add(Node.parse("`nope`"));
        Object result = function.transformMetadata(parameters, nullFieldDocuments, functionLibrary);
        Assertions.assertThat(result).isEqualTo("nope");
    }

    @Test
    public void giveIfMatchOrElseWithFirstNull_whenMetadataTransformed_thenSecondReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("$Job.workingcity"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("`second`"));
        parameters.add(Node.parse("`nope`"));
        Object result = function.transformMetadata(parameters, nullFieldDocuments, functionLibrary);
        Assertions.assertThat(result).isEqualTo("nope");
    }

    @Test
    public void giveReplaceIfMatchWithANullMatch_whenMetaDataTransformed_thenFirstReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("^PPI.effectiveDate"));
        parameters.add(Node.parse("`matched`"));
        parameters.add(Node.parse("^PPI.effectiveDate"));
        parameters.add(Node.parse("`nope`"));
        Object result = function.transformMetadata(parameters, nullFieldDocuments, functionLibrary);
        Assertions.assertThat(result).isEqualTo("matched");
    }
}
