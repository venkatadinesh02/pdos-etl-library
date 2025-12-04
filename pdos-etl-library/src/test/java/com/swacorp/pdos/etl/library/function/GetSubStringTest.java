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
public class GetSubStringTest {

    private final GetSubString function = new GetSubString();
    private final Document document = new JSONDocument("{\"test\":null}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenStartingAndEndingIndex_whenTransformFields_thenSubstring() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#0`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> endingIndex = Node.parse("`#3`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hel");
    }

    @Test
    public void givenStartingAndEndingIndexNotAtBeginning_whenTransformFields_thenSubstring() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#2`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> endingIndex = Node.parse("`#3`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("l");
    }

    @Test
    public void givenStartingAndEndingIndexOfLengthOfString_whenTransformFields_thenFullStringReturned() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#0`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> endingIndex = Node.parse("`#5`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void givenStartingAndEndingIndexWhenValueIsNull_whenTransformFields_thenNullIsReturned() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#0`");
        Node<?> str = Node.parse("$test");
        Node<?> endingIndex = Node.parse("`#3`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo(null);
    }

    @Test
    public void givenStartingIndexIsLargerThanEndIndex_whenTransformFields_thenExceptionIsThrown() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#4`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> endingIndex = Node.parse("`#2`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        // act/assert
        Assertions.assertThatThrownBy(() -> function.transformFields(list, document, new FunctionLibrary()));
    }

    @Test
    public void givenStartingIndexIsNegative_whenTransformFields_thenExceptionIsThrown() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#-3`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> endingIndex = Node.parse("`#2`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        // act/assert
        Assertions.assertThatThrownBy(() -> function.transformFields(list, document, new FunctionLibrary()));
    }

    @Test
    public void givenEndingIndexIsPastEndOfString_whenTransformFields_thenExceptionIsThrown() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#2`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> endingIndex = Node.parse("`#7`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        // act/assert
        Assertions.assertThatThrownBy(() -> function.transformFields(list, document, new FunctionLibrary()));
    }

    @Test
    public void givenStartingAndEndingIndex_whenTransformMetadata_thenSubstring() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#0`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> endingIndex = Node.parse("`#3`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hel");
    }

    @Test
    public void givenStartingAndEndingIndexNotAtBeginning_whenTransformMetadata_thenSubstring() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#2`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> endingIndex = Node.parse("`#3`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("l");
    }

    @Test
    public void givenStartingAndEndingIndexOfLengthOfString_whenTransformMetadata_thenFullStringReturned() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#0`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> endingIndex = Node.parse("`#5`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void givenStartingAndEndingIndexWhenValueIsNull_whenTransformMetadata_thenNullIsReturned() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#0`");
        Node<?> str = Node.parse("$test");
        Node<?> endingIndex = Node.parse("`#3`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo(null);
    }

    @Test
    public void givenStartingIndexIsLargerThanEndIndex_whenTransformMetadata_thenExceptionIsThrown() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#4`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> endingIndex = Node.parse("`#2`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        // act/assert
        Assertions.assertThatThrownBy(() -> function.transformMetadata(list, documents, new FunctionLibrary()));
    }

    @Test
    public void givenStartingIndexIsNegative_whenTransformMetadata_thenExceptionIsThrown() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#-3`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> endingIndex = Node.parse("`#2`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        // act/assert
        Assertions.assertThatThrownBy(() -> function.transformMetadata(list, documents, new FunctionLibrary()));
    }

    @Test
    public void givenEndingIndexIsPastEndOfString_whenTransformMetadata_thenExceptionIsThrown() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> startingIndex = Node.parse("`#2`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> endingIndex = Node.parse("`#7`");
        List<Node<?>> list = new ArrayList<>();
        list.add(startingIndex);
        list.add(str);
        list.add(endingIndex);
        // act/assert
        Assertions.assertThatThrownBy(() -> function.transformMetadata(list, documents, new FunctionLibrary()));
    }

}
