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

public class GetBusinessProcessReasonTest {
    private final GetBusinessProcessReason function = new GetBusinessProcessReason();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenNullName_whenTransformFields_thenGetNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> name = Node.parse("``");
        Node<?> category = Node.parse("`category`");
        Node<?> text = Node.parse("`text`");
        List<Node<?>> list = new ArrayList<>();
        list.add(name);
        list.add(category);
        list.add(text);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenBusinessProcessNameNotCaptured_whenTransformFields_thenThrowException() throws DSLParseException {
        //assemble
        Node<?> name = Node.parse("`test`");
        Node<?> category = Node.parse("`category`");
        Node<?> text = Node.parse("`text`");
        List<Node<?>> list = new ArrayList<>();
        list.add(name);
        list.add(category);
        list.add(text);
        //act
        Assertions.assertThatThrownBy(() -> function.transformMetadata(list, documents, new FunctionLibrary())).isInstanceOf(DSLTransformException.class);
    }

    @Test
    public void givenNullScenario_whenTransformFields_thenGetNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> name = Node.parse("`Onboarding`");
        Node<?> category = Node.parse("`category`");
        Node<?> text = Node.parse("`text`");
        List<Node<?>> list = new ArrayList<>();
        list.add(name);
        list.add(category);
        list.add(text);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenTextScenario_whenTransformFields_thenGetText() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> name = Node.parse("`Request Leave of Absence`");
        Node<?> category = Node.parse("`category`");
        Node<?> text = Node.parse("`text`");
        List<Node<?>> list = new ArrayList<>();
        list.add(name);
        list.add(category);
        list.add(text);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("text");
    }

    @Test
    public void givenRemoveDuplicateScenario_whenTransformFields_thenGetNoDuplicateMessage() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> name = Node.parse("`Change Job`");
        Node<?> category = Node.parse("`category`");
        Node<?> text = Node.parse("`category`");
        List<Node<?>> list = new ArrayList<>();
        list.add(name);
        list.add(category);
        list.add(text);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("category");
    }

    @Test
    public void givenRemoveDuplicateScenarioWithNoDuplicate_whenTransformFields_thenGetCategoryAndText() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> name = Node.parse("`Change Job`");
        Node<?> category = Node.parse("`category`");
        Node<?> text = Node.parse("`text`");
        List<Node<?>> list = new ArrayList<>();
        list.add(name);
        list.add(category);
        list.add(text);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("category > text");
    }

    @Test
    public void givenCombineScenario_whenTransformFields_thenGetCombined() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> name = Node.parse("`Add Retiree Status`");
        Node<?> category = Node.parse("`category`");
        Node<?> text = Node.parse("`text`");
        List<Node<?>> list = new ArrayList<>();
        list.add(name);
        list.add(category);
        list.add(text);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("category > text");
    }

    @Test
    public void givenCombineScenarioWithBlankText_whenTransformFields_thenGetNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> name = Node.parse("`Add Retiree Status`");
        Node<?> category = Node.parse("`category`");
        Node<?> text = Node.parse("``");
        List<Node<?>> list = new ArrayList<>();
        list.add(name);
        list.add(category);
        list.add(text);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenCombineScenarioWithBlankCategory_whenTransformFields_thenGetNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> name = Node.parse("`Add Retiree Status`");
        Node<?> category = Node.parse("``");
        Node<?> text = Node.parse("`text`");
        List<Node<?>> list = new ArrayList<>();
        list.add(name);
        list.add(category);
        list.add(text);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenNullName_whenTransformMetadata_thenGetNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> name = Node.parse("``");
        Node<?> category = Node.parse("`category`");
        Node<?> text = Node.parse("`text`");
        List<Node<?>> list = new ArrayList<>();
        list.add(name);
        list.add(category);
        list.add(text);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenCategoryAndTextScenario_whenTransformMetadata_thenGetText() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> name = Node.parse("`Change Job`");
        Node<?> category = Node.parse("`category`");
        Node<?> text = Node.parse("`text`");
        List<Node<?>> list = new ArrayList<>();
        list.add(name);
        list.add(category);
        list.add(text);
        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("category > text");
    }

}
