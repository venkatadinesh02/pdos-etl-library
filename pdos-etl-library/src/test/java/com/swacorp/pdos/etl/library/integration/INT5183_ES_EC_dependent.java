package com.swacorp.pdos.etl.library.integration;

import static com.swacorp.pdos.etl.library.TestUtils.extractTransformLoad;
import static com.swacorp.pdos.etl.library.TestUtils.getColumnsFromRows;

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
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig()
class INT5183_ES_EC_dependent {

    // File is for Dependent integration

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.COMMA;

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForES_EC_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5183_ES_EC_dependent_data_`, FormatDate(`yyyyMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.csv`)",
                        FileType.CSV,
                        FILE_DELIMITER,
                        "yyyy-MM-dd",
                        "America/Chicago",
                        NullFormat.NUMBER_SIGN_N_FORWARD_SLASH_A.getPlaceholder(),
                        NullFormat.NUMBER_SIGN_N_FORWARD_SLASH_A,
                        SortingDirection.ASCENDING,
                        "`fields[0].employeeID`",
                        "$.sourceSystemAttributes.relatedPersons[?('Dependent' in @.relatedPersonTypes)]",
                        new ArrayList<>(),
                        StandardCharsets.UTF_8,
                        "`Related_To__r.Base_Employee_ID__c,SWA_Employee_Status__c,SWA_Dependent_ID__c,SWA_Relationship_type__c,Name,SWA_Dependent_Gender__c,SWA_Dependent_DOB__c`",
                        "",
                        new EncryptionAttributes(null, ""), false, new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[0].employeeID","IfMatchOrElse($worker.personnelStatusCode,Join(`e`, IfMissingThenReplace(RegexString(`\\d+`,$worker.userId), RegexString(`\\d+`,$worker.personnelNumber))), `C`, IfMatchOrElse(GetFirstCharacters(`#1`, $worker.userId),Join(`e`, RegexString(`\\d+`,$worker.personnelNumber)), `x`, Join(ReplaceIfMatch(ReplaceIfMatch(RegexString(`[eErR]{1}`,$worker.userId), `e`, `E`), `r`, `R`), RegexString(`\\d+`,$worker.userId))))"));
        transforms.add(new FieldTransform("fields[1].employeeStatus","$worker.personnelStatusCode"));
        transforms.add(new FieldTransform("fields[2].dependentID","$sourceSystemAttributes.relatedPersons[?('Dependent' in @.relatedPersonTypes)].relatedPersonID"));
        transforms.add(new FieldTransform("fields[3].relationshipType","$sourceSystemAttributes.relatedPersons[?('Dependent' in @.relatedPersonTypes)].relationship"));
        transforms.add(new FieldTransform("fields[4].dependentName","$sourceSystemAttributes.relatedPersons[?('Dependent' in @.relatedPersonTypes)].nameDatas[0].formattedName"));
        transforms.add(new FieldTransform("fields[5].dependentGender","$sourceSystemAttributes.relatedPersons[?('Dependent' in @.relatedPersonTypes)].gender"));
        transforms.add(new FieldTransform("fields[6].dependentDateOfBirth","^sourceSystemAttributes.relatedPersons[?('Dependent' in @.relatedPersonTypes)].birthDate"));


        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        //two dependents for worker 10
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker10.json"));
        //one dependent for worker 14
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker14.json"));
        //two dependents for worker 17
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker17.json"));


        final Input input = new Input(inputDocuments, transforms, transformMetadata);
        final OutputResponse response = extractTransformLoad(input);

        //Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output))
                .withCSVParser(new CSVParserBuilder()
                        .withSeparator(FILE_DELIMITER.getDelimiterType().charAt(0)).build()).build();

        // Expecting 3 rows, the header and 2 dependents
        final List<String[]> rows = reader.readAll();
        Assertions.assertThat(rows.size()).isEqualTo(6);

        //Generate a list for each column
        //Assumption: All rows have the same number of columns
        final List<List<String>> columns = getColumnsFromRows(rows, true);
        final List<String> Employee_ID = columns.get(0);
        final List<String> Employee_Status = columns.get(1);
        final List<String> Dependent_ID = columns.get(2);
        final List<String> Relationship_Type = columns.get(3);
        final List<String> Dependent_Name = columns.get(4);
        final List<String> DependentGender = columns.get(5);
        final List<String> DependentDateOfBirth = columns.get(6);



        // Spot check for expected entries in each column, check for multiple values when complex transformation
        Assertions.assertThat(Employee_ID).contains("e1001999", "e1001981", "e1001986");
        Assertions.assertThat(Employee_Status).contains("A");
        Assertions.assertThat(Dependent_ID).contains("a719de7e57d801c9e71863ea21011111", "a719de7e57d801c9e71863ea21000000", "a719de7e57d801c9e71863ea21022222", "a719de7e57d801c9e71863ea21044444");
        Assertions.assertThat(Relationship_Type).contains("Spouse", "Son");
        Assertions.assertThat(Dependent_Name).contains("John Doe", "Lianne Mars", "Rod Rick", "May Love");
        Assertions.assertThat(DependentGender).contains("Male", "Female");
        Assertions.assertThat(DependentDateOfBirth).contains("1900-01-01", "1904-04-04", "1906-06-06", "1903-03-03");


        //Check the formatting of specific columns
        Employee_ID. forEach((n) -> Assertions.assertThat(n).hasSize(8));

        //Check sorting by employee id field
        Assertions.assertThat(Employee_ID.get(0)).isEqualTo("e1001981");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5183_ES_EC_dependent_data_")
                .endsWith(".csv");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(34,48);
        filenameFormatter.parse(dateSubstring);
    }

}
