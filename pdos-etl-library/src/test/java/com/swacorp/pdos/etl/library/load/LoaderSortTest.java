package com.swacorp.pdos.etl.library.load;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.document.JSONDocument;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.dto.ExtractToTransformDto;
import com.swacorp.pdos.etl.library.dto.TransformToLoadDto;
import com.swacorp.pdos.etl.library.enumerable.EncryptionType;
import com.swacorp.pdos.etl.library.enumerable.NullFormat;
import com.swacorp.pdos.etl.library.enumerable.SortingDirection;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.model.EncryptionAttributes;
import com.swacorp.pdos.etl.library.model.TransformMetadata;
import com.swacorp.pdos.etl.library.transfom.Transformer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.swacorp.pdos.etl.library.TestUtils.buildStringFromFile;
import static com.swacorp.pdos.etl.library.extract.Extractor.SORT_BY_FIELD_NAME;

@SpringJUnitConfig()
public class LoaderSortTest {
    private static final String NULL_DATE_FORMAT = "00/00/0000";
    private static final NullFormat defaultTestNullFormat = NullFormat.NA;

    private final Transformer transformer = new Transformer();
    private final Loader loader = new Loader();

    @Test
    void givenDocumentWithNoEntryForSortByField_whenSortIsCalled_thenDocumentIsAtBottomOfList()
            throws DSLParseException, IOException, DSLTransformException {
        Map<String, Node<?>> parsedFieldTransformations = createParsedFieldTransformations();
        parsedFieldTransformations.put("fields[1].nickName", Node.parse(" CapitalizeFirstLetter($PPI.nickname) "));

        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(parsedFieldTransformations,
                createTransformMetadataWithSorting("`fields[1].nickName`", SortingDirection.ASCENDING),
                Node.parse("`header`"), Node.parse("`footer`"), Node.parse("`fileName`"), createInputDocuments());

        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);
        loader.sort(transformToLoadDto.getTransformedDocuments(), transformToLoadDto.getTransformMetadata());

