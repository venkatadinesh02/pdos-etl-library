package com.swacorp.pdos.etl.library.extract;

import com.swacorp.pdos.etl.library.document.AggregatedDocument;
import com.swacorp.pdos.etl.library.document.DocumentWithSupportDocuments;
import com.swacorp.pdos.etl.library.dto.RecursiveInput;
import com.swacorp.pdos.etl.library.dto.ExtractToTransformDto;
import com.swacorp.pdos.etl.library.enumerable.DocumentType;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.model.FieldTransform;
import com.swacorp.pdos.etl.library.model.SupportingDocumentsModel;
import com.swacorp.pdos.etl.library.model.TransformMetadata;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.ArrayList;
import java.util.List;


@SpringJUnitConfig()
class RecursiveExtractorTest {

    private final RecursiveExtractor extractor = new RecursiveExtractor();

    private final List<String> documents = new ArrayList<>();
    private final List<String> documentsWithSupportDocumentsMain = new ArrayList<>();
    private final List<String> documentsWithSupportDocumentsSupport = new ArrayList<>();
    private final List<String> documentsWithSupportDocumentsMainNoSupport = new ArrayList<>();

    private final static String EXPECTED_TITLE = "title";
    private final static String EXPECTED_FOOTER = "footer";
    private final static String EXPECTED_HEADER = "header";

    @BeforeEach
    public void setup() {
        documents.add(makeJSON("test", "test"));
        documents.add(makeJSON("test2", "test2"));
        documentsWithSupportDocumentsMain.add(makeJSON("testMain","test1x"));
        documentsWithSupportDocumentsMain.add(makeJSON("test2Main","test2x"));
        documentsWithSupportDocumentsSupport.add(makeJSON("testSupport","test1x"));
        documentsWithSupportDocumentsSupport.add(makeJSON("test2Support","test2x"));
        documentsWithSupportDocumentsMainNoSupport.add(makeJSON("test3Main","nothing"));
    }

    @Test
    void givenValidETLInputDTO_whenExtracted_thenExtractTransformDTOReturned() throws DSLParseException,
            DSLTransformException {
        List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("test", "`test`"));
        transforms.add(new FieldTransform("testVar", "$first"));
        int expectedTransformationSize = 3;
        TransformMetadata metadata = createExtractTransformMetadata("$test", List.of(List.of("$.first")));
        RecursiveInput input = new RecursiveInput(documents, transforms, metadata, new ArrayList<>(),"");

        ExtractToTransformDto output = extractor.extract(input);

