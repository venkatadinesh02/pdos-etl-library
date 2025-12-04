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
class INT5017_AMFA {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.COMMA;

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForAmfa_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5017_AMFAMasterdata_`, FormatDate(`YYYYMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.txt`)",
                    FileType.CSV,
                    FILE_DELIMITER,
                    "MM/dd/yyyy",
                    "UTC",
                    "00/00/0000",
                    NullFormat.BLANK,
                    SortingDirection.ASCENDING,
                    "`fields[00].personnelNumber`",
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
        transforms.add(new FieldTransform("fields[00].personnelNumber","LeadingZeros(`#8`,$worker.personnelNumber)"));
        transforms.add(new FieldTransform("fields[01].firstName","GetFirstCharacters(`#40`, $personalInformation.name.firstName)"));
        transforms.add(new FieldTransform("fields[02].middleName","GetFirstCharacters(`#40`, $personalInformation.name.middleName)"));
        transforms.add(new FieldTransform("fields[03].lastName","GetFirstCharacters(`#40`, $personalInformation.name.lastName)"));
        transforms.add(new FieldTransform("fields[04].mailingAddressLine1","GetFirstCharacters(`#60`, $personalInformation.homeAddresses[?('Mailing' in @.addressUsages)].addressLineDatas[?(@.label == 'Address Line 1')].value)"));
        transforms.add(new FieldTransform("fields[05].mailingAddressLine2","GetFirstCharacters(`#40`, $personalInformation.homeAddresses[?('Mailing' in @.addressUsages)].addressLineDatas[?(@.label == 'Address Line 2')].value)"));
        transforms.add(new FieldTransform("fields[06].mailingAddressCity","GetFirstCharacters(`#40`, $personalInformation.homeAddresses[?('Mailing' in @.addressUsages)].municipality)"));
        transforms.add(new FieldTransform("fields[07].mailingAddressState","ConvertRegionName($personalInformation.homeAddresses[?('Mailing' in @.addressUsages)].region)"));
        transforms.add(new FieldTransform("fields[08].mailingAddressPostalCode","GetFirstCharacters(`#10`, $personalInformation.homeAddresses[?('Mailing' in @.addressUsages)].postalCode)"));
        transforms.add(new FieldTransform("fields[09].personnelArea","GetFirstCharacters(`#4`, $worker.workLocationCode)"));
        transforms.add(new FieldTransform("fields[10].dateOfLastHire","^worker.continuousServiceDate"));
        transforms.add(new FieldTransform("fields[11].seniorityDate","^sourceSystemAttributes.status.seniorityDate"));
        transforms.add(new FieldTransform("fields[12].titleEffectiveDate","^worker.additionalPositionData[0].effectiveDate"));
        transforms.add(new FieldTransform("fields[13].jobTitleCodeDescription","GetFirstCharacters(`#40`, $worker.positionTitle)"));
        transforms.add(new FieldTransform("fields[14].jobTitleCode","GetFirstCharacters(`#25`, $worker.jobProfileID)"));
        transforms.add(new FieldTransform("fields[15].customerSpecificStatus","ReplaceIfMatch($worker.personnelStatusCode,`M`, ReplaceIfMatch(GetFirstCharacters(`#8`,$sourceSystemAttributes.leaveOfAbsences[0].leaveOfAbsenceType), `L`, `Military`))"));
        transforms.add(new FieldTransform("fields[16].reasonForAction","$sourceSystemAttributes.leaveOfAbsences[0].leaveOfAbsenceType"));
        transforms.add(new FieldTransform("fields[17].loaBeginDate","^sourceSystemAttributes.leaveOfAbsences[0].leaveStartDate"));
        transforms.add(new FieldTransform("fields[18].loaReturnDate","^sourceSystemAttributes.leaveOfAbsences[0].leaveEndDate"));
        transforms.add(new FieldTransform("fields[19].rateOfPay","GetFirstCharacters(`#13`, $compensations.compensationDataEntries[0].totalBasePay)"));
        transforms.add(new FieldTransform("fields[20].baseRateEffectiveDate","^compensations.compensationDataEntries[0].effectiveDate"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker6.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker8.json"));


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

        final List<String> personnelNumber = columns.get(0);
        final List<String> firstNames = columns.get(1);
        final List<String> middleNames = columns.get(2);
        final List<String> lastNames = columns.get(3);
        final List<String> mailingAddressLine1s = columns.get(4);
        final List<String> mailingAddressLine2s = columns.get(5);
        final List<String> mailingAddressCities = columns.get(6);
        final List<String> mailingAddressStates = columns.get(7);
        final List<String> mailingAddressPostalCodes = columns.get(8);
        final List<String> personnelAreas = columns.get(9);
        final List<String> dateOfLastHires = columns.get(10);
        final List<String> seniorityDates = columns.get(11);
        final List<String> titleEffectiveDates = columns.get(12);
        final List<String> jobTitleCodeDescriptions = columns.get(13);
        final List<String> jobTitleCodes = columns.get(14);
        final List<String> customerSpecificStatuses = columns.get(15);
        final List<String> reasonForActions = columns.get(16);
        final List<String> loaBeginDates = columns.get(17);
        final List<String> loaReturnDates = columns.get(18);
        final List<String> rateOfPays = columns.get(19);
        final List<String> baseRateEffectiveDates = columns.get(20);

        // Spot check for expected entries in each column
        Assertions.assertThat(personnelNumber).contains("02000000","01001981");
        Assertions.assertThat(firstNames).contains("Veronica","Sandra");
        Assertions.assertThat(middleNames).contains("Lianne","Anne");
        Assertions.assertThat(lastNames).contains("Dee","Mars");
        Assertions.assertThat(mailingAddressLine1s).contains("742 Evergreen Terrace","1370 Sunset Cliffs Blvd");
        Assertions.assertThat(mailingAddressLine2s).contains("Apt #1","Suite 3");
        Assertions.assertThat(mailingAddressCities).contains("Dallas","San Diego");
        Assertions.assertThat(mailingAddressStates).contains("TX","CA");
        Assertions.assertThat(mailingAddressPostalCodes).contains("75000","75244");
        Assertions.assertThat(personnelAreas).contains("SMP","HDQ");
        Assertions.assertThat(dateOfLastHires).contains("04/08/2019", "04/09/2019");
        Assertions.assertThat(seniorityDates).contains("04/08/2019","04/07/2019");
        Assertions.assertThat(titleEffectiveDates).contains("08/13/2020","11/13/2020");
        Assertions.assertThat(jobTitleCodeDescriptions).contains("Nasa Safety Inspector","Workforce Optimization Analyst");
        Assertions.assertThat(jobTitleCodes).contains("14B","28B");
        Assertions.assertThat(customerSpecificStatuses).contains("A","M");
        Assertions.assertThat(reasonForActions).contains("Military_Caregiver");
        Assertions.assertThat(loaBeginDates).contains("01/01/1900");
        Assertions.assertThat(loaReturnDates).contains("01/03/1900");
        Assertions.assertThat(rateOfPays).contains("5753.5");
        Assertions.assertThat(baseRateEffectiveDates).contains("06/01/2019");
        
        //Check the formatting of specific columns
        personnelNumber.forEach((n) -> Assertions.assertThat(n).hasSize(8));

        //Check sorting by employee id field
        Assertions.assertThat(personnelNumber.get(0)).isEqualTo("01001981");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5017_AMFAMasterdata")
                .endsWith(".txt");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(28,42);
        filenameFormatter.parse(dateSubstring);
    }
    
}