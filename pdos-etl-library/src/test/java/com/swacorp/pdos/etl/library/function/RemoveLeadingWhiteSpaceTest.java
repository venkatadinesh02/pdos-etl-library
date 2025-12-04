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

public class RemoveLeadingWhiteSpaceTest {
    private final RemoveLeadingWhiteSpace function = new RemoveLeadingWhiteSpace();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenLeadingWhiteSpaceString_whenTransformFields_thenRemoveWhiteSpace() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`     Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void givenNoLeadingWhiteSpaceString_whenTransformFields_thenRemoveWhiteSpace() throws DSLParseException, DSLTransformException {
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
    public void givenLeadingWhiteSpaceString_whenTransformMetaData_thenRemoveWhiteSpace() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`     Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void givenNoLeadingWhiteSpaceString_whenTransformMetaData_thenRemoveWhiteSpace() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> str = Node.parse("`Hello`");
        List<Node<?>> list = new ArrayList<>();
        list.add(str);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello");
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
