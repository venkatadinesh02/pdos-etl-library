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

public class FormatAsDashPhoneNumberTest {
    private final FormatAsDashPhoneNumber function = new FormatAsDashPhoneNumber();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenStringTenLong_whenTransformFields_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`1234567890`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-456-7890");
    }

    @Test
    public void givenStringGreaterThanTenLong_whenTransformFields_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`1234567890123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-456-7890123");
    }

    @Test
    public void givenStringLessThanSevenLong_whenTransformFields_thenReturnStringWithoutChanges() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123");
    }

    @Test
    public void givenNumberTenLong_whenTransformFields_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#1234567890`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-456-7890");
    }

    @Test
    public void givenNumberLessThanTenAndGreaterThenSevenLong_whenTransformFields_thenReturnStringWithoutChanges() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#12345678`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("12345678");

    }

    @Test
    public void givenNumberWithNonDigitCharacters_whenTransformFields_thenReturnStringWithoutChanges() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`$123-4567`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-4567");

    }

    @Test
    public void givenNumberSevenLong_whenTransformFields_thenReturnPhoneWithoutAreaCode() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#1234567`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-4567");

    }

    @Test
    public void givenNumberGreaterThanTenLong_whenTransformFields_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#1234567890123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-456-7890123");
    }

    @Test
    public void givenStringTenLong_whenTransformMetaData_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`1234567890`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-456-7890");
    }

    @Test
    public void givenStringGreaterThanTenLong_whenTransformMetaData_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`1234567890123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-456-7890123");
    }

    @Test
    public void givenStringLessThanSevenLong_whenTransformMetaData_thenReturnStringWithoutChanges() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123");
    }

    @Test
    public void givenNumberTenLong_whenTransformMetaData_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#1234567890`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-456-7890");
    }

    @Test
    public void givenNumberSevenLong_whenTransformMetaData_thenReturnPhoneWithoutAreaCode() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#1234567`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-4567");
    }

    @Test
    public void givenNumberGreaterThanTenLong_whenTransformMetaData_thenFormatAsDashedPhoneNumber() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`#1234567890123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123-456-7890123");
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
    public void givenAnEmptyString_whenTransformFields_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("``");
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
