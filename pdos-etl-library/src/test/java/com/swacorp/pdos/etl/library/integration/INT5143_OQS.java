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
class INT5143_OQS {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.PIPE;

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForOQS_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5143_OQS_`, FormatDate(`yyyyMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.txt`)",
                    FileType.CSV,
                    FILE_DELIMITER,
                    "yyyyMMdd",
                    "UTC",
                    "",
                    NullFormat.BLANK,
                    SortingDirection.ASCENDING,
                    "`fields[00].personnelNumber`",
                        "",
                        new ArrayList<>(),
                    StandardCharsets.UTF_8,
                    "",
                    "",
                    new EncryptionAttributes(null, ""), false, new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[00].personnelNumber","LeadingZeros(`#8`, $worker.personnelNumber)"));
        transforms.add(new FieldTransform("fields[01].idNumber","INT5143_OQS_GetLatestPassportField(|personalInformation.identificationData[?(@.identification == 'Passport')], `id`)"));
        transforms.add(new FieldTransform("fields[02].validTo","INT5143_OQS_GetLatestPassportField(|personalInformation.identificationData[?(@.identification == 'Passport')], `expirationDate`)"));
        transforms.add(new FieldTransform("fields[03].name","GetFirstCharacters(`#40`, JoinWithDelimiter(` `, $personalInformation.name.firstName, $personalInformation.name.middleName, $personalInformation.name.lastName, $personalInformation.name.socialSuffix))"));
        transforms.add(new FieldTransform("fields[04].countryOfIssue","INT5143_OQS_GetLatestPassportField(|personalInformation.identificationData[?(@.identification == 'Passport')], `country`)"));
        transforms.add(new FieldTransform("fields[05].citizenshipFlag","IfMatchOrElse($eeocInformation.citizenshipStatuses[?(@.citizenshipStatusCode == 'USA_Citizen')].citizenshipStatusCode, `Y`,`USA_Citizen`, IfMatchOrElse(IfMissingThenReplace($eeocInformation.citizenshipStatuses[?(@.citizenshipStatusCode != 'USA_Citizen')].citizenshipStatusCode, `BLANK`), ``, `BLANK`, `N`))"));
        transforms.add(new FieldTransform("fields[06].blank", "``"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker6.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker8.json"));

        final Input input = new Input(inputDocuments, transforms, transformMetadata);
        final OutputResponse response = extractTransformLoad(input);

        //Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output))
                .withCSVParser(new CSVParserBuilder().withSeparator(FILE_DELIMITER.getDelimiterType().charAt(0))
                        .build()).build();

        final List<String[]> rows = reader.readAll();
        Assertions.assertThat(rows.size()).isEqualTo(inputDocuments.size());

        // Each row should have 6 total "|" and should end with "|"
        boolean allRowsEndWithDelimiter = true;
        boolean allRowsHaveSixDelimiters = true;
        for(String[] row : rows) {
            // Values need to be "re-joined" with the delimiter since the CSVReader removes delimiters
            String fullRow = String.join("|", row);
            if ('|' != fullRow.charAt(fullRow.length() - 1)) {
                allRowsEndWithDelimiter = false;
            }
            var delimiterCount = fullRow.split("\\|", -1).length - 1;
            if (6 != delimiterCount) {
                allRowsHaveSixDelimiters = false;
            }
        }
        Assertions.assertThat(allRowsEndWithDelimiter).isTrue();
        Assertions.assertThat(allRowsHaveSixDelimiters).isTrue();

        //Generate a list for each column
        //Assumption: All rows have the same number of columns
        final List<List<String>> columns = getColumnsFromRows(rows, false);

        final List<String> personnelNumber = columns.get(0);
        final List<String> idNumber = columns.get(1);
        final List<String> validTo = columns.get(2);
        final List<String> name = columns.get(3);
        final List<String> countryOfIssue = columns.get(4);
        final List<String> citizenshipFlag = columns.get(5);
        final List<String> blank = columns.get(6);

        // Spot check for expected entries in each column
        Assertions.assertThat(personnelNumber).contains("02000000","01001981");
        Assertions.assertThat(idNumber).contains("9988776655","");
        Assertions.assertThat(validTo).contains("20260730","");
        Assertions.assertThat(name).contains("Veronica Lianne Mars","Sandra Anne Dee Jr");
        Assertions.assertThat(countryOfIssue).contains("US","");
        Assertions.assertThat(citizenshipFlag).contains("Y","N");
        Assertions.assertThat(blank).contains("");
        
        //Check the formatting of specific columns
        personnelNumber.forEach((n) -> Assertions.assertThat(n).hasSize(8));

        //Check sorting by employee id field
        Assertions.assertThat(personnelNumber.get(0)).isEqualTo("01001981");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5143_OQS_")
                .endsWith(".txt");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(17,31);
        filenameFormatter.parse(dateSubstring);
    }
    
}