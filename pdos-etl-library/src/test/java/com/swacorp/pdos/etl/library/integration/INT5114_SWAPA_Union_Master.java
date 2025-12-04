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

public class INT5114_SWAPA_Union_Master {
    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.PIPE;

    @Test
    public void giveWorkerProfilesAndTheConsumerRegistryEntryForSWAPAUnionMaster_whenETLIsCalled_thenAnAcceptableOutputIsGenerated() throws IOException, LoadFileTypeException, DSLTransformException, DSLParseException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5114_SWAPA_`, FormatDate(`yyyyMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.txt`)",
                        FileType.CSV,
                        FILE_DELIMITER,
                        "MMddyyyy",
                        "UTC",
                        "NULL",
                        NullFormat.BLANK,
                        SortingDirection.ASCENDING,
                        "`fields[00].employeeNumber`",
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
        transforms.add(new FieldTransform("fields[00].employeeNumber", "LeadingZeros(`#8`,$worker.personnelNumber)"));
        transforms.add(new FieldTransform("fields[01].firstName", "GetFirstCharacters(`#40`,$personalInformation.name.firstName)"));
        transforms.add(new FieldTransform("fields[02].lastName", "GetFirstCharacters(`#40`,$personalInformation.name.lastName)"));
        transforms.add(new FieldTransform("fields[03].middleName", "GetFirstCharacters(`#40`,$personalInformation.name.middleName)"));
        transforms.add(new FieldTransform("fields[04].suffix", "$personalInformation.name.socialSuffix"));
        transforms.add(new FieldTransform("fields[05].nickName", "GetFirstCharacters(`#40`,$personalInformation.nickname.firstName)"));
        transforms.add(new FieldTransform("fields[06].customerSpecificStatus", "GetFirstCharacters(`#1`,$worker.personnelStatusCode)"));
        transforms.add(new FieldTransform("fields[07].hireDate", "^worker.continuousServiceDate"));
        transforms.add(new FieldTransform("fields[08].originalHireDate", "^worker.originalHireDate"));
        transforms.add(new FieldTransform("fields[09].termDate", "^worker.terminationDate"));
        transforms.add(new FieldTransform("fields[10].sex", "GetFirstCharacters(`#1`,$eeocInformation.genderDescription)"));
        transforms.add(new FieldTransform("fields[11].birthdate", "^personalInformation.birthDate"));
        transforms.add(new FieldTransform("fields[12].ssn", "FormatAsSSN(GetFirstFieldFromArray(|personalInformation.identificationData[?(@.idtype == 'USA-SSN')], `id`))"));
        transforms.add(new FieldTransform("fields[13].homePhone", "FormatAsDashPhoneNumber(Join($personalInformation.phoneData[?(@.isPrimary == true)].phoneAreaCode, $personalInformation.phoneData[?(@.isPrimary == true)].phoneNumber))"));
        transforms.add(new FieldTransform("fields[14].Address1", "GetFirstCharacters(`#60`,$personalInformation.homeAddresses[?(@.isPrimary == true)].addressLineDatas[?(@.label == 'Address Line 1')].value)"));
        transforms.add(new FieldTransform("fields[15].Address2", "GetFirstCharacters(`#40`,$personalInformation.homeAddresses[?(@.isPrimary == true)].addressLineDatas[?(@.label == 'Address Line 2')].value)"));
        transforms.add(new FieldTransform("fields[16].city", "GetFirstCharacters(`#40`,$personalInformation.homeAddresses[?(@.isPrimary == true)].municipality)"));
        transforms.add(new FieldTransform("fields[17].state", "GetFirstCharacters(`#3`,$personalInformation.homeAddresses[?(@.isPrimary == true)].regionDescription)"));
        transforms.add(new FieldTransform("fields[18].zip", "GetFirstCharacters(`#10`,$personalInformation.homeAddresses[?(@.isPrimary == true)].postalCode)"));
        transforms.add(new FieldTransform("fields[19].positionCode", "GetFirstCharacters(`#25`, $worker.jobProfileID)"));
        transforms.add(new FieldTransform("fields[20].positionTitle", "GetFirstCharacters(`#40`,$worker.positionTitle)"));
        transforms.add(new FieldTransform("fields[21].actionType", "``"));
        transforms.add(new FieldTransform("fields[22].actionReason", "``"));
        transforms.add(new FieldTransform("fields[23].actionEffDate", "FormatDate(`MMddyyyy`,`America/Chicago`,``,GetMostRecentBPField(|transactionLogData.transactionLogEntries[*].businessProcessEventData,`effectiveDate`))"));
        transforms.add(new FieldTransform("fields[24].longevityDate", "^sourceSystemAttributes.additionalInformation.longevityDate"));
        transforms.add(new FieldTransform("fields[25].actionTypeDescription", "GetMostRecentBPField(|transactionLogData.transactionLogEntries[*].businessProcessEventData,`businessProcessName`)"));
        transforms.add(new FieldTransform("fields[26].actionReasonDescription", "GetMostRecentBPField(|transactionLogData.transactionLogEntries[*].businessProcessEventData,`businessProcessReason`)"));
        transforms.add(new FieldTransform("fields[27].customerSpecificStatusCodeDescription", "ConvertHCMWorkerStatusCodeOrDescription($worker.personnelStatusCode)"));
        transforms.add(new FieldTransform("fields[28].countryCode", "GetFirstCharacters(`#3`,$personalInformation.homeAddresses[?(@.isPrimary == true)].regionCountryDescription)"));
        transforms.add(new FieldTransform("fields[29].citizenshipCountryCode", "GetFirstCharacters(`#3`, $eeocInformation.citizenshipStatuses[0].citizenshipStatusCode)"));
        transforms.add(new FieldTransform("fields[30].personalEmailAddress", "$personalInformation.personalEmailAddress.emailAddress"));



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

