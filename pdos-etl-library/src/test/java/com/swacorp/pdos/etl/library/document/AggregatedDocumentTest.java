package com.swacorp.pdos.etl.library.document;

import com.swacorp.pdos.etl.library.TestUtils;
import com.swacorp.pdos.etl.library.exception.DSLParseRuntimeException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

class AggregatedDocumentTest {

    private String workerDoc1;
    private String workerDoc2;
    private String workerDoc3;
    private String workerDoc4;
    private String workerDoc5;
    private String workerDoc6;
    private String orgDoc1;
    private String contractorDoc1;

    @BeforeEach
    public void setup() throws IOException {
        workerDoc1 = TestUtils.buildStringFromFile("workers/worker6.json");
        workerDoc2 = TestUtils.buildStringFromFile("workers/worker7.json");
        workerDoc3 = TestUtils.buildStringFromFile("workers/worker8.json");
        workerDoc4 = TestUtils.buildStringFromFile("workers/worker9.json");
        workerDoc5 = TestUtils.buildStringFromFile("workers/worker6.json");
        workerDoc6 = TestUtils.buildStringFromFile("workers/worker7.json");
        orgDoc1 = TestUtils.buildStringFromFile("orgs/org2.json");
        contractorDoc1 = TestUtils.buildStringFromFile("contractors/contractor1.json");
    }

    @Test
    void givenOneFieldToAggregateOn_whenParsedIntoAggregatedDocument_thenAggregatedDocumentsReturned() {
        List<String> items = new ArrayList<>();
        items.add(workerDoc1);
        items.add(workerDoc2);
        items.add(workerDoc3);
        items.add(workerDoc4);

        List<List<String>> fieldSets = new ArrayList<>();
        fieldSets.add(List.of("$.worker.additionalPositionData[0].positionTimeTypes[0]"));

        List<Document> documents = AggregatedDocument.getAggregatedDocuments(fieldSets, items);

        Assertions.assertThat(documents).hasSize(2);
        Assertions.assertThat(((AggregatedDocument) documents.get(0)).getCountOfDocumentsAggregated()).isEqualTo(2);
        Assertions.assertThat(((AggregatedDocument) documents.get(1)).getCountOfDocumentsAggregated()).isEqualTo(2);
    }

    @Test
    void givenMultipleFieldsToAggregateOn_whenParsedIntoAggregatedDocument_thenAggregatedDocumentsReturned() {
        List<String> items = new ArrayList<>();
        items.add(workerDoc1);
        items.add(workerDoc2);
        items.add(workerDoc3);
        items.add(workerDoc4);

        List<List<String>> fieldSets = new ArrayList<>();
        fieldSets.add(List.of("$.worker.additionalPositionData[0].positionTimeTypes[0]"));
        fieldSets.add(List.of("$.worker.positionTitle"));

        List<Document> documents = AggregatedDocument.getAggregatedDocuments(fieldSets, items);

        Assertions.assertThat(documents).hasSize(3);
    }

    @Test
    void givenOneFieldToAggregateOn_whenReadingValidVariableFromDocument_thenProperValuesReturned() {
        List<String> items = new ArrayList<>();
        items.add(workerDoc1);
        items.add(workerDoc2);
        items.add(workerDoc3);
        items.add(workerDoc4);

        List<List<String>> fieldSets = new ArrayList<>();
        fieldSets.add(List.of("$.worker.additionalPositionData[0].positionTimeTypes[0]"));

        List<Document> documents = AggregatedDocument.getAggregatedDocuments(fieldSets, items);

        List<Object> variables =
                getVariablesFromDocuments(documents, "$.worker.additionalPositionData[0].positionTimeTypes[0]");
        Assertions.assertThat(variables).contains("Full_time", "Part_time");
    }

    @Test
    void givenMultipleFieldsToAggregateOn_whenReadingValidVariableFromDocument_thenProperValuesReturned() {
        List<String> items = new ArrayList<>();
        items.add(workerDoc1);
        items.add(workerDoc2);
        items.add(workerDoc3);
        items.add(workerDoc4);

        List<List<String>> fieldSets = new ArrayList<>();
        fieldSets.add(List.of("$.worker.additionalPositionData[0].positionTimeTypes[0]"));
        fieldSets.add(List.of("$.worker.positionTitle"));

        List<Document> documents = AggregatedDocument.getAggregatedDocuments(fieldSets, items);

        List<Object> timeVariables =
                getVariablesFromDocuments(documents, "$.worker.additionalPositionData[0].positionTimeTypes[0]");

        List<Object> positionTitleVariables = getVariablesFromDocuments(documents, "$.worker.positionTitle");
        Assertions.assertThat(timeVariables).contains("Full_time", "Part_time");
        Assertions.assertThat(positionTitleVariables)
                .contains("Workforce Optimization Analyst", "Nuclear Safety Inspector", "Nasa Safety Inspector");
    }

