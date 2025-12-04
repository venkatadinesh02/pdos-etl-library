package com.swacorp.pdos.etl.library.integration;

import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;
import com.swacorp.pdos.etl.library.TestUtils;
import com.swacorp.pdos.etl.library.dto.Input;
import com.swacorp.pdos.etl.library.dto.OutputResponse;
import com.swacorp.pdos.etl.library.enumerable.FileDelimiter;
import com.swacorp.pdos.etl.library.enumerable.FileType;
import com.swacorp.pdos.etl.library.enumerable.NullFormat;
import com.swacorp.pdos.etl.library.enumerable.SortingDirection;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.exception.LoadFileTypeException;
import com.swacorp.pdos.etl.library.model.EncryptionAttributes;
import com.swacorp.pdos.etl.library.model.FieldTransform;
import com.swacorp.pdos.etl.library.model.TransformMetadata;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static com.swacorp.pdos.etl.library.TestUtils.extractTransformLoad;
import static com.swacorp.pdos.etl.library.TestUtils.getColumnsFromRows;

@SpringJUnitConfig()
class INT5195_LMS_LOC {

    @Test
    void givenOrgAndContractorDataAndLmsLocCrr_whenEtlIsCalled_thenAnAcceptableOutputIsGenerated() throws IOException,
            LoadFileTypeException, DSLTransformException, DSLParseException, CsvException {
        List<String> aggregateOnFieldSet = new ArrayList<>();
        aggregateOnFieldSet.add("$.primaryBusinessSiteReference");
        aggregateOnFieldSet.add("$.worker.workLocationCodeDescription");
        List<List<String>> aggregateOn = new ArrayList<>();
        aggregateOn.add(aggregateOnFieldSet);

        final TransformMetadata transformMetadata = new TransformMetadata("Join(`INT5195_LMS_LOC_FILE_`, FormatDate(`yyyyMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.txt`)",
                FileType.CSV,
                FileDelimiter.PIPE,
                "yyyy_MM_DD",
                "UTC",
                "NULL",
                NullFormat.BLANK,
                SortingDirection.ASCENDING,
                "",
                "",
                aggregateOn,
                StandardCharsets.UTF_8,
                "",
                "",
                new EncryptionAttributes(null, ""),
                true,
                new ArrayList<>());


        // Transforms
        final ArrayList<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[00].cn", "$primaryBusinessSiteReference"));
        transforms.add(new FieldTransform("fields[01].name", "$primaryBusinessSiteReference"));
        transforms.add(new FieldTransform("fields[02].parentCode", "``"));
        transforms.add(new FieldTransform("fields[03].hierarchy", "`Location`"));
        transforms.add(new FieldTransform("fields[04].domainCode", "`#0`"));
        transforms.add(new FieldTransform("fields[05].blank1", "``"));
        transforms.add(new FieldTransform("fields[06].blank2", "``"));
        transforms.add(new FieldTransform("fields[07].blank3", "``"));
        transforms.add(new FieldTransform("fields[08].blank4", "``"));
        transforms.add(new FieldTransform("fields[08].blank5", "``"));
        transforms.add(new FieldTransform("fields[10].blank6", "``"));
        transforms.add(new FieldTransform("fields[11].blank7", "``"));
        transforms.add(new FieldTransform("fields[12].blank8", "``"));
        transforms.add(new FieldTransform("fields[13].blank9", "``"));
        transforms.add(new FieldTransform("fields[14].blank10", "``"));
        transforms.add(new FieldTransform("fields[15].blank11", "``"));
        transforms.add(new FieldTransform("fields[16].blank12", "``"));
        transforms.add(new FieldTransform("fields[17].blank13", "``"));
        transforms.add(new FieldTransform("fields[18].blank14", "``"));
        transforms.add(new FieldTransform("fields[19].blank15", "``"));
        transforms.add(new FieldTransform("fields[20].blank16", "``"));
        transforms.add(new FieldTransform("fields[21].blank17", "``"));
        transforms.add(new FieldTransform("fields[22].blank18", "``"));
        transforms.add(new FieldTransform("fields[23].blank19", "``"));
        transforms.add(new FieldTransform("fields[24].blank20", "``"));
        transforms.add(new FieldTransform("fields[25].blank21", "``"));
        transforms.add(new FieldTransform("fields[26].blank22", "``"));
        transforms.add(new FieldTransform("fields[27].blank23", "``"));
        transforms.add(new FieldTransform("fields[28].blank24", "``"));

        // Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("contractors/contractor1.json")); // HDQ
        inputDocuments.add(TestUtils.buildStringFromFile("orgs/org2.json")); // AMA

        final Input input = new Input(inputDocuments, transforms, transformMetadata);
        final OutputResponse response = extractTransformLoad(input);

        // Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output))
                .withCSVParser(new CSVParserBuilder().withSeparator(FileDelimiter.PIPE.getDelimiterType().charAt(0))
                        .build()).build();

        final List<String[]> rows = reader.readAll();
        Assertions.assertThat(rows.size()).isEqualTo(inputDocuments.size());

        // Generate a list for each column
        final List<List<String>> columns = getColumnsFromRows(rows, false);

        final List<String> cn = columns.get(0);
        final List<String> name = columns.get(1);
        final List<String> parentCode = columns.get(2);
        final List<String> hierarchy = columns.get(3);
        final List<String> domainCode = columns.get(4);
        final List<String> blank1 = columns.get(5);
        final List<String> blank2 = columns.get(6);
        final List<String> blank3 = columns.get(7);
        final List<String> blank4 = columns.get(8);
        final List<String> blank5 = columns.get(9);
        final List<String> blank6 = columns.get(10);
        final List<String> blank7 = columns.get(11);
        final List<String> blank8 = columns.get(12);
        final List<String> blank9 = columns.get(13);
        final List<String> blank10 = columns.get(14);
        final List<String> blank11 = columns.get(15);
        final List<String> blank12 = columns.get(16);
        final List<String> blank13 = columns.get(17);
        final List<String> blank14 = columns.get(18);
        final List<String> blank15 = columns.get(19);
        final List<String> blank16 = columns.get(20);
        final List<String> blank17 = columns.get(21);
        final List<String> blank18 = columns.get(22);
        final List<String> blank19 = columns.get(23);
        final List<String> blank20 = columns.get(24);
        final List<String> blank21 = columns.get(25);
        final List<String> blank22 = columns.get(26);
        final List<String> blank23 = columns.get(27);
        final List<String> blank24 = columns.get(28);

        Condition<String> blank = new Condition<>(String::isEmpty, "blank String");

        Assertions.assertThat(cn).contains("HDQ", "AMA");
        Assertions.assertThat(name).contains("HDQ", "AMA");
        Assertions.assertThat(parentCode).are(blank);
        Assertions.assertThat(hierarchy).contains("Location");
        Assertions.assertThat(domainCode).contains("0");
        Assertions.assertThat(blank1).are(blank);
        Assertions.assertThat(blank2).are(blank);
        Assertions.assertThat(blank3).are(blank);
        Assertions.assertThat(blank4).are(blank);
        Assertions.assertThat(blank5).are(blank);
        Assertions.assertThat(blank6).are(blank);
        Assertions.assertThat(blank7).are(blank);
        Assertions.assertThat(blank8).are(blank);
        Assertions.assertThat(blank9).are(blank);
        Assertions.assertThat(blank10).are(blank);
        Assertions.assertThat(blank11).are(blank);
        Assertions.assertThat(blank12).are(blank);
        Assertions.assertThat(blank13).are(blank);
        Assertions.assertThat(blank14).are(blank);
        Assertions.assertThat(blank15).are(blank);
        Assertions.assertThat(blank16).are(blank);
        Assertions.assertThat(blank17).are(blank);
        Assertions.assertThat(blank18).are(blank);
        Assertions.assertThat(blank19).are(blank);
        Assertions.assertThat(blank20).are(blank);
        Assertions.assertThat(blank21).are(blank);
        Assertions.assertThat(blank22).are(blank);
        Assertions.assertThat(blank23).are(blank);
        Assertions.assertThat(blank24).are(blank);

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("INT5195_LMS_LOC_FILE_")
                .endsWith(".txt");
    }
}
