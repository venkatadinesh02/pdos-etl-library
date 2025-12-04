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

public class ReplaceRegexTest {
    private final ReplaceRegex function = new ReplaceRegex();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenAcceptableInput_whenTransformFields_thenReplaceRegex() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> input = Node.parse("`I am a sentence`");
        Node<?> regex = Node.parse("`[^a-zA-Z]`");
        Node<?> replacement = Node.parse("`_`");
        List<Node<?>> list = new ArrayList<>();
        list.add(input);
        list.add(regex);
        list.add(replacement);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("I_am_a_sentence");
    }

    @Test
    public void givenAcceptableInput_whenTransformMetaData_thenReplaceRegex() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> input = Node.parse("`I am a sentence`");
        Node<?> regex = Node.parse("`[^a-zA-Z]`");
        Node<?> replacement = Node.parse("`_`");
        List<Node<?>> list = new ArrayList<>();
        list.add(input);
        list.add(regex);
        list.add(replacement);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("I_am_a_sentence");
    }

    @Test
    public void givenNullRegex_whenTransformFields_thenReplaceRegex() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> input = Node.parse("`I am a sentence`");
        Node<?> regex = Node.parse("");
        Node<?> replacement = Node.parse("`_`");
        List<Node<?>> list = new ArrayList<>();
        list.add(input);
        list.add(regex);
        list.add(replacement);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("");
    }

    @Test
    public void givenNullRegex_whenTransformMetaData_thenReplaceRegex() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> input = Node.parse("`I am a sentence`");
        Node<?> regex = Node.parse("");
        Node<?> replacement = Node.parse("`_`");
        List<Node<?>> list = new ArrayList<>();
        list.add(input);
        list.add(regex);
        list.add(replacement);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("");
    }

    @Test
    public void givenNoMatchInput_whenTransformFields_thenReturnInput() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> input = Node.parse("`I am a sentence`");
        Node<?> regex = Node.parse("`[0-9]`");
        Node<?> replacement = Node.parse("`_`");
        List<Node<?>> list = new ArrayList<>();
        list.add(input);
        list.add(regex);
        list.add(replacement);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //act/assert
        Assertions.assertThat(result).isEqualTo("I am a sentence");
    }

    @Test
    public void givenNoMatchInput_whenTransformMetaData_thenReturnInput() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> input = Node.parse("`I am a sentence`");
        Node<?> regex = Node.parse("`[0-9]`");
        Node<?> replacement = Node.parse("`_`");
        List<Node<?>> list = new ArrayList<>();
        list.add(input);
        list.add(regex);
        list.add(replacement);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //act/assert
        Assertions.assertThat(result).isEqualTo("I am a sentence");
    }

    @Test
    public void givenNoReplacement_whenTransformFields_thenReplaceRegex() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> input = Node.parse("`I am a sentence`");
        Node<?> regex = Node.parse("`[^a-zA-Z]`");
        Node<?> replacement = Node.parse("");
        List<Node<?>> list = new ArrayList<>();
        list.add(input);
        list.add(regex);
        list.add(replacement);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //act/assert
        Assertions.assertThat(result).isEqualTo("Iamasentence");
    }

    @Test
    public void givenNoReplacement_whenTransformMetaData_thenReplaceRegex() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> input = Node.parse("`I am a sentence`");
        Node<?> regex = Node.parse("`[^a-zA-Z]`");
        Node<?> replacement = Node.parse("");
        List<Node<?>> list = new ArrayList<>();
        list.add(input);
        list.add(regex);
        list.add(replacement);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //act/assert
        Assertions.assertThat(result).isEqualTo("Iamasentence");
    }
}
