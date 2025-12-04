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

@SpringJUnitConfig()
public class PadRightTest {

    private final RightPad function = new RightPad();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    @Test
    public void givenPositiveNumberAndStringParameters_whenFieldTransformed_thenAppendChars() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#7`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        list.add(chr);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello--");
    }

    @Test
    public void givenZeroAndStringParameters_whenFieldTransformed_thenAppendNothing() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#0`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        list.add(chr);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void givenNegativeNumberAndStringParameters_whenFieldTransformed_thenThrowException() throws DSLParseException {
        //assemble
        Node<?> number = Node.parse("`#-3`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        list.add(chr);

        //act
        try {
            Assertions.assertThat(function.transformFields(list, document, new FunctionLibrary())).isEqualTo("Hello");
        } catch (Throwable e) {
            Assertions.assertThat(e).isInstanceOf(Exception.class);
        }
    }

    @Test
    public void givenPositiveNumberAndNumberParameters_whenFieldTransformed_thenAppendChars() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#7`");
        Node<?> str = Node.parse("`#123`");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        list.add(chr);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123----");
    }

    @Test
    public void givenZeroAndNumberParameters_whenFieldTransformed_thenAppendNothing() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#0`");
        Node<?> str = Node.parse("`#123`");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        list.add(chr);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123");
    }

    @Test
    public void givenNegativeNumberAndNumberParameters_whenFieldTransformed_thenThrowException() throws DSLParseException {
        //assemble
        Node<?> number = Node.parse("`#-1`");
        Node<?> str = Node.parse("`#123`");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        list.add(chr);

        //act
        try {
            Assertions.assertThat(function.transformFields(list, document, new FunctionLibrary())).isEqualTo("123");
        } catch (Throwable e) {
            Assertions.assertThat(e).isInstanceOf(Exception.class);
        }
    }

    @Test
    public void givenPositiveNumberAndStringParameters_whenMetaDataTransformed_thenAppendChars() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#7`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        list.add(chr);

        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello--");
    }

    @Test
    public void givenZeroAndStringParameters_whenMetaDataTransformed_thenAppendNothing() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#0`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        list.add(chr);

        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void givenNegativeNumberAndStringParameters_whenMetaDataTransformed_thenThrowError() throws DSLParseException {
        //assemble
        Node<?> number = Node.parse("`#-3`");
        Node<?> str = Node.parse("`Hello`");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        list.add(chr);

        //act
        try {
            Assertions.assertThat(function.transformMetadata(list, documents, new FunctionLibrary())).isEqualTo("Hello");
        } catch (Throwable e) {
            Assertions.assertThat(e).isInstanceOf(Exception.class);
        }
    }

    @Test
    public void givenPositiveNumberAndNumberParameters_whenMetaDataTransformed_thenAppendChars() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#7`");
        Node<?> str = Node.parse("`#123`");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        list.add(chr);

        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123----");
    }

    @Test
    public void givenZeroAndNumberParameters_whenMetaDataTransformed_thenAppendNothing() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> number = Node.parse("`#0`");
        Node<?> str = Node.parse("`#123`");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        list.add(chr);

        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("123");
    }

    @Test
    public void givenNegativeNumberAndNumberParameters_whenMetaDataTransformed_thenThrowException() throws DSLParseException {
        //assemble
        Node<?> number = Node.parse("`#-1`");
        Node<?> str = Node.parse("`#123`");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();
        list.add(number);
        list.add(str);
        list.add(chr);

        //act
        try {
            Assertions.assertThat(function.transformMetadata(list, documents, new FunctionLibrary())).isEqualTo("123");
        } catch (Throwable e) {
            Assertions.assertThat(e).isInstanceOf(Exception.class);
        }
    }

    @Test
    public void givenANullString_whenTransformFields_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#9`");
        Node<?> str = Node.parse("$test2");
        Node<?> chr = Node.parse("`-`");

        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        list.add(chr);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenANullString_whenTransformMetadata_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#9`");
        Node<?> str = Node.parse("$test2");
        Node<?> chr = Node.parse("`-`");
        List<Node<?>> list = new ArrayList<>();

        list.add(numberOfCharacters);
        list.add(str);
        list.add(chr);

        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenNoPadStringParameter_whenTransformFields_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#9`");
        Node<?> str = Node.parse("`test`");

        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenNullStringParameter_whenTransformFields_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#9`");
        Node<?> str = Node.parse("`test`");
        Node<?> chr = Node.parse("$1");

        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        list.add(chr);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenNoPadStringParameter_whenTransformMetadata_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#9`");
        Node<?> str = Node.parse("`test`");

        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);

        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenNullStringParameter_whenTransformMetadata_thenReturnNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> numberOfCharacters = Node.parse("`#9`");
        Node<?> str = Node.parse("`test`");
        Node<?> chr = Node.parse("$1");

        List<Node<?>> list = new ArrayList<>();
        list.add(numberOfCharacters);
        list.add(str);
        list.add(chr);

        //act
        String result = function.transformMetadata(list, documents, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

}
