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
class INT5220_Kronos_Job {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("YYYYMMddHHmmss")
            .withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.PIPE;

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForTechOps_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5220_Kronos_JOB_`, FormatDate(`YYYYMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.txt`)",
                        FileType.CSV,
                        FILE_DELIMITER,
                        "yyyy-MM-dd",
                        "UTC",
                        "NULL",
                        NullFormat.BLANK,
                        SortingDirection.ASCENDING,
                        "",
                        "",
                        new ArrayList<>(),
                        StandardCharsets.UTF_8,
                        "",
                        "",
                        new EncryptionAttributes(null, ""),
                        false,
                        new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[00].job_id","$jobProfileID"));
        transforms.add(new FieldTransform("fields[01].job_description","$jobTitle"));
        transforms.add(new FieldTransform("fields[02].job_level","$jobLevel"));
        transforms.add(new FieldTransform("fields[03].job_family","GetFirstElementFromArray(|jobFamilies)"));
        transforms.add(new FieldTransform("fields[04].job_category","$jobCategory"));
        transforms.add(new FieldTransform("fields[05].management_level","$managementLevel"));
        transforms.add(new FieldTransform("fields[06].inactive","%inactive"));


        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("jobs/job1.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("jobs/job2.json"));

        final Input input = new Input(inputDocuments, transforms, transformMetadata);
        final OutputResponse response = extractTransformLoad(input);

        //Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output))
                .withCSVParser(new CSVParserBuilder()
                        .withSeparator(FILE_DELIMITER.getDelimiterType().charAt(0)).build()).build();

        // Expecting 2 rows, one for each job file
        final List<String[]> rows = reader.readAll();
        Assertions.assertThat(rows.size()).isEqualTo(inputDocuments.size());

        //Generate a list for each column
        //Assumption: All rows have the same number of columns
        final List<List<String>> columns = getColumnsFromRows(rows, false);
        final List<String> job_id = columns.get(0);
        final List<String> job_description = columns.get(1);
        final List<String> job_level = columns.get(2);
        final List<String> job_family = columns.get(3);
        final List<String> job_category = columns.get(4);
        final List<String> management_level = columns.get(5);
        final List<String> inactive = columns.get(6);




        // Spot check for expected entries in each column, check for multiple values when complex transformation
        System.out.println(job_id);
        Assertions.assertThat(job_id).contains("VY71", "sA40");
        Assertions.assertThat(job_description).contains("ceteros definitiones recteque","natum habitant quaeque");
        Assertions.assertThat(job_level).contains("S2", "S2");
        Assertions.assertThat(job_family).contains("Administrative_Support", "Administrative_Support");
        Assertions.assertThat(job_category).contains("Direct_Labor", "Indirect_Labor");
        Assertions.assertThat(management_level).contains("Manager", "Senior Manager");
        Assertions.assertThat(inactive).contains("false", "false");


        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5220_Kronos_JOB")
                .endsWith(".txt");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(24,38);
        filenameFormatter.parse(dateSubstring);
    }

}