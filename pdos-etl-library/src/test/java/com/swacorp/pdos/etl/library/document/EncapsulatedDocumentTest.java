package com.swacorp.pdos.etl.library.document;

import com.swacorp.pdos.etl.library.TestUtils;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class EncapsulatedDocumentTest {

    private String document1;

    private String document2;

    private String document3;

    @BeforeEach
    public void setup() throws IOException {
        document1 = TestUtils.buildStringFromFile("workers/worker7.json");
        document2 = TestUtils.buildStringFromFile("workers/worker6.json");
        document3 = TestUtils.buildStringFromFile("workers/worker10.json");
    }

    @Test
    public void givenSetOfEncapsulatedDocumentsInString_whenParsed_thenListOfEncapsulatedDocumentsReturned() {
        List<String> items = new ArrayList<>();
        items.add(document1);

        List<Document> result = EncapsulatedDocument.getEncapsulatedItems(items, "$.transactionLogData.transactionLogEntries[*].businessProcessEventData");

        Assertions.assertThat(result).hasSize(2);
    }

    @Test
    public void givenIncorrectEncapsulatedPathForEncapsulatedDocuments_whenParsed_thenOnlyOneDocumentReturned() {
        List<String> items = new ArrayList<>();
        items.add(document1);

        List<Document> result = EncapsulatedDocument.getEncapsulatedItems(items, "$.worker.transactionLogEntries[*].businessProcessEventData");

        Assertions.assertThat(result).hasSize(1);
    }

    @Test
    public void givenMissingEncapsulatedDocumentInString_whenParsed_thenSingleEncapsulatedDocumentReturned() {
        List<String> items = new ArrayList<>();
        items.add(document2);

        List<Document> result = EncapsulatedDocument.getEncapsulatedItems(items, "$.transactionLogData.transactionLogEntries[*].businessProcessEventData");

        Assertions.assertThat(result).hasSize(1);
    }

    @Test
    public void givenPathToEncapsulatedFieldInEncapsulatedDocument_whenRead_thenFieldReturned() throws DSLTransformException {
        List<String> items = new ArrayList<>();
        items.add(document1);
        List<Document> documents = EncapsulatedDocument.getEncapsulatedItems(items, "$.transactionLogData.transactionLogEntries[*].businessProcessEventData");

        String name1 = documents.get(0).read("$.transactionLogData.transactionLogEntries[*].businessProcessEventData.businessProcessName");
        String name2 = documents.get(1).read("$.transactionLogData.transactionLogEntries[*].businessProcessEventData.businessProcessName");

        Assertions.assertThat(name1).isEqualTo("Request Compensation Change");
        Assertions.assertThat(name2).isEqualTo("Dependent Event");
    }

    @Test
    public void givenPathToNonEncapsulatedFieldInEncapsulatedDocument_whenRead_thenFieldReturned() throws DSLTransformException {
        List<String> items = new ArrayList<>();
        items.add(document1);
        List<Document> documents = EncapsulatedDocument.getEncapsulatedItems(items, "$.transactionLogData.transactionLogEntries[*].businessProcessEventData");

        String empId1 = documents.get(0).read("$.worker.personnelNumber");
        String empId2 = documents.get(1).read("$.worker.personnelNumber");

        Assertions.assertThat(empId1).isEqualTo("1000000");
        Assertions.assertThat(empId2).isEqualTo("1000000");
    }

    @Test
    public void givenPathToEncapsulatedFieldWithNoEncapsulatedItems_whenRead_thenNullReturned() throws DSLTransformException {
        List<String> items = new ArrayList<>();
        items.add(document2);
        List<Document> documents = EncapsulatedDocument.getEncapsulatedItems(items, "$.transactionLogData.transactionLogEntries[*].businessProcessEventData");

        String name1 = documents.get(0).read("$.transactionLogData.transactionLogEntries[*].businessProcessEventData.businessProcessName");

        Assertions.assertThat(name1).isNull();
    }

    @Test
    public void givenPathToNestedArrayOfStringsInEncapsulatedDocument_whenRead_thenFieldReturned() throws DSLTransformException {
        List<String> items = new ArrayList<>();
        items.add(document3);
        List<Document> documents = EncapsulatedDocument.getEncapsulatedItems(items, "$.sourceSystemAttributes.relatedPersons[*]");

        String personType1 = documents.get(0).read("$.sourceSystemAttributes.relatedPersons[*].relatedPersonTypes[0]");
        String personType2 = documents.get(1).read("$.sourceSystemAttributes.relatedPersons[*].relatedPersonTypes[0]");
        String personType3 = documents.get(2).read("$.sourceSystemAttributes.relatedPersons[*].relatedPersonTypes[1]");

        Assertions.assertThat(personType1).isEqualTo("Dependent");
        Assertions.assertThat(personType2).isEqualTo("Spouse");
        Assertions.assertThat(personType3).isEqualTo("Emergency Contact");
    }

    @Test
    public void givenPathToNestedArrayOfMapsInEncapsulatedDocument_whenRead_thenFieldReturned() throws DSLTransformException {
        List<String> items = new ArrayList<>();
        items.add(document3);
        List<Document> documents = EncapsulatedDocument.getEncapsulatedItems(items, "$.sourceSystemAttributes.relatedPersons[*]");

        String personName1 = documents.get(0).read("$.sourceSystemAttributes.relatedPersons[*].nameDatas[1].formattedName");
        String personName2 = documents.get(1).read("$.sourceSystemAttributes.relatedPersons[*].nameDatas[0].formattedName");
        String personName3 = documents.get(2).read("$.sourceSystemAttributes.relatedPersons[*].nameDatas[0].formattedName");

        Assertions.assertThat(personName1).isEqualTo("Mock Guy");
        Assertions.assertThat(personName2).isEqualTo("Jane Doe");
        Assertions.assertThat(personName3).isEqualTo("May Love");
    }

    @Test
    public void givenPathToNestedArrayWithoutEnoughValues_whenRead_thenNullReturned() throws DSLTransformException {
        List<String> items = new ArrayList<>();
        items.add(document1);
        List<Document> documents = EncapsulatedDocument.getEncapsulatedItems(items, "$.sourceSystemAttributes.relatedPersons[*]");

        Assertions.assertThatThrownBy(() -> {
            documents.get(0).read("$.sourceSystemAttributes.relatedPersons[*].relatedPersonTypes[1]");
        }).isInstanceOf(DSLTransformException.class).hasMessageContaining("Need at least 2 values in nested array for transformation");
    }

    @Test
    public void givenPathToNestedArrayOfMapsWithLongerPath_whenRead_thenFieldReturned() throws DSLTransformException {
        List<String> items = new ArrayList<>();
        items.add(document3);
        List<Document> documents = EncapsulatedDocument.getEncapsulatedItems(items, "$.worker.additionalPositionData[*]");

        String payRateType = documents.get(0).read("$.worker.additionalPositionData[*].jobProfileData.payRateDatas[0].payRateType");

        Assertions.assertThat(payRateType).isEqualTo("Hourly");
    }
}
