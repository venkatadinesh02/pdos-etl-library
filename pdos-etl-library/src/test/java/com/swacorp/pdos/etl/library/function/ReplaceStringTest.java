package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.TestUtils;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ReplaceStringTest {
    private List<Document> documentContexts;

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final ReplaceString function = new ReplaceString();

    @BeforeEach
    public void setup() throws IOException {
        documentContexts = TestUtils.createInputDocuments();
    }

    @Test
    public void giveReplaceStringWithChar_whenFieldTransformed_thenStringReplaced() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`_`"));
        parameters.add(Node.parse("`This_is_a_word`"));
        parameters.add(Node.parse("` `"));
        Object result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo("This is a word");
    }

    @Test
    public void giveReplaceStringWithString_whenFieldTransformed_thenStringReplaced() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`This`"));
        parameters.add(Node.parse("`This_is_a_word_This_and_this`"));
        parameters.add(Node.parse("`re`"));
        Object result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo("re_is_a_word_re_and_this");
    }

    @Test
    public void giveReplaceStringInDocWithString_whenFieldTransformed_thenStringReplaced() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`California`"));
        parameters.add(Node.parse("$address.region"));
        parameters.add(Node.parse("`CA`"));
        Object result = function.transformFields(parameters, documentContexts.get(3), functionLibrary);
        Assertions.assertThat(result).isEqualTo("CA");
    }

    @Test
    public void giveReplaceStringWithBlank_whenFieldTransformed_thenStringReplacedAndJoined() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`_`"));
        parameters.add(Node.parse("`This_is_a_word`"));
        parameters.add(Node.parse("``"));
        Object result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo("Thisisaword");
    }

    @Test
    public void giveReplaceStringWithNull_whenFieldTransformed_thenNullReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`_`"));
        parameters.add(Node.parse("$Job.workingcity"));
        parameters.add(Node.parse("`second`"));
        Object result = function.transformFields(parameters, documentContexts.get(3), functionLibrary);
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void giveReplaceStringSearchIsNull_whenFieldTransformed_thenNothingIsChanged() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("``"));
        parameters.add(Node.parse("`This_is_a_word`"));
        parameters.add(Node.parse("`_`"));
        Object result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo("This_is_a_word");
    }

    @Test
    public void giveReplaceStringWithChar_whenMetaDataTransformed_thenStringReplaced() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`_`"));
        parameters.add(Node.parse("`This_is_a_word`"));
        parameters.add(Node.parse("` `"));
        Object result = function.transformMetadata(parameters, documentContexts, functionLibrary);
        Assertions.assertThat(result).isEqualTo("This is a word");
    }

    @Test
    public void giveReplaceStringWithNull_whenMetaDataTransformed_thenNullReturned() throws DSLParseException, DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`_`"));
        parameters.add(Node.parse("$Job.workingcity"));
        parameters.add(Node.parse("`second`"));
        Object result = function.transformMetadata(parameters, documentContexts, functionLibrary);
        Assertions.assertThat(result).isNull();
    }
}
