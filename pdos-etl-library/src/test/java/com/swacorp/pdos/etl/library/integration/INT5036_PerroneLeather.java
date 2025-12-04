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
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.exception.LoadFileTypeException;
import com.swacorp.pdos.etl.library.model.EncryptionAttributes;
import com.swacorp.pdos.etl.library.model.FieldTransform;
import com.swacorp.pdos.etl.library.model.TransformMetadata;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static com.swacorp.pdos.etl.library.TestUtils.extractTransformLoad;
import static com.swacorp.pdos.etl.library.TestUtils.getColumnsFromRows;

@SpringJUnitConfig()
public class INT5036_PerroneLeather {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("YYYYMMddHHmmss").withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.COMMA;

    @Test
    public void giveWorkerProfilesAndTheConsumerRegistryEntryForPerroneLeather_whenETLIsCalled_thenAnAcceptableOutputIsGenerated() throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5036_Perrone_Leather_Outbound_`, FormatDate(`YYYYMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.csv`)",
                FileType.CSV,
                FILE_DELIMITER,
                "",
                "UTC",
                "",
                NullFormat.BLANK,
                null,
                null,
                        "",
                        new ArrayList<>(),
                StandardCharsets.UTF_8,
                "",
                "",
                new EncryptionAttributes(null, ""), false, new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[0].employeeID", "LeadingZeros(`#8`,$worker.personnelNumber)"));
        transforms.add(new FieldTransform("fields[1].firstName", "GetFirstCharacters(`#20`,$personalInformation.name.firstName)"));
        transforms.add(new FieldTransform("fields[2].middleName", "GetFirstCharacters(`#1`, $personalInformation.name.middleName)"));
        transforms.add(new FieldTransform("fields[3].lastName", "$personalInformation.name.lastName"));
        transforms.add(new FieldTransform("fields[4].employeeStatuses", "GetFirstCharacters(`#1`,$worker.personnelStatusCode)"));
        transforms.add(new FieldTransform("fields[5].jobProfile", "$worker.jobProfileID"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker1.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker2.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker3.json"));

        final Input input = new Input(inputDocuments, transforms, transformMetadata);
        final OutputResponse response = extractTransformLoad(input);

        //Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output))
                .withCSVParser(new CSVParserBuilder().withSeparator(FILE_DELIMITER.getDelimiterType().charAt(0)).build()).build();

        final List<String[]> rows = reader.readAll();
        Assertions.assertThat(rows.size()).isEqualTo(inputDocuments.size());

        //Generate a list for each column
        //Assumption: All rows have the same number of columns
        final List<List<String>> columns = getColumnsFromRows(rows, false);

        final List<String> employeeIds = columns.get(0);
        final List<String> firstNames = columns.get(1);
        final List<String> middleInitials = columns.get(2);
        final List<String> lastNames = columns.get(3);
        final List<String> employeeStatuses = columns.get(4);
        final List<String> jobTitleCode = columns.get(5);

        //The output document doesn't have a header row, so we validate column order by checking for 2 expected
        //entries in each column.
        Assertions.assertThat(employeeIds).contains("00528111", "00012345");
        Assertions.assertThat(firstNames).contains("Robert", "Joseph");
        Assertions.assertThat(middleInitials).contains("", "M");
        Assertions.assertThat(lastNames).contains("Go", "Madden");
        Assertions.assertThat(employeeStatuses).contains("L", "A");
        Assertions.assertThat(jobTitleCode).contains("DP01", "337C");

        //Check the formatting of specific columns
        employeeIds.forEach((n) -> Assertions.assertThat(n).hasSize(8));
        employeeStatuses.forEach((n) -> Assertions.assertThat(n).hasSize(1));
        middleInitials.forEach((n) -> Assertions.assertThat(n.length()).isLessThanOrEqualTo(1));

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5036_Perrone_Leather_Outbound_")
                .endsWith(".csv");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(38,52);
        filenameFormatter.parse(dateSubstring);
    }
    
}