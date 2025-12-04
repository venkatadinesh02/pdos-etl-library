package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.document.JSONDocument;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class GetFirstElementFromArrayContainingStringTest {
    private final GetFirstElementFromArrayContainingString function = new GetFirstElementFromArrayContainingString();
    private final Document document = new JSONDocument("{\"test\": [\"index1_targetKeyword\"]}");

    @Test
    public void givenTestDataArray_whenTransformFields_thenGetFirstMatchedElement() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|test[*]");
        Node<?> elementName = Node.parse("`targetKeyword`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(elementName);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("index1_targetKeyword");
    }

    @Test
    public void givenTestDataArrayWithEmptyArray_whenTransformFields_thenGetNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|test[*]");
        Node<?> elementName = Node.parse("`targetKeyword`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(elementName);
        //act
        String result = function.transformFields(list, new JSONDocument("{\"test\": []}"), new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenTestDataArray_whenTransformFieldsFirstInvalid_thenGetFirstMatchedElement() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|test[*]");
        Node<?> elementName = Node.parse("`targetKeyword`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(elementName);
        //act
        String result = function.transformFields(list, new JSONDocument("{\"test\": [\"Invalid\",\"index2_targetKeyword\"]}"), new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("index2_targetKeyword");
    }

    @Test
    public void givenTestDataArray_whenTransformFieldsMultipleValid_thenGetFirstMatchedElement() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|test[*]");
        Node<?> elementName = Node.parse("`targetKeyword`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(elementName);
        //act
        String result = function.transformFields(list, new JSONDocument("{\"test\": [\"index1_targetKeyword\",\"index2_targetKeyword\"]}"), new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("index1_targetKeyword");
    }

    @Test
    public void givenTestDataArray_whenTransformFieldsMultipleValidInvalid_thenGetFirstMatchedElement() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|test[*]");
        Node<?> elementName = Node.parse("`targetKeyword`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(elementName);
        //act
        String result = function.transformFields(list, new JSONDocument("{\"test\": [\"Invalid\",\"index2_targetKeyword\",\"index3_targetKeyword\"]}"), new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("index2_targetKeyword");
    }


    @Test
    public void givenTestDataArrayWithNotPresentElement_whenTransformFields_thenGetNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|test[*]");
        Node<?> elementName = Node.parse("`testFail`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(elementName);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }
}
