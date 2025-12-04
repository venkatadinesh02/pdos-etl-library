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

public class ConvertRegionNameTest {
    private List<Document> documentContexts;

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final ConvertRegionName function = new ConvertRegionName();

    @BeforeEach
    public void setup() throws IOException {
        documentContexts = TestUtils.createInputDocuments();
    }

    //Transform Fields Tests
    @Test
    public void givenValidRegionName_whenTransformFields_thenConvertRegionName() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> region = Node.parse("`Texas`");
        List<Node<?>> list = new ArrayList<>();
        list.add(region);

        // act
        String result = function.transformFields(list, documentContexts.get(3), functionLibrary);

        // assert
        Assertions.assertThat(result).isEqualTo("TX");
    }

    @Test
    public void givenValidRegionNameCode_whenTransformFields_thenConvertRegionName() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> region = Node.parse("`AL`");
        List<Node<?>> list = new ArrayList<>();
        list.add(region);

        // act
        String result = function.transformFields(list, documentContexts.get(3), functionLibrary);

        // assert
        Assertions.assertThat(result).isEqualTo("Alabama");
    }

    @Test
    public void givenValidRegionNamePath_whenTransformFields_thenConvertRegionName() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> region = Node.parse("$address.region");
        List<Node<?>> list = new ArrayList<>();
        list.add(region);

        // act
        String result = function.transformFields(list, documentContexts.get(2), functionLibrary);

        // assert
        Assertions.assertThat(result).isEqualTo("FL");
    }

    @Test
    public void givenInvalidRegionNameCode_whenTransformFields_thenNotFoundReturned() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> region = Node.parse("`ON`"); //Ontario
        List<Node<?>> list = new ArrayList<>();
        list.add(region);

        // act
        String result = function.transformFields(list, documentContexts.get(3), functionLibrary);

        // assert
        Assertions.assertThat(result).isEqualTo(ConvertRegionName.NOT_FOUND_SCENARIO);
    }

    @Test
    public void givenNullValue_whenTransformFields_thenNotFoundReturned() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> region = Node.parse("");
        List<Node<?>> list = new ArrayList<>();
        list.add(region);

        // act
        String result = function.transformFields(list, documentContexts.get(3), functionLibrary);

        //assert
        Assertions.assertThat(result).isEqualTo(ConvertRegionName.NOT_FOUND_SCENARIO);
    }

    @Test
    public void givenInvalidRegionName_whenTransformFields_thenThrowDSLParseException() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> region = Node.parse("`ZZZZZ`");
        List<Node<?>> list = new ArrayList<>();
        list.add(region);

        // act
        String result = function.transformFields(list, documentContexts.get(3), functionLibrary);

        //assert
        Assertions.assertThat(result).isEqualTo(ConvertRegionName.NOT_FOUND_SCENARIO);
    }

    //Transform Meta Data Tests
    @Test
    public void givenInvalidRegionName_whenTransformMetaData_thenNotFoundReturn() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> region = Node.parse("`ZZZZZ`");
        List<Node<?>> list = new ArrayList<>();
        list.add(region);

        // act
        String result = function.transformMetadata(list, documentContexts, functionLibrary);

        //assert
        Assertions.assertThat(result).isEqualTo(ConvertRegionName.NOT_FOUND_SCENARIO);
    }

    @Test
    public void givenNullValue_whenTransformMetaData_thenNotFoundReturn() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> region = Node.parse("");
        List<Node<?>> list = new ArrayList<>();
        list.add(region);

        // act
        String result = function.transformMetadata(list, documentContexts, functionLibrary);

        //assert
        Assertions.assertThat(result).isEqualTo(ConvertRegionName.NOT_FOUND_SCENARIO);
    }

    @Test
    public void givenInvalidRegionCode_whenTransformMetaData_thenNotFoundReturn() throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> region = Node.parse("`ON`");
        List<Node<?>> list = new ArrayList<>();
        list.add(region);

        // act
        String result = function.transformMetadata(list, documentContexts, functionLibrary);

        //assert
        Assertions.assertThat(result).isEqualTo(ConvertRegionName.NOT_FOUND_SCENARIO);
    }

}
