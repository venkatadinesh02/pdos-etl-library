package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.document.JSONDocument;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.ArrayList;
import java.util.List;

@SpringJUnitConfig()
public class LeadingZerosTest {

    private final LeadingZeros function = new LeadingZeros();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");
    private final List<Document>  documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenPositiveNumberAndStringParameters_whenFieldTransformed_thenPrependZeros() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#7`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("00Hello");
    }

    @Test
    public void givenZeroAndStringParameters_whenFieldTransformed_thenPrependZeros() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#0`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void givenNegativeNumberAndStringParameters_whenFieldTransformed_thenPrependZeros() throws DSLParseException {
        //assemble
        Node<?> number = Node.parse("`#-3`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        //act
        try {
            Assertions.assertThat(function.transformFields(list, document, new FunctionLibrary())).isEqualTo("Hello");
        } catch (Throwable e) {
            Assertions.assertThat(e).isInstanceOf(Exception.class);
        }
    }

    @Test
    public void givenPositiveNumberAndNumberParameters_whenFieldTransformed_thenPrependZeros() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#7`");
        Node<?> str = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("0000123");
    }

    @Test
    public void givenZeroAndNumberParameters_whenFieldTransformed_thenPrependZeros() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#0`");
        Node<?> str = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123");
    }

    @Test
    public void givenNegativeNumberAndNumberParameters_whenFieldTransformed_thenPrependZeros() throws DSLParseException {
        //assemble
        Node<?> number = Node.parse("`#-1`");
        Node<?> str = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        //act
        try {
            Assertions.assertThat(function.transformFields(list, document, new FunctionLibrary())).isEqualTo("123");
        } catch (Throwable e) {
            Assertions.assertThat(e).isInstanceOf(Exception.class);
        }
    }

    @Test
    public void givenPositiveNumberAndStringParameters_whenMetaDataTransformed_thenPrependZeros() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#7`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("00Hello");
    }

    @Test
    public void givenZeroAndStringParameters_whenMetaDataTransformed_thenPrependZeros() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#0`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void givenNegativeNumberAndStringParameters_whenMetaDataTransformed_thenPrependZeros() throws DSLParseException {
        //assemble
        Node<?> number = Node.parse("`#-3`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        //act
        try {
            Assertions.assertThat(function.transformMetadata(list, documents, new FunctionLibrary())).isEqualTo("Hello");
        } catch (Throwable e) {
            Assertions.assertThat(e).isInstanceOf(Exception.class);
        }
    }

    @Test
    public void givenPositiveNumberAndNumberParameters_whenMetaDataTransformed_thenPrependZeros() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#7`");
        Node<?> str = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("0000123");
    }

    @Test
    public void givenZeroAndNumberParameters_whenMetaDataTransformed_thenPrependZeros() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#0`");
        Node<?> str = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123");
    }

    @Test
    public void givenNegativeNumberAndNumberParameters_whenMetaDataTransformed_thenPrependZeros() throws DSLParseException {
        //assemble
        Node<?> number = Node.parse("`#-1`");
        Node<?> str = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        //act
        try {
            Assertions.assertThat(function.transformMetadata(list, documents, new FunctionLibrary())).isEqualTo("123");
        } catch (Throwable e) {
            Assertions.assertThat(e).isInstanceOf(Exception.class);
        }
    }

    @Test
    public void givenANullString_whenTransformFields_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#9`");
        Node<?> str = Node.parse("$test2");
        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenANullString_whenTransformMetadata_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#9`");
        Node<?> str = Node.parse("$test2");
        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

}
