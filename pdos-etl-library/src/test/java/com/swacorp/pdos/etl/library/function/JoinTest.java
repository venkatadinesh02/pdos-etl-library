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

@SpringJUnitConfig
public class JoinTest {

    private final Join function = new Join();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenTwoString_whenTransformFields_thenJoined() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`Hello`");
        Node<?> str2 = Node.parse("`There`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        list.add(str2);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("HelloThere");
    }

    @Test
    public void givenThreeStringsWithOneBlank_whenTransformFields_thenJoined() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`Hello`");
        Node<?> str2 = Node.parse("` `");
        Node<?> str3 = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        list.add(str2);
        list.add(str3);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("HelloHello");
    }

    @Test
    public void givenTwoStringAndBlankFirstString_whenTransformFields_thenJoined() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> delimiter = Node.parse("` `");
        Node<?> str = Node.parse("`Hello`");
        Node<?> str2 = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(delimiter);
        list.add(str);
        list.add(str2);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("HelloHello");
    }

    @Test
    public void givenTwoString_whenTransformMetadata_thenJoined() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`Hello`");
        Node<?> str2 = Node.parse("`There`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        list.add(str2);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("HelloThere");
    }

    @Test
    public void givenThreeStrings_whenTransformFields_thenJoinThem() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`Hello`");
        Node<?> str2 = Node.parse("` There`");
        Node<?> str3 = Node.parse("` y'all`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        list.add(str2);
        list.add(str3);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello There y'all");
    }

    @Test
    public void givenOneString_whenTransformFields_thenReturn() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void givenANullValueAndString_whenTransformFields_thenSkip() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`This is`");
        Node<?> str2 = Node.parse("$test2");
        Node<?> str3 = Node.parse("$test");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        list.add(str2);
        list.add(str3);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("This istest");
    }

    @Test
    public void givenANullValueAndString_whenTransformMetadata_thenSkip() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`This is`");
        Node<?> str2 = Node.parse("");
        Node<?> str3 = Node.parse("`test`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        list.add(str2);
        list.add(str3);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("This istest");
    }

    @Test
    public void givenAValueAndString_whenTransformFields_thenJoinThem() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`This is a `");
        Node<?> str2 = Node.parse("$test");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        list.add(str2);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("This is a test");
    }

    @Test
    public void givenAEmptyStringAndString_whenTransformFields_thenSkip() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`This is`");
        Node<?> str2 = Node.parse("``");
        Node<?> str3 = Node.parse("$test");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        list.add(str2);
        list.add(str3);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("This istest");
    }
}