        final List<String> employeeNumber = columns.get(0);
        final List<String> firstName = columns.get(1);
        final List<String> lastName = columns.get(2);
        final List<String> middleName = columns.get(3);
        final List<String> suffix = columns.get(4);
        final List<String> nickName = columns.get(5);
        final List<String> customerSpecificStatus = columns.get(6);
        final List<String> hireDate = columns.get(7);
        final List<String> originalHireDate = columns.get(8);
        final List<String> termDate = columns.get(9);
        final List<String> sex = columns.get(10);
        final List<String> birthdate = columns.get(11);
        final List<String> ssn = columns.get(12);
        final List<String> homePhone = columns.get(13);
        final List<String> address1 = columns.get(14);
        final List<String> address2 = columns.get(15);
        final List<String> city = columns.get(16);
        final List<String> state = columns.get(17);
        final List<String> zip = columns.get(18);
        final List<String> positionCode = columns.get(19);
        final List<String> positionTitle = columns.get(20);
        final List<String> actionType = columns.get(21);
        final List<String> actionReason = columns.get(22);
        final List<String> actionEffDate = columns.get(23);
        final List<String> longevityDate = columns.get(24);
        final List<String> actionTypeDescription = columns.get(25);
        final List<String> actionReasonDescription = columns.get(26);
        final List<String> customerSpecificStatusCodeDescription = columns.get(27);
        final List<String> countryCode = columns.get(28);
        final List<String> citizenshipCountryCode = columns.get(29);
        final List<String> personalEmailAddress = columns.get(30);

        // Spot check for expected entries in each column
        Assertions.assertThat(employeeNumber).contains("01001981", "02000000");
        Assertions.assertThat(firstName).contains("Veronica", "Sandra");
        Assertions.assertThat(lastName).contains("Mars", "Dee");
        Assertions.assertThat(middleName).contains("Lianne", "Anne");
        Assertions.assertThat(suffix).contains("", "Jr");
        Assertions.assertThat(nickName).contains("Roni", "Sandy");
        Assertions.assertThat(customerSpecificStatus).contains("A", "L");
        Assertions.assertThat(hireDate).contains("04092019", "04082019");
        Assertions.assertThat(originalHireDate).contains("04082019", "04082019");
        Assertions.assertThat(termDate).contains("01011900", "01011900");
        Assertions.assertThat(sex).contains("F", "F");
        Assertions.assertThat(birthdate).contains("08221987", "12051956");
        Assertions.assertThat(ssn).contains("546-00-0960", "333-00-0960");
        Assertions.assertThat(homePhone).contains("", "469-600-8000");
        Assertions.assertThat(address1).contains("1370 Sunset Cliffs Blvd", "742 Evergreen Terrace");
        Assertions.assertThat(address2).contains("Suite 3", "Apt #1");
        Assertions.assertThat(city).contains("San Diego", "Dallas");
        Assertions.assertThat(state).contains("TX", "TX");
        Assertions.assertThat(zip).contains("75244", "75000");
        Assertions.assertThat(positionCode).contains("14B", "28B");
        Assertions.assertThat(positionTitle).contains("Workforce Optimization Analyst", "Nasa Safety Inspector");
        Assertions.assertThat(actionType).contains("", "");
        Assertions.assertThat(actionReason).contains("", "");
        Assertions.assertThat(actionEffDate).contains("", "10242020");
        Assertions.assertThat(longevityDate).contains("01011900", "01011900");
        Assertions.assertThat(actionTypeDescription).contains("", "Request Compensation Change");
        Assertions.assertThat(actionReasonDescription).contains("", "Data Change > Data Changes > Change Job Details");
        Assertions.assertThat(customerSpecificStatusCodeDescription).contains("Active", "Inactive");
        Assertions.assertThat(countryCode).contains("USA", "USA");
        Assertions.assertThat(citizenshipCountryCode).contains("USA", "CAN");
        Assertions.assertThat(personalEmailAddress).contains("vmars@example.com", "sdee@example.com");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5114_SWAPA_")
                .endsWith(".txt");

    }


}
