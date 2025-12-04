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

public class RemoveNonDigitCharactersTest {
    private final RemoveNonDigitCharacters function = new RemoveNonDigitCharacters();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenNonDigitCharacters_whenTransformFields_thenRemoveNonDigitCharacters() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`12Hel.34lo56`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123456");
    }

    @Test
    public void givenNoNodDigitCharacters_whenTransformFields_thenRemoveNonDigitCharacters() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`12345`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("12345");
    }

    @Test
    public void givenNonDigitCharacters_whenTransformMetaData_thenRemoveNonDigitCharacters() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`12Hel.34lo56`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123456");
    }

    @Test
    public void givenNoNodDigitCharacters_whenTransformMetaData_thenRemoveNonDigitCharacters() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`12345`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("12345");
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
