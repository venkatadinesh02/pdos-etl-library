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

public class IfNotRegexStringReturnEmptyStringTest {
    private final IfNotRegexStringReturnEmptyString function = new IfNotRegexStringReturnEmptyString();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenAcceptableInput_whenTransformFields_thenRegexString() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> regex = Node.parse("`[789]{1}\\d{4}`");
        Node<?> input = Node.parse("`testthisout75206diditwork?`");
        List<Node<?>> list = new ArrayList<>();
        list.add(regex);
        list.add(input);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("75206");
    }

    @Test
    public void givenAcceptableInput_whenTransformMetaData_thenRegexString() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> regex = Node.parse("`[789]{1}\\d{4}`");
        Node<?> input = Node.parse("`testthisout75206diditwork?`");
        List<Node<?>> list = new ArrayList<>();
        list.add(regex);
        list.add(input);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("75206");
    }

    @Test
    public void givenNullRegex_whenTransformFields_thenRegexString() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> regex = Node.parse("");
        Node<?> input = Node.parse("`willreturnnull`");
        List<Node<?>> list = new ArrayList<>();
        list.add(regex);
        list.add(input);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("");
    }

    @Test
    public void givenNullRegex_whenTransformMetaData_thenRegexString() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> regex = Node.parse("");
        Node<?> input = Node.parse("`willreturnnull`");
        List<Node<?>> list = new ArrayList<>();
        list.add(regex);
        list.add(input);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("");
    }

    @Test
    public void givenNoMatchInput_whenTransformFields_thenEmptyStringIsReturned() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> regex = Node.parse("`[789]{1}\\d{4}`");
        Node<?> input = Node.parse("`thisisgonnathrow`");
        List<Node<?>> list = new ArrayList<>();
        list.add(regex);
        list.add(input);
        //act/assert
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        Assertions.assertThat(result).isEqualTo("");
    }

    @Test
    public void givenNoMatchInput_whenTransformMetaData_thenEmptyStringIsReturned() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> regex = Node.parse("`[789]{1}\\d{4}`");
        Node<?> input = Node.parse("`thisisgonnathrow`");
        List<Node<?>> list = new ArrayList<>();
        list.add(regex);
        list.add(input);
        //act/assert
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        Assertions.assertThat(result).isEqualTo("");
    }

    @Test
    public void givenNullInput_whenTransformFields_thenNullIsReturned() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> regex = Node.parse("`thisisgonnathrow`");
        Node<?> input = Node.parse("");
        List<Node<?>> list = new ArrayList<>();
        list.add(regex);
        list.add(input);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo(null);
    }

    @Test
    public void givenNullInput_whenTransformMetaData_thenNullReturned() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> regex = Node.parse("`thisisgonnathrow`");
        Node<?> input = Node.parse("");
        List<Node<?>> list = new ArrayList<>();
        list.add(regex);
        list.add(input);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo(null);
    }
}
