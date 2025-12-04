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

class FormatDateTest {

    private List<Document> documentContexts;

    private List<Document> nullFieldDocuments = new ArrayList<>();

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final FormatDate function = new FormatDate();

    @BeforeEach
    public void setup() throws IOException {
        documentContexts = TestUtils.createInputDocuments();
        nullFieldDocuments.add(documentContexts.get(3));
    }

    @Test
    void givenFormatDateWithADateParameter_whenFieldTransformed_thenFormattedDateReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`YYYY/MM/dd hh:mm:ss`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`00/00/0000`"));
        parameters.add(Node.parse("`^2020-10-29T12:00:00Z`"));
        String result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo("2020/10/29 07:00:00");
    }

    @Test
    void givenFormatDateWithAStringDateParameter_whenFieldTransformed_thenFormattedDateReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`YYYY/MM/dd hh:mm:ss`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`00/00/0000`"));
        parameters.add(Node.parse("`2020-10-29T12:00:00Z`"));
        String result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo("2020/10/29 07:00:00");
    }

    @Test
    void givenFormatDateWithANonStringParameter_whenFieldTransformed_thenExceptionThrown() throws DSLParseException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`#10`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`00/00/0000`"));
        parameters.add(Node.parse("`^2020-10-29T12:00:00Z`"));
        Assertions.assertThatThrownBy(() -> function.transformFields(parameters, documentContexts.get(0), functionLibrary)).isInstanceOf(DSLTransformException.class);
    }

    @Test
    void givenFormatDateWithNonFormatString_whenFieldTransformed_thenExceptionThrown() throws DSLParseException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`apple`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`00/00/0000`"));
        parameters.add(Node.parse("`^2020-10-29T12:00:00Z`"));
        Assertions.assertThatThrownBy(() -> function.transformFields(parameters, documentContexts.get(0), functionLibrary)).isInstanceOf(DSLTransformException.class);
    }

    @Test
    void givenFormatDateWithAStringAndNullDateParameter_whenFieldTransformed_thenDateReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`YYYY/MM/dd hh:mm:ss`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`00/00/0000`"));
        parameters.add(Node.parse("^PPI.effectiveDate"));
        String result = function.transformFields(parameters, documentContexts.get(3), functionLibrary);
        Assertions.assertThat(result).isEqualTo("00/00/0000");
    }

    @Test
    void givenFormatDateWithANonStringNullFormat_whenFieldTransformed_thenExceptionThrown() throws DSLParseException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`YYYY/MM/dd hh:mm:ss`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`#001`"));
        parameters.add(Node.parse("^PPI.effectiveDate"));
        Assertions.assertThatThrownBy(() -> function.transformFields(parameters, documentContexts.get(3), functionLibrary)).isInstanceOf(DSLTransformException.class);
    }

    @Test
    public void givenFormatDateWithAStringAndADateParameter_whenMetaDataTransformed_thenFormattedDateReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`YYYY/MM/dd hh:mm:ss`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`00/00/0000`"));
        parameters.add(Node.parse("`^2020-10-29T12:00:00Z`"));
        String result = function.transformMetadata(parameters, documentContexts, functionLibrary);
        Assertions.assertThat(result).isEqualTo("2020/10/29 07:00:00");
    }

    @Test
    public void givenFormatDateWithANonStringParameter_whenMetaDataTransformed_thenExceptionThrown() throws DSLParseException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`#10`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`00/00/0000`"));
        parameters.add(Node.parse("`^2020-10-29T12:00:00Z`"));
        Assertions.assertThatThrownBy(() -> function.transformMetadata(parameters, documentContexts, functionLibrary)).isInstanceOf(DSLTransformException.class);
    }

    @Test
    public void givenFormatDateWithNonFormatString_whenMetaDataTransformed_thenExceptionThrown() throws DSLParseException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`apple`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`00/00/0000`"));
        parameters.add(Node.parse("`^2020-10-29T12:00:00Z`"));
        Assertions.assertThatThrownBy(() -> function.transformMetadata(parameters, documentContexts, functionLibrary)).isInstanceOf(DSLTransformException.class);
    }

    @Test
    public void givenFormatDateWithAStringAndNullDateParameter_whenMetaDataTransformed_thenDateReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`YYYY/MM/dd hh:mm:ss`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`00/00/0000`"));
        parameters.add(Node.parse("^PPI.effectiveDate"));
        String result = function.transformMetadata(parameters, nullFieldDocuments, functionLibrary);
        Assertions.assertThat(result).isEqualTo("00/00/0000");
    }

    @Test
    public void givenFormatDateWithANonString_whenMetaDataTransformed_thenExceptionThrown() throws DSLParseException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`YYYY/MM/dd hh:mm:ss`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`#001`"));
        parameters.add(Node.parse("^PPI.effectiveDate"));
        Assertions.assertThatThrownBy(() -> function.transformMetadata(parameters, documentContexts, functionLibrary)).isInstanceOf(DSLTransformException.class);
    }

    @Test
    public void givenFormatDateWithAStringOffsetDateTimeParameter_whenFieldTransformed_thenFormattedDateReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`YYYY/MM/dd HH:mm:ss`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`00/00/0000`"));
        parameters.add(Node.parse("`2020-10-24T19:30:34.825-07:00`"));
        String result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo("2020/10/24 21:30:34");
    }

    @Test
    public void givenFormatDateWithAStringOffsetDateParameter_whenFieldTransformed_thenFormattedDateReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`YYYY/MM/dd`"));
        parameters.add(Node.parse("`America/Chicago`"));
        parameters.add(Node.parse("`00/00/0000`"));
        parameters.add(Node.parse("`2020-10-24-07:00`"));
        String result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo("2020/10/24");
    }
}