        List<Map<String, String>> sortedDocuments = transformToLoadDto.getTransformedDocuments();
        Assertions.assertThat(sortedDocuments.get(0)).containsEntry("fields[1].nickName", "\"Mel\"");
        Assertions.assertThat(sortedDocuments.get(1)).containsEntry("fields[1].nickName", "CC");
        Assertions.assertThat(sortedDocuments.get(2)).containsEntry("fields[1].nickName", "Johnny");
        Assertions.assertThat(sortedDocuments.get(3)).containsEntry("fields[1].nickName", "Matt");
        Assertions.assertThat(sortedDocuments.get(4)).containsEntry("fields[1].nickName", "NA");
    }

    @Test
    void givenValidDocumentsAndNoSortDirection_whenSortIsCalled_thenDocumentsAreSortedByAscendingOrder()
            throws IOException, DSLParseException, DSLTransformException {
        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(createParsedFieldTransformations(),
                createTransformMetadataWithSorting("`fields[0].firstName`", null),
                Node.parse("`header`"), Node.parse("`footer`"), Node.parse("`fileName`"), createInputDocuments());

        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);
        loader.sort(transformToLoadDto.getTransformedDocuments(), transformToLoadDto.getTransformMetadata());

        List<Map<String, String>> sortedDocuments = transformToLoadDto.getTransformedDocuments();
        Assertions.assertThat(sortedDocuments.get(0)).containsEntry("fields[0].firstName", "Alan");
        Assertions.assertThat(sortedDocuments.get(1)).containsEntry("fields[0].firstName", "CeeCee");
        Assertions.assertThat(sortedDocuments.get(2)).containsEntry("fields[0].firstName", "Haley");
        Assertions.assertThat(sortedDocuments.get(3)).containsEntry("fields[0].firstName", "John");
        Assertions.assertThat(sortedDocuments.get(4)).containsEntry("fields[0].firstName", "Melody");
    }

    @Test
    void givenValidDocumentsAndSortingInputs_whenSortIsCalled_thenDocumentsAreSorted() throws DSLParseException,
            IOException, DSLTransformException {
        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(createParsedFieldTransformations(),
                createTransformMetadataWithSorting("`fields[0].firstName`", SortingDirection.DESCENDING),
                Node.parse("`header`"), Node.parse("`footer`"), Node.parse("`fileName`"), createInputDocuments());

        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);
        loader.sort(transformToLoadDto.getTransformedDocuments(), transformToLoadDto.getTransformMetadata());

        List<Map<String, String>> sortedDocuments = transformToLoadDto.getTransformedDocuments();
        Assertions.assertThat(sortedDocuments.get(0)).containsEntry("fields[0].firstName", "Melody");
        Assertions.assertThat(sortedDocuments.get(1)).containsEntry("fields[0].firstName", "John");
        Assertions.assertThat(sortedDocuments.get(2)).containsEntry("fields[0].firstName", "Haley");
        Assertions.assertThat(sortedDocuments.get(3)).containsEntry("fields[0].firstName", "CeeCee");
        Assertions.assertThat(sortedDocuments.get(4)).containsEntry("fields[0].firstName", "Alan");
    }

    @Test
    void givenValidDocumentsAndSortingInputs_whenSortIsCalledOnEmpId_thenDocumentsAreSorted() throws DSLTransformException, DSLParseException, IOException {
        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(createParsedFieldTransformations(),
                createTransformMetadataWithSorting("`fields[1].id`", SortingDirection.ASCENDING),
                Node.parse("`header`"), Node.parse("`footer`"), Node.parse("`fileName`"), createInputDocuments());
        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);
        loader.sort(transformToLoadDto.getTransformedDocuments(), transformToLoadDto.getTransformMetadata());

        List<Map<String, String>> sortedDocuments = transformToLoadDto.getTransformedDocuments();
        Assertions.assertThat(sortedDocuments.get(0)).containsEntry("fields[1].id", "20");
        Assertions.assertThat(sortedDocuments.get(1)).containsEntry("fields[1].id", "10503");
        Assertions.assertThat(sortedDocuments.get(2)).containsEntry("fields[1].id", "105029");
        Assertions.assertThat(sortedDocuments.get(3)).containsEntry("fields[1].id", "105030");
        Assertions.assertThat(sortedDocuments.get(4)).containsEntry("fields[1].id", "200000");
    }

    @Test
    void givenDocumentsSortedByExcludedField_whenSortIsCalled_thenDocumentsSortedByExcludedField()
            throws DSLParseException, IOException, DSLTransformException {
        Map<String,Node<?>> parsedFieldTransformations = createParsedFieldTransformations();
        parsedFieldTransformations.put(SORT_BY_FIELD_NAME, Node.parse("$PPI.last"));

        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(parsedFieldTransformations,
                createTransformMetadataWithSorting("$PPI.last", SortingDirection.ASCENDING), Node.parse("`header`"),
                Node.parse("`footer`"), Node.parse("`fileName`"), createInputDocuments());

        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);
        loader.sort(transformToLoadDto.getTransformedDocuments(), transformToLoadDto.getTransformMetadata());

        List<Map<String, String>> sortedDocuments = transformToLoadDto.getTransformedDocuments();
        Assertions.assertThat(sortedDocuments.get(0)).containsEntry("fields[0].firstName", "John");
        Assertions.assertThat(sortedDocuments.get(1)).containsEntry("fields[0].firstName", "Haley");
        Assertions.assertThat(sortedDocuments.get(2)).containsEntry("fields[0].firstName", "Alan");
        Assertions.assertThat(sortedDocuments.get(3)).containsEntry("fields[0].firstName", "Melody");
        Assertions.assertThat(sortedDocuments.get(4)).containsEntry("fields[0].firstName", "CeeCee");
    }

    private Map<String, Node<?>> createParsedFieldTransformations() throws DSLParseException {
        Map<String,Node<?>> parsedFieldTransformations = new HashMap<>();
        parsedFieldTransformations.put("fields[0].firstName", Node.parse(" CapitalizeFirstLetter($PPI.first) "));
        parsedFieldTransformations.put("fields[1].id", Node.parse(" $id "));
        return parsedFieldTransformations;
    }

    private TransformMetadata createTransformMetadataWithSorting(String sortBy, SortingDirection sortingDirection) {
        EncryptionAttributes encryptionAttributes = new EncryptionAttributes(EncryptionType.PGP,"pathToKey");
        return new TransformMetadata("", null, null, "yyyy-MM-dd", "America/Chicago", NULL_DATE_FORMAT,
                defaultTestNullFormat, sortingDirection, sortBy,"", new ArrayList<>(), Charset.defaultCharset(), "", "",
                encryptionAttributes, false, new ArrayList<>());
    }

    private List<Document> createInputDocuments() throws IOException {
        List<Document> inputDocuments = new ArrayList<>();
        Document employee1 = new JSONDocument(buildStringFromFile("sample-input-document1.json"));
        Document employee2 = new JSONDocument(buildStringFromFile("sample-input-document2.json"));
        Document employee3 = new JSONDocument(buildStringFromFile("sample-input-document3.json"));
        Document employee4 = new JSONDocument(buildStringFromFile("sample-input-document4.json"));
        Document employee5 = new JSONDocument(buildStringFromFile("sample-input-document5.json"));

        inputDocuments.add(employee1);
        inputDocuments.add(employee2);
        inputDocuments.add(employee3);
        inputDocuments.add(employee4);
        inputDocuments.add(employee5);

        return inputDocuments;
    }
}
