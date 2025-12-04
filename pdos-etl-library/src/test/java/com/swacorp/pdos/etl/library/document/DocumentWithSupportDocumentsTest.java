package com.swacorp.pdos.etl.library.document;

import com.swacorp.pdos.etl.library.TestUtils;
import com.swacorp.pdos.etl.library.enumerable.DocumentType;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.model.SupportingDocumentsModel;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DocumentWithSupportDocumentsTest {

    private String bpDocument1;
    private String bpDocument2;
    private String bpDocument3;
    private String workerDocument1;
    private String workerDocument2;
    private String workerDocument3;
    private String workerDocument4;
    private String workerDocument5;
    private String workerDocument6;
    private SupportingDocumentsModel supportingDocumentsModelTest;

    //SupportingDocumentsModel vars
    private static final String LOCATION = "worker";
    private static final String VARIABLE_PATH_KEY = "worker";
    private static final String PATH_TO_ID_IN_SUPPORTING_DOCUMENT = "$.worker.personnelNumber";
    private static final String PATH_TO_ID_IN_MAIN_DOCUMENT = "$.employeeID";
    private static final String DOCUMENT_ID_PATH = "$.wid";
    private static final DocumentType DOCUMENT_TYPE = DocumentType.JSONDocument;
    private static final Boolean DISCARD_UNPAIRED = true;

    @BeforeEach
    public void setup() throws IOException {
        bpDocument1 = TestUtils.buildStringFromFile("bps/bp1.json");
        bpDocument2 = TestUtils.buildStringFromFile("bps/bp2.json");
        bpDocument3 = TestUtils.buildStringFromFile("bps/bp3.json");
        workerDocument1 = TestUtils.buildStringFromFile("workers/worker1.json");
        workerDocument2 = TestUtils.buildStringFromFile("workers/worker2.json");
        workerDocument3 = TestUtils.buildStringFromFile("workers/worker3.json");
        workerDocument4 = TestUtils.buildStringFromFile("workers/worker4.json");
        workerDocument5 = TestUtils.buildStringFromFile("workers/worker5.json");
        workerDocument6 = TestUtils.buildStringFromFile("workers/worker6.json");

        supportingDocumentsModelTest = new SupportingDocumentsModel(LOCATION, VARIABLE_PATH_KEY, PATH_TO_ID_IN_SUPPORTING_DOCUMENT, PATH_TO_ID_IN_MAIN_DOCUMENT, DOCUMENT_ID_PATH, DOCUMENT_TYPE, DISCARD_UNPAIRED);
    }

    @Test
    public void givenMainDocumentsNoSupportingDocuments_whenParsedIntoDocumentsWithSupportDocuments_thenDocumentsWithSupportDocumentsReturned() {
        List<String> incomingMainDocs = new ArrayList<>();
        List<Document> inputDocs = new ArrayList<>();
        incomingMainDocs.add(bpDocument1);
        incomingMainDocs.add(bpDocument2);
        incomingMainDocs.add(bpDocument3);

        try {
            inputDocs = DocumentWithSupportDocuments.getDocumentsWithSupportingDocuments(supportingDocumentsModelTest, DocumentType.JSONDocument, incomingMainDocs, inputDocs, true);
        } catch (DSLTransformException e) {
            e.printStackTrace();
        }

        Assertions.assertThat(inputDocs).hasSize(3);
    }

    @Test
    public void givenMainDocumentsWithRelatedSupportingDocuments_whenParsedIntoDocumentsWithSupportDocuments_thenDocumentsWithSupportDocumentsReturned() {
        List<String> incomingMainDocs = new ArrayList<>();
        List<Document> inputDocs = new ArrayList<>();
        incomingMainDocs.add(bpDocument1);
        incomingMainDocs.add(bpDocument2);
        incomingMainDocs.add(bpDocument3);

        try {
            inputDocs = DocumentWithSupportDocuments.getDocumentsWithSupportingDocuments(supportingDocumentsModelTest, DocumentType.JSONDocument, incomingMainDocs, inputDocs, true);
        } catch (DSLTransformException e) {
            e.printStackTrace();
        }

        incomingMainDocs = new ArrayList<>();
        incomingMainDocs.add(workerDocument1);
        incomingMainDocs.add(workerDocument2);
        incomingMainDocs.add(workerDocument3);

        try {
            inputDocs = DocumentWithSupportDocuments.getDocumentsWithSupportingDocuments(supportingDocumentsModelTest, DocumentType.JSONDocument, incomingMainDocs, inputDocs, false);
        } catch (DSLTransformException e) {
            e.printStackTrace();
        }

        Assertions.assertThat(inputDocs).hasSize(3);
        for (Document inputDoc: inputDocs) {
            Assertions.assertThat(mainDocHasCorrectSupportDoc(inputDoc)).isTrue();
        }
    }

    @Test
    public void givenMainDocumentsWithUnrelatedSupportingDocuments_whenParsedIntoDocumentsWithSupportDocuments_thenDocumentsWithSupportDocumentsReturned() {
        List<String> incomingMainDocs = new ArrayList<>();
        List<Document> inputDocs = new ArrayList<>();
        incomingMainDocs.add(bpDocument1);
        incomingMainDocs.add(bpDocument2);
        incomingMainDocs.add(bpDocument3);

        try {
            inputDocs = DocumentWithSupportDocuments.getDocumentsWithSupportingDocuments(supportingDocumentsModelTest, DocumentType.JSONDocument, incomingMainDocs, inputDocs, true);
        } catch (DSLTransformException e) {
            e.printStackTrace();
        }

        incomingMainDocs = new ArrayList<>();
        incomingMainDocs.add(workerDocument4);
        incomingMainDocs.add(workerDocument5);
        incomingMainDocs.add(workerDocument6);

        try {
            inputDocs = DocumentWithSupportDocuments.getDocumentsWithSupportingDocuments(supportingDocumentsModelTest, DocumentType.JSONDocument, incomingMainDocs, inputDocs, false);
        } catch (DSLTransformException e) {
            e.printStackTrace();
        }

        Assertions.assertThat(inputDocs).hasSize(3);
        for (Document inputDoc: inputDocs) {
            Assertions.assertThat(mainDocHasNoSupportDoc(inputDoc)).isTrue();
        }
    }

    private boolean mainDocHasCorrectSupportDoc(Document document) {
        try {
            DocumentWithSupportDocuments documentWithSupportDocuments = (DocumentWithSupportDocuments) document;
            String mainDocEmpId = documentWithSupportDocuments.read(PATH_TO_ID_IN_MAIN_DOCUMENT).toString();
            String supportingDocEmpId = documentWithSupportDocuments.getSupportingDocument("~worker~").getDocumentID();
            return mainDocEmpId.equals(supportingDocEmpId);
        } catch (DSLTransformException e) {
            e.printStackTrace();
        }
        return false;
    }

    private boolean mainDocHasNoSupportDoc(Document document) {
        DocumentWithSupportDocuments documentWithSupportDocuments = (DocumentWithSupportDocuments) document;
        return documentWithSupportDocuments.getSupportingDocuments().isEmpty();
    }
}
