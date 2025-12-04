package com.swacorp.pdos.etl.library.transform;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.document.JSONDocument;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.dto.ExtractToTransformDto;
import com.swacorp.pdos.etl.library.dto.TransformToLoadDto;
import com.swacorp.pdos.etl.library.enumerable.EncryptionType;
import com.swacorp.pdos.etl.library.enumerable.FileDelimiter;
import com.swacorp.pdos.etl.library.enumerable.FileType;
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

@SpringJUnitConfig()
class TransformerTest {

    private static final String NULL_DATE_FORMAT = "00/00/0000";
    private static final NullFormat defaultTestNullFormat = NullFormat.NA;

    private final Transformer transformer = new Transformer();

    @Test
    void givenValidInputDocumentsAndParsedFieldTransformations_whenProcessIsCalled_thenTransformedDocumentsAreOutput()
            throws DSLTransformException, IOException, DSLParseException {
        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(createParsedFieldTransformations(),
                createTransformMetadata(), Node.parse("`header`"), Node.parse("`footer`"), Node.parse("`fileName`"),
                createInputDocuments());

        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);

        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().size()).isEqualTo(4);
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(0))
                .containsEntry("fields[0].firstName", "Haley");
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(1))
                .containsEntry("fields[0].firstName", "Alan");
        Assertions.assertThat(transformToLoadDto.getFileName()).isEqualTo("fileName");
        Assertions.assertThat(transformToLoadDto.getFooter()).isEqualTo("footer");
        Assertions.assertThat(transformToLoadDto.getHeader()).isEqualTo("header");
    }

    @Test
    void givenValidInputDocumentsAndParsedFieldTransformationsWithHeaderFunctions_whenProcessIsCalled_thenTransformedDocumentsAreOutput()
            throws DSLTransformException, IOException, DSLParseException {
        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(createParsedFieldTransformations(),
                createTransformMetadata(), Node.parse(" CapitalizeFirstLetter(`header`) "),
                Node.parse(" CapitalizeFirstLetter(`footer`) "), Node.parse(" CapitalizeFirstLetter(`fileName`) "),
                createInputDocuments());

        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);

        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().size()).isEqualTo(4);
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(0))
                .containsEntry("fields[0].firstName", "Haley");
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(1))
                .containsEntry("fields[0].firstName", "Alan");
        Assertions.assertThat(transformToLoadDto.getFileName()).isEqualTo("FileName");
        Assertions.assertThat(transformToLoadDto.getFooter()).isEqualTo("Footer");
        Assertions.assertThat(transformToLoadDto.getHeader()).isEqualTo("Header");
    }

    @Test
    void givenValidInputDocumentsAndParsedFieldTransformationsWithNullNickName_whenProcessIsCalled_thenNullFieldUsedForReplacement()
            throws DSLTransformException, IOException, DSLParseException {
        Map<String, Node<?>> parsedFieldTransformations = createParsedFieldTransformations();
        parsedFieldTransformations.put("fields[1].nickName", Node.parse(" CapitalizeFirstLetter($PPI.nickname) "));

        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(parsedFieldTransformations,
                createTransformMetadata(), Node.parse(" CapitalizeFirstLetter(`header`) "),
                Node.parse(" CapitalizeFirstLetter(`footer`) "), Node.parse(" CapitalizeFirstLetter(`fileName`) "),
                createInputDocuments());

        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);

        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().size()).isEqualTo(4);
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(0))
                .containsEntry("fields[1].nickName", defaultTestNullFormat.getPlaceholder());
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(1))
                .containsEntry("fields[1].nickName", "Matt");
    }

    @Test
    void givenInputDocumentsWithNullDate_whenProcessIsCalled_thenNullDateFormatUsedForReplacement()
            throws DSLTransformException, IOException, DSLParseException {
        Map<String, Node<?>> parsedFieldTransformations = createParsedFieldTransformations();
        parsedFieldTransformations.put("fields[1].effectiveDate", Node.parse("^PPI.effectiveDate"));

        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(parsedFieldTransformations,
                createTransformMetadata(), Node.parse(" CapitalizeFirstLetter(`header`) "),
                Node.parse(" CapitalizeFirstLetter(`footer`) "), Node.parse(" CapitalizeFirstLetter(`fileName`) "),
                createInputDocuments());

        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);

        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().size()).isEqualTo(4);
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(0))
                .containsEntry("fields[1].effectiveDate", "2020-04-16");
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(1))
                .containsEntry("fields[1].effectiveDate", NULL_DATE_FORMAT);
    }

    @Test
    void givenInputDocumentsWithWrongJSONPath_whenProcessIsCalled_thenNullReturnedForFields() throws IOException,
            DSLParseException, DSLTransformException {

        Map<String, Node<?>> parsedFieldTransformations = createParsedFieldTransformations();
        parsedFieldTransformations.put("fields[1].firstName",
                Node.parse(" CapitalizeFirstLetter(|WrongPathOnPurpose.firstName) "));

        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(parsedFieldTransformations,
                createTransformMetadata(), Node.parse(" CapitalizeFirstLetter(`header`) "),
                Node.parse(" CapitalizeFirstLetter(`footer`) "), Node.parse(" CapitalizeFirstLetter(`fileName`) "),
                createInputDocuments());

        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);

        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().size()).isEqualTo(4);
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(0))
                .containsEntry("fields[1].firstName", defaultTestNullFormat.getPlaceholder());
    }

    @Test
    void givenInputDocumentsWithEmptyValue_whenProcessIsCalledAndTransformingToCSV_thenNullValueReturnedForFields()
            throws IOException, DSLParseException, DSLTransformException {

        Map<String,Node<?>> parsedFieldTransformations = new HashMap<>();
        parsedFieldTransformations.put("fields[0].nickname", Node.parse("$PPI.nickname"));

        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(parsedFieldTransformations,
                createCsvTransformMetadata(), Node.parse(" CapitalizeFirstLetter(`header`) "),
                Node.parse(" CapitalizeFirstLetter(`footer`) "), Node.parse(" CapitalizeFirstLetter(`fileName`) "),
                createInputDocuments());

        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);

        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().size()).isEqualTo(4);
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(0))
                .containsEntry("fields[0].nickname", defaultTestNullFormat.getPlaceholder());
    }

    @Test
    void givenInputDocumentsWithDelimiterContainingValue_whenProcessIsCalledAndTransformingToCSV_thenCommasAndDoubleQuotesEscaped()
            throws IOException, DSLParseException, DSLTransformException {

        Map<String,Node<?>> parsedFieldTransformations = new HashMap<>();
        parsedFieldTransformations.put("fields[0].street", Node.parse("$address.street"));

        ExtractToTransformDto extractToTransformDtoCommaDelimited = new ExtractToTransformDto(parsedFieldTransformations,
                createCsvTransformMetadata(), Node.parse(" CapitalizeFirstLetter(`header`) "),
                Node.parse(" CapitalizeFirstLetter(`footer`) "), Node.parse(" CapitalizeFirstLetter(`fileName`) "),
                createInputDocuments());

        ExtractToTransformDto extractToTransformDtoPipeDelimited = new ExtractToTransformDto(parsedFieldTransformations,
                createCsvTransformMetadataWithPipeDelimiter(), Node.parse(" CapitalizeFirstLetter(`header`) "),
                Node.parse(" CapitalizeFirstLetter(`footer`) "), Node.parse(" CapitalizeFirstLetter(`fileName`) "),
                createInputDocuments());

        ExtractToTransformDto extractToTransformDtoTabDelimited = new ExtractToTransformDto(parsedFieldTransformations,
                createCsvTransformMetadataWithTabDelimiter(), Node.parse(" CapitalizeFirstLetter(`header`) "),
                Node.parse(" CapitalizeFirstLetter(`footer`) "), Node.parse(" CapitalizeFirstLetter(`fileName`) "),
                createInputDocuments());


        TransformToLoadDto transformToLoadDtoCommaDelimited = transformer.transform(extractToTransformDtoCommaDelimited);
        TransformToLoadDto transformToLoadDtoPipeDelimited = transformer.transform(extractToTransformDtoPipeDelimited);
        TransformToLoadDto transformToLoadDtoTabDelimited = transformer.transform(extractToTransformDtoTabDelimited);

        Assertions.assertThat(transformToLoadDtoCommaDelimited.getTransformedDocuments().size()).isEqualTo(4);
        // Originally "1234 Someplace Ave, Apt 404"
        Assertions.assertThat(transformToLoadDtoCommaDelimited.getTransformedDocuments().get(0))
                .containsEntry("fields[0].street", "\"1234 Someplace Ave, Apt 404\"");

        Assertions.assertThat(transformToLoadDtoPipeDelimited.getTransformedDocuments().size()).isEqualTo(4);
        // Originally "1234 Someplace Ave | Apt 404"
        Assertions.assertThat(transformToLoadDtoPipeDelimited.getTransformedDocuments().get(1))
                .containsEntry("fields[0].street", "\"1234 Someplace Ave | Apt 404\"");

        Assertions.assertThat(transformToLoadDtoTabDelimited.getTransformedDocuments().size()).isEqualTo(4);
        // Originally "1234 Someplace \t Ave"
        Assertions.assertThat(transformToLoadDtoTabDelimited.getTransformedDocuments().get(2))
                .containsEntry("fields[0].street", "\"1234 Someplace \t Ave\"");
    }

    @Test
    void givenInputDocumentsWithDoubleQuoteOrNewlineContainingValue_whenProcessIsCalledAndTransformingToCSV_thenValuesEscaped()
            throws IOException, DSLParseException, DSLTransformException {

        Map<String,Node<?>> parsedFieldTransformations = new HashMap<>();
        parsedFieldTransformations.put("fields[0].street", Node.parse("$address.street"));
        parsedFieldTransformations.put("fields[1].state", Node.parse("$address.state"));
        parsedFieldTransformations.put("fields[2].nickname", Node.parse("$PPI.nickname"));

        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(parsedFieldTransformations,
                createCsvTransformMetadata(), Node.parse(" CapitalizeFirstLetter(`header`) "),
                Node.parse(" CapitalizeFirstLetter(`footer`) "), Node.parse(" CapitalizeFirstLetter(`fileName`) "),
                createInputDocuments());

        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);

        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().size()).isEqualTo(4);
        // Originally "1234 Someplace Ave \n Down Under"
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(3))
                .containsEntry("fields[0].street", "\"1234 Someplace Ave \n Down Under\"");
        // Originally "California /r/n"
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(3))
                .containsEntry("fields[1].state", "\"California \r\n\"");
        // Originally "\"Mel\""
        Assertions.assertThat(transformToLoadDto.getTransformedDocuments().get(3))
                .containsEntry("fields[2].nickname", "\"\"\"Mel\"\"\"");
    }

    @Test
    void givenValidDocumentsAndNoSortByField_whenSortIsCalled_thenNoSortingIsPerformed() throws DSLParseException,
            IOException, DSLTransformException {
        ExtractToTransformDto extractToTransformDto = new ExtractToTransformDto(createParsedFieldTransformations(),
                createTransformMetadataWithSorting("", null), Node.parse("`header`"),
                Node.parse("`footer`"), Node.parse("`fileName`"), createInputDocuments());

        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);

        List<Map<String, String>> sortedDocuments = transformToLoadDto.getTransformedDocuments();
        Assertions.assertThat(sortedDocuments.get(0)).containsEntry("fields[0].firstName", "Haley");
        Assertions.assertThat(sortedDocuments.get(1)).containsEntry("fields[0].firstName", "Alan");
        Assertions.assertThat(sortedDocuments.get(2)).containsEntry("fields[0].firstName", "John");
        Assertions.assertThat(sortedDocuments.get(3)).containsEntry("fields[0].firstName", "Melody");
    }

    private Map<String, Node<?>> createParsedFieldTransformations() throws DSLParseException {
        Map<String,Node<?>> parsedFieldTransformations = new HashMap<>();
        parsedFieldTransformations.put("fields[0].firstName", Node.parse(" CapitalizeFirstLetter($PPI.first) "));
        return parsedFieldTransformations;
    }

    private TransformMetadata createTransformMetadata(){
        EncryptionAttributes encryptionAttributes = new EncryptionAttributes(EncryptionType.PGP,"pathToKey");
        return new TransformMetadata("", null, null, "yyyy-MM-dd", "America/Chicago", NULL_DATE_FORMAT,
                defaultTestNullFormat, SortingDirection.ASCENDING, null,"", new ArrayList<>(), Charset.defaultCharset(),
                "", "", encryptionAttributes, false, new ArrayList<>());
    }

    private TransformMetadata createCsvTransformMetadata(){
        EncryptionAttributes encryptionAttributes = new EncryptionAttributes(EncryptionType.PGP,"pathToKey");
        return new TransformMetadata("", FileType.CSV, FileDelimiter.COMMA, "yyyy-MM-dd", "America/Chicago", NULL_DATE_FORMAT,
                defaultTestNullFormat, SortingDirection.ASCENDING, null,"", new ArrayList<>(), Charset.defaultCharset(),
                "", "", encryptionAttributes, false, new ArrayList<>());
    }

    private TransformMetadata createCsvTransformMetadataWithPipeDelimiter(){
        EncryptionAttributes encryptionAttributes = new EncryptionAttributes(EncryptionType.PGP,"pathToKey");
        return new TransformMetadata("", FileType.CSV, FileDelimiter.PIPE, "yyyy-MM-dd", "America/Chicago", NULL_DATE_FORMAT,
                defaultTestNullFormat, SortingDirection.ASCENDING, null,"", new ArrayList<>(), Charset.defaultCharset(),
                "", "", encryptionAttributes, false, new ArrayList<>());
    }

    private TransformMetadata createCsvTransformMetadataWithTabDelimiter(){
        EncryptionAttributes encryptionAttributes = new EncryptionAttributes(EncryptionType.PGP,"pathToKey");
        return new TransformMetadata("", FileType.CSV, FileDelimiter.TAB, "yyyy-MM-dd", "America/Chicago", NULL_DATE_FORMAT,
                defaultTestNullFormat, SortingDirection.ASCENDING, null,"", new ArrayList<>(), Charset.defaultCharset(),
                "", "", encryptionAttributes, false, new ArrayList<>());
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

        inputDocuments.add(employee1);
        inputDocuments.add(employee2);
        inputDocuments.add(employee3);
        inputDocuments.add(employee4);

        return inputDocuments;
    }
}
