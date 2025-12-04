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

public class ConvertISO2CountryCodeToISO3Test {
    private List<Document> documentContexts;

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final ConvertISO2CountryCodeToISO3 function = new ConvertISO2CountryCodeToISO3();

    @BeforeEach
    public void setup() throws IOException {
        documentContexts = TestUtils.createInputDocuments();
    }

    @Test
    public void givenValidISO2Code_whenTransformFields_thenConvertISO2CountryCodeToISO3() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> country = Node.parse("`US`");
        List<Node<?>> list = new ArrayList<>();
        list.add(country);

        // act
        String result = function.transformFields(list, documentContexts.get(3), functionLibrary);

        // assert
        Assertions.assertThat(result).isEqualTo("USA");
    }

    @Test
    public void givenInvalidISO2Code_whenTransformFields_thenNotFoundReturned() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> country = Node.parse("`USA`");
        List<Node<?>> list = new ArrayList<>();
        list.add(country);

        // act
        String result = function.transformFields(list, documentContexts.get(3), functionLibrary);

        // assert
        Assertions.assertThat(result).isEqualTo(ConvertISO2CountryCodeToISO3.NOT_FOUND_SCENARIO);
    }

    @Test
    public void givenNullValue_whenTransformFields_thenNotFoundReturned() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> country = Node.parse("");
        List<Node<?>> list = new ArrayList<>();
        list.add(country);

        // act
        String result = function.transformFields(list, documentContexts.get(3), functionLibrary);

        //assert
        Assertions.assertThat(result).isEqualTo(ConvertISO2CountryCodeToISO3.NOT_FOUND_SCENARIO);
    }

    @Test
    public void givenInvalidInput_whenTransformFields_thenThrowDSLParseException() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> country = Node.parse("`ZZZZZ`");
        List<Node<?>> list = new ArrayList<>();
        list.add(country);

        // act
        String result = function.transformFields(list, documentContexts.get(3), functionLibrary);

        //assert
        Assertions.assertThat(result).isEqualTo(ConvertISO2CountryCodeToISO3.NOT_FOUND_SCENARIO);
    }

    @Test
    public void givenInvalidISO2_whenTransformFields_thenThrowDSLParseException() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> country = Node.parse("`ZZ`");
        List<Node<?>> list = new ArrayList<>();
        list.add(country);

        // act
        String result = function.transformFields(list, documentContexts.get(3), functionLibrary);

        //assert
        Assertions.assertThat(result).isEqualTo(ConvertISO2CountryCodeToISO3.NOT_FOUND_SCENARIO);
    }

    //Transform Meta Data Tests
    @Test
    public void givenInvalidInput_whenTransformMetaData_thenNotFoundReturn() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> country = Node.parse("`ZZZZZ`");
        List<Node<?>> list = new ArrayList<>();
        list.add(country);

        // act
        String result = function.transformMetadata(list, documentContexts, functionLibrary);

        //assert
        Assertions.assertThat(result).isEqualTo(ConvertISO2CountryCodeToISO3.NOT_FOUND_SCENARIO);
    }

    //Transform Meta Data Tests
    @Test
    public void givenInvalidISO2_whenTransformMetaData_thenNotFoundReturn() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> country = Node.parse("`ZZ`");
        List<Node<?>> list = new ArrayList<>();
        list.add(country);

        // act
        String result = function.transformMetadata(list, documentContexts, functionLibrary);

        //assert
        Assertions.assertThat(result).isEqualTo(ConvertISO2CountryCodeToISO3.NOT_FOUND_SCENARIO);
    }

    @Test
    public void givenNullValue_whenTransformMetaData_thenNotFoundReturn() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> country = Node.parse("");
        List<Node<?>> list = new ArrayList<>();
        list.add(country);

        // act
        String result = function.transformMetadata(list, documentContexts, functionLibrary);

        //assert
        Assertions.assertThat(result).isEqualTo(ConvertISO2CountryCodeToISO3.NOT_FOUND_SCENARIO);
    }

    @Test
    public void givenInvalidISO2Code_whenTransformMetaData_thenNotFoundReturn() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> country = Node.parse("`USA`");
        List<Node<?>> list = new ArrayList<>();
        list.add(country);

        // act
        String result = function.transformMetadata(list, documentContexts, functionLibrary);

        //assert
        Assertions.assertThat(result).isEqualTo(ConvertISO2CountryCodeToISO3.NOT_FOUND_SCENARIO);
    }

}
