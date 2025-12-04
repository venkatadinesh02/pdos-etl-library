package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.TestUtils;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GetNumberOfDocumentsTest {

    private List<Document> documentContexts;

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final GetNumberOfDocuments function = new GetNumberOfDocuments();

    @BeforeEach
    public void setup() throws IOException {
        documentContexts = TestUtils.createInputDocuments();
    }

    @Test
    public void givenGetNumberOfDocuments_whenFieldTransformed_thenDSLTransformExceptionThrown() {
        List<Node<?>> parameters = new ArrayList<>();
        Assertions.assertThatThrownBy(() -> function.transformFields(parameters, documentContexts.get(0), functionLibrary)).isInstanceOf(DSLTransformException.class);
    }

    @Test
    public void givenGetNumberOfDocuments_whenMetaDataTransformed_thenCountReturned() {
        List<Node<?>> parameters = new ArrayList<>();
        Integer result = function.transformMetadata(parameters, documentContexts, functionLibrary);
        Assertions.assertThat(result).isEqualTo(4);
    }
}
