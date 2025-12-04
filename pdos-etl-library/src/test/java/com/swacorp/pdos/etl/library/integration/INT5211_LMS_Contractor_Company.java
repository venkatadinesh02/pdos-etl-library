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
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static com.swacorp.pdos.etl.library.TestUtils.extractTransformLoad;
import static com.swacorp.pdos.etl.library.TestUtils.getColumnsFromRows;

class Int5211_LMS_Contractor_Company {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.COMMA;

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForLMSContractorCompanies_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5211_LMS_DEPT_FILE_`, FormatDate(`yyyyMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.csv`)",
                        FileType.CSV,
                        FILE_DELIMITER,
                        "yyyy-MM-dd",
                        "America/Chicago",
                        "",
                        NullFormat.BLANK,
                        SortingDirection.ASCENDING,
                        "",
                        "",
                        List.of(List.of("$.sourceSystemAttributes.swaContractorFields.company")),
                        StandardCharsets.UTF_8,
                        "",
                        "",
                        new EncryptionAttributes(null, ""), false, new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[0].cn","GetFirstCharacters(`#15`, $sourceSystemAttributes.swaContractorFields.company)"));
        transforms.add(new FieldTransform("fields[1].name","GetFirstCharacters(`#15`, $sourceSystemAttributes.swaContractorFields.company)"));
        transforms.add(new FieldTransform("fields[2].parentCode","``"));
        transforms.add(new FieldTransform("fields[3].hierarchy","`ContractorCompany`"));
        transforms.add(new FieldTransform("fields[4].domainCode","`#0`"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        //Contractor in worker 18
        inputDocuments.add(TestUtils.buildStringFromFile("contractors/contractor2.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("contractors/contractor3.json"));

        final Input input = new Input(inputDocuments, transforms, transformMetadata);
        final OutputResponse response = extractTransformLoad(input);

        //Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output))
                .withCSVParser(new CSVParserBuilder()
                        .withSeparator(FILE_DELIMITER.getDelimiterType().charAt(0)).build()).build();

        // Expecting 1 row
        final List<String[]> rows = reader.readAll();
        Assertions.assertThat(rows.size()).isEqualTo(2);

        //Generate a list for each column
        //Assumption: All rows have the same number of columns
        final List<List<String>> columns = getColumnsFromRows(rows, false);
        final List<String> CN = columns.get(0);
        final List<String> Name = columns.get(1);
        final List<String> ParentCode = columns.get(2);
        final List<String> Hierarchy = columns.get(3);
        final List<String> DomainCode = columns.get(4);



        // Spot check for expected entries in each column, check for multiple values when complex transformation
        Assertions.assertThat(CN).contains("Anthropocene Re", "MAKE Corporatio");
        Assertions.assertThat(Name).contains("Anthropocene Re", "MAKE Corporatio");
        Assertions.assertThat(ParentCode).contains("", "");
        Assertions.assertThat(Hierarchy).contains("ContractorCompany", "ContractorCompany");
        Assertions.assertThat(DomainCode).contains("0", "0");


        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5211_LMS_DEPT_FILE_")
                .endsWith(".csv");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(27,41);
        filenameFormatter.parse(dateSubstring);
    }
}
