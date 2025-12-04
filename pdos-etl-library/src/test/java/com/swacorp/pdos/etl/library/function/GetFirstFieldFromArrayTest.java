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

public class GetFirstFieldFromArrayTest {
    private final GetFirstFieldFromArray function = new GetFirstFieldFromArray();
    private final Document document = new JSONDocument("{\"test\": [{\"testField\": \"test1\",\"emptyTestField\": null},{\"testField\": \"test2\",\"emptyTestField\": null}]}");

    @Test
    public void givenTestDataArray_whenTransformFields_thenGetFirstText() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|test[*]");
        Node<?> fieldName = Node.parse("`testField`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(fieldName);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("test1");
    }

    @Test
    public void givenTestDataArrayWithEmptyArray_whenTransformFields_thenGetNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|test[*]");
        Node<?> fieldName = Node.parse("`testField`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(fieldName);
        //act
        String result = function.transformFields(list, new JSONDocument("{\"test\": []}"), new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenTestDataArrayWithNullText_whenTransformFields_thenGetNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|test[*]");
        Node<?> fieldName = Node.parse("`emptyTestField`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(fieldName);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenTestDataArrayWithNotPresentFieldName_whenTransformFields_thenGetNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|test[*]");
        Node<?> fieldName = Node.parse("`testFail`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(fieldName);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }
}
