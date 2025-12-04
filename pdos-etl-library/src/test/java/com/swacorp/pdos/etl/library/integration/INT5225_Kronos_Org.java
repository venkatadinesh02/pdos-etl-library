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
class INT5225_Kronos_Org {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("YYYYMMddHHmmss")
            .withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.PIPE;

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForTechOps_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5225_Kronos_ORG_`, FormatDate(`YYYYMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.txt`)",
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
        transforms.add(new FieldTransform("fields[00].org_id","$organizationID"));
        transforms.add(new FieldTransform("fields[01].org_code","$organizationCode"));
        transforms.add(new FieldTransform("fields[02].org_name","$organizationName"));
        transforms.add(new FieldTransform("fields[03].org_description","$organizationDescription"));
        transforms.add(new FieldTransform("fields[04].org_type","$organizationType"));
        transforms.add(new FieldTransform("fields[05].inactive","%inactive"));
        transforms.add(new FieldTransform("fields[06].org_sub_type","$organizationSubtype"));
        transforms.add(new FieldTransform("fields[07].superior_org","$superiorOrganization"));
        transforms.add(new FieldTransform("fields[08].location","$primaryBusinessSiteReference"));


        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("orgs/org1.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("orgs/org2.json"));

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
        final List<String> org_id = columns.get(0);
        final List<String> org_code = columns.get(1);
        final List<String> org_name = columns.get(2);
        final List<String> org_description = columns.get(3);
        final List<String> org_type = columns.get(4);
        final List<String> inactive = columns.get(5);
        final List<String> org_sub_type = columns.get(6);
        final List<String> superior_org = columns.get(7);
        final List<String> location = columns.get(8);



        // Spot check for expected entries in each column, check for multiple values when complex transformation
        System.out.println(org_id);
        Assertions.assertThat(org_id).contains("O-41000106", "O-41001070");
        Assertions.assertThat(org_code).contains("00","03");
        Assertions.assertThat(org_name).contains("Chairman & CEO", "AMA Freight Agents");
        Assertions.assertThat(org_description).contains("00 Chairman & CEO (Gary Kelly (8431))", "03 AMA Freight Agents (Ryan Christenson (107451) (Inherited))");
        Assertions.assertThat(org_type).contains("Supervisory", "Supervisory");
        Assertions.assertThat(inactive).contains("false", "false");
        Assertions.assertThat(org_sub_type).contains("Division", "Team");
        Assertions.assertThat(superior_org).contains("SWA_TOP", "O-41000106");
        Assertions.assertThat(location).contains("HDQ", "AMA");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5225_Kronos_ORG")
                .endsWith(".txt");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(24,38);
        filenameFormatter.parse(dateSubstring);
    }

}