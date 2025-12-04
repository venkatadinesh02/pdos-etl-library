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
public class INT5362_DHS_MPL {
    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("YYYYMMddHHmmss").withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.PIPE;

    @Test
    public void giveWorkerProfilesAndTheConsumerRegistryEntryForDHS_whenETLIsCalled_thenAnAcceptableOutputIsGenerated() throws IOException, LoadFileTypeException, DSLTransformException, DSLParseException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_MPL_PDOS_Date`, FormatDate(`YYYYMMdd`, `America/Chicago`,`blank`, GetCurrentDate()),`_Time`, FormatDate(`HHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.csv`)",
                        FileType.CSV,
                        FILE_DELIMITER,
                        "YYYMMDD",
                        "UTC",
                        "NULL",
                        NullFormat.BLANK,
                        SortingDirection.ASCENDING,
                        "`fields[00].id`",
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
        transforms.add(new FieldTransform("fields[00].id", "Join(IfMatchOrElse($body.workerType, `x`, `Contractor`, `e`), $body.id)"));
        transforms.add(new FieldTransform("fields[01].workerType", "$body.workerType"));
        transforms.add(new FieldTransform("fields[02].activity", "IfMatchOrElse($body.personnelStatusCode, `Change`, `A`, IfMatchOrElse($body.personnelStatusCode, `Change`, `L`, `Delete`))"));
        transforms.add(new FieldTransform("fields[03].lastName", "ReplaceRegex($body.lastName, `[^a-zA-Z'-]`, ` `)"));
        transforms.add(new FieldTransform("fields[04].firstName", "IfMissingThenReplace(ReplaceRegex($body.firstName, `[^a-zA-Z'-]`, ` `), `FNU`)"));
        transforms.add(new FieldTransform("fields[05].gender", "IfMissingThenReplace(RegexString(`[MF]`, $body.gender), `X`)"));
        transforms.add(new FieldTransform("fields[06].dateOfBirth", "FixedWidth(`#8`,FormatDate(`YYYYMMdd`, `America/Chicago`, `00000000`, ^body.dateOfBirth))"));
        transforms.add(new FieldTransform("fields[07].cityOfBirth", "ReplaceRegex(IfMissingThenReplace($body.cityOfBirth,``), `[^a-zA-Z'-]`, ` `)"));
        transforms.add(new FieldTransform("fields[08].stateOfBirth", "ReplaceRegex(IfMissingThenReplace($body.regionOfBirth,``), `[^a-zA-Z'-]`, ` `)"));
        transforms.add(new FieldTransform("fields[09].countryOfBirth", "ReplaceIfMatch(ConvertISO2CountryCodeToISO3(ReplaceRegex(IfMissingThenReplace($body.countryOfBirth,``), `[^a-zA-Z'-]`, ` `)), ``, `N/A`)"));
        transforms.add(new FieldTransform("fields[10].countryOfCitizenship", "IfMatchOrElse(GetElementFromArray(|body.citizenshipStatusCodes, `USA_Citizen`), `USA`, `USA_Citizen`, GetFirstCharacters(`#3`, IfMissingThenReplace(GetFirstElementFromArrayContainingString(|body.citizenshipStatusCodes, `Citizen`),``)))"));
        transforms.add(new FieldTransform("fields[11].middleName", "``"));
        transforms.add(new FieldTransform("fields[12].nationality", "``"));
        transforms.add(new FieldTransform("fields[13].socialSecurityNumber", "``"));
        transforms.add(new FieldTransform("fields[14].passportNumber", "``"));
        transforms.add(new FieldTransform("fields[15].passportCountryOfIssue", "``"));
        transforms.add(new FieldTransform("fields[16].passportExpirationDate", "``"));
        transforms.add(new FieldTransform("fields[17].alienRegistrationNumber", "``"));
        transforms.add(new FieldTransform("fields[18].driversLicense", "``"));
        transforms.add(new FieldTransform("fields[19].driversLicenseIssuingState", "``"));
        transforms.add(new FieldTransform("fields[20].knownTravelerNumber", "``"));
        transforms.add(new FieldTransform("fields[21].visaNumber", "``"));
        transforms.add(new FieldTransform("fields[22].addressOfPermanentResidence", "``"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker18.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker19.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker20.json"));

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

        final List<String> id = columns.get(0);
        final List<String> workerType = columns.get(1);
        final List<String> activity = columns.get(2);
        final List<String> lastName = columns.get(3);
        final List<String> firstName = columns.get(4);
        final List<String> gender = columns.get(5);
        final List<String> dateOfBirth = columns.get(6);
        final List<String> cityOfBirth = columns.get(7);
        final List<String> stateOfBirth = columns.get(8);
        final List<String> countryOfBirth = columns.get(9);
        final List<String> countryOfCitizenship = columns.get(10);

        // Spot check for expected entries in each column
        Assertions.assertThat(id).contains("e43124324", "x300", "e100");
        Assertions.assertThat(workerType).contains("Employee", "Contractor", "Employee");
        Assertions.assertThat(activity).contains("Change", "Change", "Delete");
        Assertions.assertThat(lastName).contains("Madden", "Kent", "Brown");
        Assertions.assertThat(firstName).contains("Joseph", "Clark", "Joseph");
        Assertions.assertThat(gender).contains("M", "M", "M");
        Assertions.assertThat(dateOfBirth).contains("19510329", "19720329", "19510329");
        Assertions.assertThat(cityOfBirth).contains("Houston", "New York City", "Okay");
        Assertions.assertThat(stateOfBirth).contains("CO", "NY", "OK");
        Assertions.assertThat(countryOfBirth).contains("USA", "USA", "");
        Assertions.assertThat(countryOfCitizenship).contains("USA", "FRA", "FRA");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_MPL_PDOS")
                .endsWith(".csv");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(18,26) + filename.substring(31, 37);
        filenameFormatter.parse(dateSubstring);
    }
}
