package com.swacorp.pdos.etl.library.extract;

import com.swacorp.pdos.etl.library.document.AggregatedDocument;
import com.swacorp.pdos.etl.library.document.EncapsulatedDocument;
import com.swacorp.pdos.etl.library.dto.ExtractToTransformDto;
import com.swacorp.pdos.etl.library.dto.Input;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.model.FieldTransform;
import com.swacorp.pdos.etl.library.model.TransformMetadata;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.ArrayList;
import java.util.List;

import static com.swacorp.pdos.etl.library.extract.Extractor.SORT_BY_FIELD_NAME;

@SpringJUnitConfig()
class  ExtractorTest {

    private final Extractor extractor = new Extractor();

    private final List<String> documents = new ArrayList<>();

    @BeforeEach
    public void setup() {
        documents.add(makeJSON("test", "test"));
        documents.add(makeJSON("test2", "test2"));
    }

    @Test
    void givenValidETLInputDTO_whenExtracted_thenExtractTransformDTOReturned() throws DSLParseException,
            DSLTransformException {
        List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("test", "`test`"));
        transforms.add(new FieldTransform("testVar", "$first"));
        TransformMetadata metadata = createExtractTransformMetadata("", "", new ArrayList<>());
        Input input = new Input(documents, transforms, metadata);
        ExtractToTransformDto output = extractor.extract(input);
        Assertions.assertThat(output.getFileName().transformMetadata(new ArrayList<>(), null)).isEqualTo("title");
        Assertions.assertThat(output.getFooter().transformMetadata(new ArrayList<>(), null)).isEqualTo("footer");
        Assertions.assertThat(output.getHeader().transformMetadata(new ArrayList<>(), null)).isEqualTo("header");
        Assertions.assertThat(output.getMetadata()).isEqualTo(metadata);
        Assertions.assertThat(output.getInputDocuments()).hasSize(2);
        Assertions.assertThat(output.getParsedFieldTransformations()).hasSize(2);
    }

    @Test
    void givenInvalidETLInputDTO_whenExtracted_thenDSLExceptionThrown() {
        List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("test", "`test"));
        transforms.add(new FieldTransform("testVar", "exampleFunction()"));
        Input input = new Input(documents, transforms, createExtractTransformMetadata(null, "", new ArrayList<>()));
        Assertions.assertThatThrownBy(() -> extractor.extract(input)).isInstanceOf(DSLParseException.class);
    }

    @Test
    void givenLiteralStringForSortBy_whenExtracted_thenNoFieldAddedToFieldTransforms() throws DSLParseException {
        List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("test", "`test`"));
        transforms.add(new FieldTransform("testVar", "$first"));
        TransformMetadata metadata = createExtractTransformMetadata("`test`", "", null);
        Input input = new Input(documents, transforms, metadata);

        ExtractToTransformDto output = extractor.extract(input);

        Assertions.assertThat(output.getParsedFieldTransformations()).hasSize(2);
        Assertions.assertThat(output.getParsedFieldTransformations().get(SORT_BY_FIELD_NAME)).isNull();
    }

    @Test
    void givenNonLiteralPTLStatementForSortBy_whenExtracted_thenParsedStatementAddedToFieldTransforms()
            throws DSLParseException {
        List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("test", "`test`"));
        transforms.add(new FieldTransform("testVar", "$first"));
        TransformMetadata metadata = createExtractTransformMetadata("$test", "", new ArrayList<>());
        Input input = new Input(documents, transforms, metadata);

        ExtractToTransformDto output = extractor.extract(input);

        Assertions.assertThat(output.getParsedFieldTransformations()).hasSize(3);
        Assertions.assertThat(output.getParsedFieldTransformations().get(SORT_BY_FIELD_NAME)).isNotNull();
    }

    @Test
    void givenDuplicateDocuments_whenExtracted_thenEncapsulatedDocumentsStored() throws DSLParseException {
        List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("test", "`test`"));
        transforms.add(new FieldTransform("testVar", "$first"));
        TransformMetadata metadata = createExtractTransformMetadata("$test", "$.testArray.test", new ArrayList<>());
        Input input = new Input(documents, transforms, metadata);

        ExtractToTransformDto output = extractor.extract(input);

        Assertions.assertThat(output.getInputDocuments().size()).isEqualTo(2);
        Assertions.assertThat(output.getInputDocuments().get(0)).isInstanceOf(EncapsulatedDocument.class);
    }

    @Test
    void givenAggregatedDocuments_whenExtracted_thenAggregatedDocumentsStored() throws DSLParseException {
        List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("test", "`test`"));
        transforms.add(new FieldTransform("testVar", "$first"));
        TransformMetadata metadata = createExtractTransformMetadata("$test", null, List.of(List.of("$.first")));
        Input input = new Input(documents, transforms, metadata);

        ExtractToTransformDto output = extractor.extract(input);

        Assertions.assertThat(output.getInputDocuments().size()).isEqualTo(2);
        Assertions.assertThat(output.getInputDocuments().get(0)).isInstanceOf(AggregatedDocument.class);
    }

    private String makeJSON(String first, String second) {
        return "{" + "\"first\": \"" + first +
                "\", \"second\": \"" +
                second +
                "\", \"testArray\": [{\"test\": \"test1\"},{\"test\": \"test2\"}]}";
    }

    private TransformMetadata createExtractTransformMetadata(String sortBy, String duplicateOn,
                                                             List<List<String>> aggregateOn){
        return new TransformMetadata("`title`", null, null, "", "", "", null, null, sortBy, duplicateOn, aggregateOn,
                null, "`header`", "`footer`", null, false, new ArrayList<>());
    }
}