        assertExtractToTransformDTOOutput(output, 2, AggregatedDocument.class,
                metadata, expectedTransformationSize);
    }

    @Test
    void givenValidETLInputDTODocumentWithSupportDocumentsDiscardUnpairedTrue_whenExtracted_thenExtractTransformDTOReturned()
            throws DSLParseException, DSLTransformException {
        List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("test", "`test`"));
        transforms.add(new FieldTransform("testVar", "$first"));
        int expectedTransformationSize = 3;
        List<SupportingDocumentsModel> supportingDocumentsModels = List.of(new SupportingDocumentsModel(
                "support",
                "support",
                "second",
                "second",
                "first",
                DocumentType.JSONDocument,
                true));
        TransformMetadata metadata = createExtractTransformMetadataDocumentWithSupportingDocumentsModels(
                List.of(List.of("$.first")), supportingDocumentsModels);

        // First call with main docs creates main DocumentsWithSupportDocuments in inputDocuments
        RecursiveInput firstInput = new RecursiveInput(documentsWithSupportDocumentsMain, transforms, metadata,
                new ArrayList<>(),"main");
        ExtractToTransformDto firstOutput = extractor.extract(firstInput);
        assertExtractToTransformDTOOutput(firstOutput, 2, DocumentWithSupportDocuments.class,
                metadata, expectedTransformationSize);

        // Second call with support docs adds the support docs to their respective main DocumentWithSupportDocuments in
        // inputDocuments, document size should stay the same on getInputDocuments() level
        RecursiveInput secondInput = new RecursiveInput(documentsWithSupportDocumentsSupport, transforms, metadata,
                firstOutput.getInputDocuments(),"support");
        ExtractToTransformDto secondOutput = extractor.extract(secondInput);
        assertExtractToTransformDTOOutput(secondOutput, 2, DocumentWithSupportDocuments.class,
                metadata, expectedTransformationSize);

        // Third call with a main doc adds another DocumentWithSupportDocuments  in inputDocuments, should increase
        // document size by one
        RecursiveInput thirdInput = new RecursiveInput(documentsWithSupportDocumentsMainNoSupport, transforms, metadata,
                secondOutput.getInputDocuments(),"main");
        ExtractToTransformDto thirdOutput = extractor.extract(thirdInput);
        assertExtractToTransformDTOOutput(thirdOutput, 3, DocumentWithSupportDocuments.class,
                metadata, expectedTransformationSize);

        // Fourth call with null inputDocuments triggers finalExtract() function in RecursiveExtractor, as
        // discardUnpaired is true we should see the document size shrink by one as DocumentWithSupportDocuments not
        // containing a support doc are discarded
        RecursiveInput fourthInput = new RecursiveInput(null, transforms, metadata, thirdOutput.getInputDocuments(),
                "main");
        ExtractToTransformDto fourthOutput = extractor.extract(fourthInput);
        assertExtractToTransformDTOOutput(fourthOutput,  2, DocumentWithSupportDocuments.class,
                metadata, expectedTransformationSize);
    }

    @Test
    void givenValidETLInputDTODocumentWithSupportDocumentsDiscardUnpairedFalse_whenExtracted_thenExtractTransformDTOReturned()
            throws DSLParseException, DSLTransformException {
        List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("test", "`test`"));
        transforms.add(new FieldTransform("testVar", "$first"));
        int expectedTransformationSize = 3;
        List<SupportingDocumentsModel> supportingDocumentsModels = List.of(new SupportingDocumentsModel(
                "support",
                "support",
                "second",
                "second",
                "first",
                DocumentType.JSONDocument,
                false));
        TransformMetadata metadata = createExtractTransformMetadataDocumentWithSupportingDocumentsModels(
                List.of(List.of("$.first")), supportingDocumentsModels);

        // First call with main docs creates main DocumentsWithSupportDocuments in inputDocuments
        RecursiveInput firstInput = new RecursiveInput(documentsWithSupportDocumentsMain, transforms, metadata,
                new ArrayList<>(),"main");
        ExtractToTransformDto firstOutput = extractor.extract(firstInput);
        assertExtractToTransformDTOOutput(firstOutput, 2, DocumentWithSupportDocuments.class,
                metadata, expectedTransformationSize);

        // Second call with support docs adds the support docs to their respective main DocumentWithSupportDocuments in
        // inputDocuments, document size should stay the same on getInputDocuments() level
        RecursiveInput secondInput = new RecursiveInput(documentsWithSupportDocumentsSupport, transforms, metadata,
                firstOutput.getInputDocuments(),"support");
        ExtractToTransformDto secondOutput = extractor.extract(secondInput);
        assertExtractToTransformDTOOutput(secondOutput, 2, DocumentWithSupportDocuments.class,
                metadata, expectedTransformationSize);

        // Third call with a main doc adds another DocumentWithSupportDocuments  in inputDocuments, should increase
        // document size by one
        RecursiveInput thirdInput = new RecursiveInput(documentsWithSupportDocumentsMainNoSupport, transforms, metadata,
                secondOutput.getInputDocuments(),"main");
        ExtractToTransformDto thirdOutput = extractor.extract(thirdInput);
        assertExtractToTransformDTOOutput(thirdOutput, 3, DocumentWithSupportDocuments.class,
                metadata, expectedTransformationSize);

        // Fourth call with null inputDocuments triggers finalExtract() function in RecursiveExtractor, as
        // discardUnpaired is false we should see the document size stay the same on getInputDocuments() level as
        // DocumentWithSupportDocuments not containing a support doc are NOT discarded
        RecursiveInput fourthInput = new RecursiveInput(null, transforms, metadata, thirdOutput.getInputDocuments(),
                "main");
        ExtractToTransformDto fourthOutput = extractor.extract(fourthInput);
        assertExtractToTransformDTOOutput(fourthOutput, 3, DocumentWithSupportDocuments.class,
                metadata, expectedTransformationSize);
    }

    private void assertExtractToTransformDTOOutput(ExtractToTransformDto etoOutput, int expectedSize,
                                                   Class expectedClass, TransformMetadata expectedMetadata,
                                                   int expectedTransformationSize) throws DSLTransformException {
        Assertions.assertThat(etoOutput.getInputDocuments().size()).isEqualTo(expectedSize);
        Assertions.assertThat(etoOutput.getInputDocuments().get(0)).isInstanceOf(expectedClass);
        Assertions.assertThat(etoOutput.getFileName().transformMetadata(new ArrayList<>(), null))
                .isEqualTo(RecursiveExtractorTest.EXPECTED_TITLE);
        Assertions.assertThat(etoOutput.getFooter().transformMetadata(new ArrayList<>(), null))
                .isEqualTo(RecursiveExtractorTest.EXPECTED_FOOTER);
        Assertions.assertThat(etoOutput.getHeader().transformMetadata(new ArrayList<>(), null))
                .isEqualTo(RecursiveExtractorTest.EXPECTED_HEADER);
        Assertions.assertThat(etoOutput.getMetadata()).isEqualTo(expectedMetadata);
        Assertions.assertThat(etoOutput.getParsedFieldTransformations()).hasSize(expectedTransformationSize);

    }

    @Test
    void givenNonAggregateETLInputDTO_whenExtracted_thenDSLExceptionThrown() {
        List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("test", "`test"));
        transforms.add(new FieldTransform("testVar", "exampleFunction()"));
        RecursiveInput input = new RecursiveInput(documents, transforms, createExtractTransformMetadata(null,
                new ArrayList<>()), new ArrayList<>(),"");
        Assertions.assertThatThrownBy(() -> extractor.extract(input)).isInstanceOf(DSLParseException.class);
    }

    private String makeJSON(String first, String second) {
        return "{" + "\"first\": \"" + first +
                "\", \"second\": \"" + second +
                "\", \"testArray\": [{\"test\": \"test1\"},{\"test\": \"test2\"}]}";
    }

    private TransformMetadata createExtractTransformMetadata(String sortBy, List<List<String>> aggregateOn){
        return new TransformMetadata("`title`", null, null, "", "", "", null, null, sortBy, "", aggregateOn,
                null, "`header`", "`footer`", null, false, new ArrayList<>());
    }

    private TransformMetadata createExtractTransformMetadataDocumentWithSupportingDocumentsModels(List<List<String>> aggregateOn,
                                                                                                  List<SupportingDocumentsModel> supportingDocumentsModels) {
        return new TransformMetadata("`title`", null, null, "", "", "", null, null, "$test", "",
                aggregateOn, null, "`header`", "`footer`", null, false, supportingDocumentsModels);
    }
}
