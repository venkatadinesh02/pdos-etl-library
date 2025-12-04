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

public class GetElementFromArrayTest {
    private final GetElementFromArray function = new GetElementFromArray();
    private final Document document = new JSONDocument("{\"test\": [\"testElement\"]}");

    @Test
    public void givenTestDataArray_whenTransformFields_thenGetFirstMatchedElement() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|test[*]");
        Node<?> elementName = Node.parse("`testElement`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(elementName);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("testElement");
    }

    @Test
    public void givenTestDataArrayWithEmptyArray_whenTransformFields_thenGetNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|test[*]");
        Node<?> elementName = Node.parse("`testElement`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(elementName);
        //act
        String result = function.transformFields(list, new JSONDocument("{\"test\": []}"), new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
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
