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

public class FormatAsSSNTest {
    private final FormatAsSSN function = new FormatAsSSN();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenStringNineLong_whenTransformFields_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`123456789`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-45-6789");
    }

    @Test
    public void givenStringGreaterThanNineLong_whenTransformFields_thenThrowException() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`1234567890123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        Assertions.assertThatThrownBy(() -> function.transformFields(list, document, new FunctionLibrary()));
    }

    @Test
    public void givenStringLessThanNineLong_whenTransformFields_thenThrowException() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        Assertions.assertThatThrownBy(() -> function.transformMetadata(list, documents, new FunctionLibrary()));
    }

    @Test
    public void givenNumberNineLong_whenTransformFields_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#123456789`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-45-6789");
    }

    @Test
    public void givenNumberLessThanNineLong_whenTransformFields_thenThrowException() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        Assertions.assertThatThrownBy(() -> function.transformMetadata(list, documents, new FunctionLibrary()));

    }

    @Test
    public void givenNumberGreaterThanNineLong_whenTransformFields_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#1234567890123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        Assertions.assertThatThrownBy(() -> function.transformFields(list, document, new FunctionLibrary()));
    }

    @Test
    public void givenStringNineLong_whenTransformMetaData_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`123456789`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-45-6789");
    }

    @Test
    public void givenStringGreaterThanNineLong_whenTransformMetaData_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`1234567890123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        Assertions.assertThatThrownBy(() -> function.transformMetadata(list, documents, new FunctionLibrary()));
    }

    @Test
    public void givenStringLessThanNineLong_whenTransformMetaData_thenThrowException() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        Assertions.assertThatThrownBy(() -> function.transformMetadata(list, documents, new FunctionLibrary()));
    }

    @Test
    public void givenNumberNineLong_whenTransformMetaData_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#123456789`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-45-6789");
    }

    @Test
    public void givenNumberLessThanNineLong_whenTransformMetaData_thenThrowException() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        Assertions.assertThatThrownBy(() -> function.transformMetadata(list, documents, new FunctionLibrary()));
    }

    @Test
    public void givenNumberGreaterThanNineLong_whenTransformMetaData_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#1234567890123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        Assertions.assertThatThrownBy(() -> function.transformMetadata(list, documents, new FunctionLibrary()));
    }

    @Test
    public void givenANullString_whenTransformFields_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("$test2");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenANullString_whenTransformMetadata_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("$test2");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }
}
