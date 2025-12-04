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

public class RemoveGivenCharactersTest {
    private final RemoveGivenCharacters function = new RemoveGivenCharacters();
    private final Document document = new JSONDocument("{\"test\":\"test\",\"test2\":null}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenCharactersToRemove_whenTransformFields_thenRemoveGivenCharacters() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`12Hel.34#l o5_6`");
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`[^a-zA-Z]`"));
        parameters.add(str);
        //act
        String result = function.transformFields(parameters, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void givenCharactersToRemove_whenTransformMetadata_thenRemoveGivenCharacters() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`12Hel.34#l o5_6`");
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`[^a-zA-Z]`"));
        parameters.add(str);
        //act
        String result = function.transformMetadata(parameters, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void givenNoMatchingCharactersToRemove_whenTransformFields_thenReturnOriginalValue() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`HELLOworld`");
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`[0-9]`"));
        parameters.add(str);
        //act
        String result = function.transformFields(parameters, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("HELLOworld");
    }

    @Test
    public void givenNoMatchingCharactersToRemove_whenTransformMetadata_thenReturnOriginalValue() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`HELLOworld`");
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`[0-9]`"));
        parameters.add(str);
        //act
        String result = function.transformMetadata(parameters, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("HELLOworld");
    }

    @Test
    public void givenNullParameterToRemove_whenTransformFields_thenThrowException() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`HELLOworld`");
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("$test2"));
        parameters.add(str);
        //act/assert
        Assertions.assertThatThrownBy(() -> function.transformFields(parameters, document, new FunctionLibrary()))
                .isInstanceOf(DSLTransformException.class)
                .hasMessage("First parameter for RemoveGivenCharacters function cannot be null");
    }

    @Test
    public void givenNullParameterToRemove_whenTransformMetadata_thenThrowException() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`HELLOworld`");
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("$test2"));
        parameters.add(str);
        //act/assert
        Assertions.assertThatThrownBy(() -> function.transformMetadata(parameters, documents, new FunctionLibrary()))
                .isInstanceOf(DSLTransformException.class)
                .hasMessage("First parameter for RemoveGivenCharacters function cannot be null");
    }

    @Test
    public void givenEmptyParameterToRemove_whenTransformFields_thenReturnOriginalValue() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`HELLOworld`");
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse(""));
        parameters.add(str);
        //act
        String result = function.transformFields(parameters, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("HELLOworld");
    }

    @Test
    public void givenEmptyParameterToRemove_whenTransformMetadata_thenReturnOriginalValue() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`HELLOworld`");
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse(""));
        parameters.add(str);
        //act
        String result = function.transformMetadata(parameters, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("HELLOworld");
    }

    @Test
    public void givenANullString_whenTransformFields_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("$test2");
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`[0-9]`"));
        parameters.add(str);
        //act
        String result = function.transformFields(parameters, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenANullString_whenTransformMetadata_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("$test2");
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`[0-9]`"));
        parameters.add(str);
        //act
        String result = function.transformMetadata(parameters, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenAMissingField_whenTransformFields_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("$notafield");
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`[0-9]`"));
        parameters.add(str);
        //act
        String result = function.transformFields(parameters, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenAMissingField_whenTransformMetadata_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("$notafield");
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`[0-9]`"));
        parameters.add(str);
        //act
        String result = function.transformMetadata(parameters, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }
}
