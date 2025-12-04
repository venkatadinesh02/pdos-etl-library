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

public class FixedWidthTest {
    private final FixedWidth function = new FixedWidth();
    private final Document document = new JSONDocument("{\"test\":\"test\", \"test2\":null}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenNumberLessThanStringLength_whenTransformFields_thenGetFixedWidth() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#3`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hel");
    }

    @Test
    public void givenZero_whenTransformFields_thenGetFixedWidth() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#0`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("");
    }

    @Test
    public void givenNumberGreaterThanStringLength_whenTransformFields_thenGetFixedWidth() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#9`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello    ");
    }

    @Test
    public void givenNegativeNumber_whenTransformFields_thenThrowException() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#-9`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        //act
        Assertions.assertThatThrownBy(() -> function.transformFields(list, document, new FunctionLibrary()));
    }

    @Test
    public void givenNumberLessThanStringLength_whenTransformMetaData_thenGetFixedWidth() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#3`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hel");
    }

    @Test
    public void givenZero_whenTransformMetaData_thenGetFixedWidth() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#0`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("");
    }

    @Test
    public void givenNumberGreaterThanStringLength_whenTransformMetaData_thenGetFixedWidth() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#9`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello    ");
    }

    @Test
    public void givenNegativeNumber_whenTransformMetaData_thenThrowException() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#-9`");
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        //act
        Assertions.assertThatThrownBy(() -> function.transformMetadata(list, documents, new FunctionLibrary()));
    }

    @Test
    public void givenANullString_whenTransformFields_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#11`");
        Node<?> str = Node.parse("$test2");
        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("           ");
    }

    @Test
    public void givenANullString_whenTransformMetadata_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#9`");
        Node<?> str = Node.parse("");
        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("         ");
    }
}
