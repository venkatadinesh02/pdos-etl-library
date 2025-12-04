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
public class JoinWithDelimiterTest {

    private final JoinWithDelimiter function = new JoinWithDelimiter();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenTwoString_whenTransformFields_thenJoinedWithDelimiter() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> delimiter = Node.parse("`,`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> str2 = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(delimiter);
        list.add(str);
        list.add(str2);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello,Hello");
    }

    @Test
    public void givenThreeStringsWithOneBlank_whenTransformFields_thenJoinedWithDelimiter() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> delimiter = Node.parse("`,`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> str2 = Node.parse("` `");
        Node<?> str3 = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(delimiter);
        list.add(str);
        list.add(str2);
        list.add(str3);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello,Hello");
    }

    @Test
    public void givenThreeStringsWithOneBlankAndBlankDelimiter_whenTransformFields_thenJoinedWithDelimiter() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> delimiter = Node.parse("` `");
        Node<?> str = Node.parse("` `");
        Node<?> str2 = Node.parse("`Hello`");
        Node<?> str3 = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(delimiter);
        list.add(str);
        list.add(str2);
        list.add(str3);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello Hello");
    }

    @Test
    public void givenTwoStringAndBlankDelimiter_whenTransformFields_thenJoinedWithDelimiter() throws DSLParseException, DSLTransformException {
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
        Assertions.assertThat(result).isEqualTo("Hello Hello");
    }

    @Test
    public void givenTwoString_whenTransformMetaData_thenJoinedWithDelimiter() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> delimiter = Node.parse("`,`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> str2 = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(delimiter);
        list.add(str);
        list.add(str2);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello,Hello");
    }

    @Test
    public void givenStringAndNumber_whenTransformedFields_thenJoinedWithDelimiter() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> delimiter = Node.parse("`,`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> str2 = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(delimiter);
        list.add(str);
        list.add(str2);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello,123");
    }

    @Test
    public void givenStringAndNumber_whenTransformedMetaData_thenJoinedWithDelimiter() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> delimiter = Node.parse("`,`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> str2 = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(delimiter);
        list.add(str);
        list.add(str2);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello,123");
    }

    @Test
    public void givenANullString_whenTransformFields_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> delimiter = Node.parse("`,`");
        Node<?> str = Node.parse("$test2");
        Node<?> str2 = Node.parse("`#123`");
        Node<?> str3 = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(delimiter);
        list.add(str);
        list.add(str2);
        list.add(str3);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123,123");
    }

    @Test
    public void givenANullString_whenTransformMetadata_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> delimiter = Node.parse("`,`");
        Node<?> str = Node.parse("$test2");
        Node<?> str2 = Node.parse("`#123`");
        Node<?> str3 = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(delimiter);
        list.add(str);
        list.add(str2);
        list.add(str3);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123,123");
    }

    @Test
    public void givenAnEmptyString_whenTransformMetadata_thenSkip() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> delimiter = Node.parse("`,`");
        Node<?> str = Node.parse("``");
        Node<?> str2 = Node.parse("`#123`");
        Node<?> str3 = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(delimiter);
        list.add(str);
        list.add(str2);
        list.add(str3);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123,123");
    }

    @Test
    public void givenAnEmptyDelimiter_whenTransformMetadata_thenThrowAnException() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> delimiter = Node.parse("``");
        Node<?> str = Node.parse("`#123`");
        Node<?> str2 = Node.parse("`#123`");
        Node<?> str3 = Node.parse("`#123`");
        List<Node<?>> list = new ArrayList<>();
        list.add(delimiter);
        list.add(str);
        list.add(str2);
        list.add(str3);
        //act/assert
        Assertions.assertThatThrownBy(() -> function.transformMetadata(list, documents, new FunctionLibrary()));
    }

}
