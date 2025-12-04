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

import java.io.StringReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static com.swacorp.pdos.etl.library.TestUtils.extractTransformLoad;
import static com.swacorp.pdos.etl.library.TestUtils.getColumnsFromRows;

@SpringJUnitConfig()
class INT5078ShoeboxTest {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.COMMA;

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForESC_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5078_Shoebox_`, FormatDate(`yyyyMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.csv`)",
                    FileType.CSV,
                    FILE_DELIMITER,
                    "yyyy-MM-dd",
                    "UTC",
                    NullFormat.NUMBER_SIGN_N_FORWARD_SLASH_A.getPlaceholder(),
                    NullFormat.NUMBER_SIGN_N_FORWARD_SLASH_A,
                    SortingDirection.ASCENDING,
                    "`fields[00].ExternalID`",
                        "",
                        new ArrayList<>(),
                    StandardCharsets.UTF_8,
                    "`ExternalID`,`Lastname`,`Firstname`,`Sex`,`Birthdate`,`Hiredate`,`Email`," +
                            "`Jobclassification`,`EmployeeNumber`,`Facility`,`Department`,`Jobposition`,`Status`," +
                            "`Projectname`",
                    "",
                    new EncryptionAttributes(null, ""), false, new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[00].ExternalID","LeadingZeros(`#8`,$worker.personnelNumber)"));
        transforms.add(new FieldTransform("fields[01].Lastname","GetFirstCharacters(`#20`, $personalInformation.name.lastName)"));
        transforms.add(new FieldTransform("fields[02].Firstname","GetFirstCharacters(`#20`, $personalInformation.name.firstName)"));
        transforms.add(new FieldTransform("fields[03].Sex","ReplaceIfMatch(GetFirstCharacters(`#1`,$eeocInformation.genderDescription), `X`, `U`)"));
        transforms.add(new FieldTransform("fields[04].Birthdate","FormatDate(`yyyy-MM-dd`, `America/Chicago`,`1900-01-01`, ^personalInformation.birthDate)"));
        transforms.add(new FieldTransform("fields[05].Hiredate","FormatDate(`yyyy-MM-dd`, `America/Chicago`,`1900-01-01`, ^worker.continuousServiceDate)"));
        transforms.add(new FieldTransform("fields[06].Email","$personalInformation.workEmailAddress.emailAddress"));
        transforms.add(new FieldTransform("fields[07].Jobclassification","$worker.jobProfileID"));
        transforms.add(new FieldTransform("fields[08].EmployeeNumber","LeadingZeros(`#8`,$worker.personnelNumber)"));
        transforms.add(new FieldTransform("fields[09].Facility", "$worker.workLocationCode"));
        transforms.add(new FieldTransform("fields[10].Department", "$worker.supervisoryOrganization.department.name"));
        transforms.add(new FieldTransform("fields[11].Jobposition","$worker.positionTitle"));
        transforms.add(new FieldTransform("fields[12].Status","GetFirstCharacters(`#1`, INT5078_Shoebox_Status($worker.supervisoryOrganization.department.name,$worker.personnelStatusCode))"));
        transforms.add(new FieldTransform("fields[13].Projectname","INT5078_Shoebox_ProjectName($worker.supervisoryOrganization.department.name,$worker.positionTitle, $worker.workLocationCode, $worker.jobProfileID)"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker27.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker28.json"));
        //inputDocuments.add(TestUtils.buildStringFromFile("workers/worker29.json"));
        //inputDocuments.add(TestUtils.buildStringFromFile("workers/worker30.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker31.json"));

        final Input input = new Input(inputDocuments, transforms, transformMetadata);
        final OutputResponse response = extractTransformLoad(input);

        //Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output))
                .withCSVParser(new CSVParserBuilder()
                        .withSeparator(FILE_DELIMITER.getDelimiterType().charAt(0)).build()).build();

        // Expecting 3 rows, the header and 2 workers
        final List<String[]> rows = reader.readAll();
        Assertions.assertThat(rows.size()).isEqualTo(inputDocuments.size() + 1);

        //Generate a list for each column
        //Assumption: All rows have the same number of columns
        final List<List<String>> columns = getColumnsFromRows(rows, true);
        final List<String> ExternalID = columns.get(0);
        final List<String> Lastname = columns.get(1);
        final List<String> Firstname = columns.get(2);
        final List<String> Sex = columns.get(3);
        final List<String> Birthdate = columns.get(4);
        final List<String> Hiredate = columns.get(5);
        final List<String> Email = columns.get(6);
        final List<String> Jobclassification = columns.get(7);
        final List<String> EmployeeNumber = columns.get(8);
        final List<String> Facility = columns.get(9);
        final List<String> Department = columns.get(10);
        final List<String> Jobposition = columns.get(11);
        final List<String> Status = columns.get(12);
        final List<String> Projectname = columns.get(13);


        // Spot check for expected entries in each column, check for multiple values when complex transformation
        Assertions.assertThat(ExternalID).contains("00222222", "00222223", "00222226");
        Assertions.assertThat(Lastname).contains("Adams", "Simpson", "Number");
        Assertions.assertThat(Firstname).contains("Lindsay", "Homer", "Generic");
        Assertions.assertThat(Sex).contains("F", "M", "F");
        Assertions.assertThat(Birthdate).contains("1954-04-04", "1954-04-04", "1956-12-05");
        Assertions.assertThat(Hiredate).contains("2022-04-02", "2021-04-02", "2019-04-08");
        Assertions.assertThat(Email).contains("Lindsay.Adams@example.com",
                "Homer.Simpson@example.com",
                "genericmail@wncoexample.com");
        Assertions.assertThat(Jobclassification).contains("232B", "114C", "768C");
        Assertions.assertThat(EmployeeNumber).contains("00222222", "00222223", "00222226");
        Assertions.assertThat(Facility).contains("HDQ", "HDQ", "SMP");
        Assertions.assertThat(Department).contains("SWA University", "Facilities", "Power Plant");
        Assertions.assertThat(Jobposition).contains("Dispatcher", "Tech Ops", "Nuclear Safety Inspector");
        Assertions.assertThat(Status).contains("A", "A", "A");
        Assertions.assertThat(Projectname).contains("GO Assurance", "HDQ Facilities MX", "GO Assurance");

        //Check sorting by employee id field
        Assertions.assertThat(ExternalID.get(0)).isEqualTo("00222222");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5078_Shoebox_")
                .endsWith(".csv");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(21,35);
        filenameFormatter.parse(dateSubstring);
    }

}