    @Test
    void givenOneFieldToAggregateOn_whenReadingInvalidVariableFromDocument_thenExceptionThrown() {
        List<String> items = new ArrayList<>();
        items.add(workerDoc1);
        items.add(workerDoc2);
        items.add(workerDoc3);
        items.add(workerDoc4);

        List<List<String>> fieldSets = new ArrayList<>();
        fieldSets.add(List.of("$.worker.additionalPositionData[0].positionTimeTypes[0]"));

        List<Document> documents = AggregatedDocument.getAggregatedDocuments(fieldSets, items);

        Assertions.assertThatThrownBy(() ->
                documents.get(0).read("$.worker"))
                .isInstanceOf(DSLTransformException.class);
    }

    @Test
    void givenMultipleSetOfAggregateDocuments_whenParsedIntoAggregatedDocuments_thenMatchingDocumentsCombined() {
        List<String> firstSet = new ArrayList<>();
        firstSet.add(workerDoc2);
        firstSet.add(workerDoc3);
        firstSet.add(workerDoc4);

        List<String> secondSet = new ArrayList<>();
        secondSet.add(workerDoc1);
        secondSet.add(workerDoc5);
        secondSet.add(workerDoc6);

        List<List<String>> fieldSets = new ArrayList<>();
        fieldSets.add(List.of("$.worker.additionalPositionData[0].positionTimeTypes[0]"));
        fieldSets.add(List.of("$.worker.positionTitle"));

        List<Document> documents = AggregatedDocument.getAggregatedDocuments(fieldSets, firstSet);
        Assertions.assertThat(documents).hasSize(2);

        documents = AggregatedDocument.getAggregatedDocuments(fieldSets, secondSet, documents);

        Assertions.assertThat(documents).hasSize(3);
        Assertions.assertThat(((AggregatedDocument) documents.get(0)).getCountOfDocumentsAggregated()).isEqualTo(2);
        Assertions.assertThat(((AggregatedDocument) documents.get(1)).getCountOfDocumentsAggregated()).isEqualTo(2);
        Assertions.assertThat(((AggregatedDocument) documents.get(2)).getCountOfDocumentsAggregated()).isEqualTo(2);
    }

    @Test
    void givenOneFieldSetWithMultipleFieldsToAggregateOn_whenReadingValidVariablesFromDocsOfDifferentTypes_thenAggregateDocumentsReturned() {
        List<String> items = new ArrayList<>();
        items.add(contractorDoc1);
        items.add(orgDoc1);

        // When multiple fields are present in a fieldSet to be aggregated on, they are treated as a single aggregation.
        // In this case, the first path is valid for Org data while the 2nd is valid for Contractor data. This allows us
        // to aggregate data with different formats. For compatibility with subsequent transformation, the first path in
        // a fieldSet is used
        List<List<String>> fieldSets = new ArrayList<>();
        fieldSets.add(List.of("$.primaryBusinessSiteReference", "$.worker.workLocationCodeDescription"));

        List<Document> documents = AggregatedDocument.getAggregatedDocuments(fieldSets, items);

        List<Object> locationVariables =
                getVariablesFromDocuments(documents, "$.primaryBusinessSiteReference");

        Assertions.assertThat(locationVariables).contains("HDQ", "AMA");
    }

    @Test
    void givenInvalidAggregateOnFieldSet_whenGettingAggregatedDocuments_thenDSLParseRuntimeExceptionThrown() {
        List<String> items = new ArrayList<>();
        items.add(contractorDoc1);

        List<List<String>> fieldSets = new ArrayList<>();
        fieldSets.add(List.of("Not a valid field"));

        Assertions.assertThatThrownBy(() -> AggregatedDocument.getAggregatedDocuments(fieldSets, items))
                .isInstanceOf(DSLParseRuntimeException.class);
    }

    private List<Object> getVariablesFromDocuments(List<Document> documents, String variablePath) {
        return documents.stream().map(doc -> {
            try {
                return doc.read(variablePath);
            } catch (DSLTransformException e) {
                e.printStackTrace();
                return null;
            }
        }).collect(Collectors.toList());
    }
}
