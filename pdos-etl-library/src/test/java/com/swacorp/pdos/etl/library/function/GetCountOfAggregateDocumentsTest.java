package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.TestUtils;
import com.swacorp.pdos.etl.library.document.AggregatedDocument;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

class GetCountOfAggregateDocumentsTest {
    private List<Document> aggregatedDocuments;

    private List<Document> nonAggregatedDocuments;

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final GetCountOfAggregatedDocuments function = new GetCountOfAggregatedDocuments();

    @BeforeEach
    public void setup() throws IOException {
        nonAggregatedDocuments = TestUtils.createInputDocuments();

        List<List<String>> fields = new ArrayList<>();
        fields.add(List.of("$.worker.additionalPositionData[0].positionTimeTypes[0]"));
        List<String> items = new ArrayList<>();
        items.add(TestUtils.buildStringFromFile("workers/worker6.json"));
        items.add(TestUtils.buildStringFromFile("workers/worker7.json"));
        items.add(TestUtils.buildStringFromFile("workers/worker8.json"));
        items.add(TestUtils.buildStringFromFile("workers/worker9.json"));

        aggregatedDocuments = AggregatedDocument.getAggregatedDocuments(fields, items);
    }

    @Test
    void givenGetNumberOfDocuments_whenMetadataTransformed_thenDSLTransformExceptionThrown() {
        List<Node<?>> parameters = new ArrayList<>();
        Assertions.assertThatThrownBy(() ->
                function.transformMetadata(parameters, aggregatedDocuments, functionLibrary))
                .isInstanceOf(DSLTransformException.class);
    }

    @Test
    void givenGetNumberOfDocuments_whenFieldTransformedForAggregateDocuments_thenCountReturned()
            throws DSLTransformException {
        List<Node<?>> parameters = new ArrayList<>();
        Integer result = function.transformFields(parameters, aggregatedDocuments.get(0), functionLibrary);
        Assertions.assertThat(result).isEqualTo(2);
    }

    @Test
    void givenGetNumberOfDocuments_whenFieldTransformedForNonAggregateDocuments_thenDSLTransformExceptionThrown() {
        List<Node<?>> parameters = new ArrayList<>();
        Assertions.assertThatThrownBy(() ->
                function.transformFields(parameters, nonAggregatedDocuments.get(0), functionLibrary))
                .isInstanceOf(DSLTransformException.class);
    }
}
