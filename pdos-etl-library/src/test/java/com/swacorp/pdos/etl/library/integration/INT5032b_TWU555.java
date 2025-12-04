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
class INT5032b_TWU555 {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("YYYYMMddHHmmss")
            .withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.COMMA;

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForTwu555_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`INT5032b_TWU555Masterdata_`, FormatDate(`yyyyMMddHHmmss`,`America/Chicago`,``,GetCurrentDate()), `.txt`)",
                        FileType.CSV,
                        FILE_DELIMITER,
                        "MM/dd/yyyy",
                        "UTC",
                        "",
                        NullFormat.BLANK,
                        SortingDirection.ASCENDING,
                        "$worker.personnelNumber",
                        "",
                        new ArrayList<>(),
                        StandardCharsets.UTF_8,
                        "JoinWithDelimiter(`,`, `NAME_LAST`, `NAME_FIRST`, `TITLE_DESC`, `LOC_DESC`, " +
                                "`STATUS_CD`, `BASE_RATE`, `REHIRE_ELI`, `EMPNO`, `HIRE_DATE`, `GENDER`, " +
                                "`ADD_EFF_DT`, `ADDRESS`, `APT_BOX`, `CITY`, `STATE`, `POSTAL_CD`, `PHONE_NO`, " +
                                "`BIRTH_DT`, `TERM_DT`, `SSN`, `EMP_CAT`, `TERM_REASO`, `STAT_CM_CO`, `LOA_START_DATE`, " +
                                "`LOA_RETURN_DATE`, `TTL_EFF_DT`)",
                        "",
                        new EncryptionAttributes(null, ""), false, new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[00].lastName","GetFirstCharacters(`#40`,$personalInformation.name.lastName)"));
        transforms.add(new FieldTransform("fields[01].firstName","GetFirstCharacters(`#40`,$personalInformation.name.firstName)"));
        transforms.add(new FieldTransform("fields[02].job","GetFirstCharacters(`#40`,$worker.positionTitle)"));
        transforms.add(new FieldTransform("fields[03].loc","GetFirstCharacters(`#4`,$worker.workLocationCode)"));
        transforms.add(new FieldTransform("fields[04].status","GetFirstCharacters(`#1`,$worker.personnelStatusCode)"));
        transforms.add(new FieldTransform("fields[05].baseRate","IfMissingThenReplace($compensations.compensationDataEntries[?(@.basePayFrequency == 'Hourly')].totalBasePay, `0.00`)"));
        transforms.add(new FieldTransform("fields[06].effDate","^compensations.compensationDataEntries[?(@.basePayFrequency == 'Hourly')].effectiveDate"));
        transforms.add(new FieldTransform("fields[07].employeeID","LeadingZeros(`#8`,$worker.personnelNumber)"));
        transforms.add(new FieldTransform("fields[08].hireDate","^worker.continuousServiceDate"));
        transforms.add(new FieldTransform("fields[09].gender","GetFirstCharacters(`#1`,$eeocInformation.genderDescription)"));
        transforms.add(new FieldTransform("fields[10].effAddressChange","^sourceSystemAttributes.sourceHeader.currentEffectiveTime"));
        transforms.add(new FieldTransform("fields[11].addressLine1","GetFirstCharacters(`#60`,IfMissingThenReplace(GetFirstFieldFromArray(|personalInformation.homeAddresses[?('Mailing' in @.addressUsages)].addressLineDatas[?(@.label == 'Address Line 1')],`value`), IfMissingThenReplace(GetFirstFieldFromArray(|personalInformation.homeAddresses[?('Permanent' in @.addressUsages)].addressLineDatas[?(@.label == 'Address Line 1')],`value`),$personalInformation.homeAddresses[?(@.isPrimary == true)].addressLineDatas[?(@.label == 'Address Line 1')].value)))"));
        transforms.add(new FieldTransform("fields[12].addressLine2","GetFirstCharacters(`#40`, IfMissingThenReplace(IfMissingThenReplace(GetFirstFieldFromArray(|personalInformation.homeAddresses[?('Mailing' in @.addressUsages)].addressLineDatas[?(@.label == 'Address Line 2')],`value`), IfMissingThenReplace(GetFirstFieldFromArray(|personalInformation.homeAddresses[?('Permanent' in @.addressUsages)].addressLineDatas[?(@.label == 'Address Line 2')],`value`),$personalInformation.homeAddresses[?(@.isPrimary == true)].addressLineDatas[?(@.label == 'Address Line 2')].value)), ``))"));
        transforms.add(new FieldTransform("fields[13].city","GetFirstCharacters(`#40`,IfMissingThenReplace(GetFirstFieldFromArray(|personalInformation.homeAddresses[?('Mailing' in @.addressUsages)],`municipality`),IfMissingThenReplace(GetFirstFieldFromArray(|personalInformation.homeAddresses[?('Permanent' in @.addressUsages)],`municipality`),$personalInformation.homeAddresses[?(@.isPrimary == true)].municipality)))"));
        transforms.add(new FieldTransform("fields[14].state","IfMissingThenReplace(GetFirstFieldFromArray(|personalInformation.homeAddresses[?('Mailing' in @.addressUsages)],`regionDescription`),IfMissingThenReplace(GetFirstFieldFromArray(|personalInformation.homeAddresses[?('Permanent' in @.addressUsages)],`regionDescription`),$personalInformation.homeAddresses[?(@.isPrimary == true)].regionDescription))"));
        transforms.add(new FieldTransform("fields[15].zipCode","GetFirstCharacters(`#10`,IfMissingThenReplace(GetFirstFieldFromArray(|personalInformation.homeAddresses[?('Mailing' in @.addressUsages)],`postalCode`),IfMissingThenReplace(GetFirstFieldFromArray(|personalInformation.homeAddresses[?('Permanent' in @.addressUsages)],`postalCode`),$personalInformation.homeAddresses[?(@.isPrimary == true)].postalCode)))"));
        transforms.add(new FieldTransform("fields[16].phoneNumber","GetFirstCharacters(`#10`,Join($personalInformation.phoneData[?(@.isPrimary == true)].phoneAreaCode, $personalInformation.phoneData[?(@.isPrimary == true)].phoneNumber))"));
        transforms.add(new FieldTransform("fields[17].dateOfBirth","^personalInformation.birthDate"));
        transforms.add(new FieldTransform("fields[18].terminationDate","^worker.terminationDate"));
        transforms.add(new FieldTransform("fields[19].ssn","GetFirstCharacters(`#20`, GetFirstFieldFromArray(|personalInformation.identificationData[?(@.idtype == 'USA-SSN')], `id`))"));
        transforms.add(new FieldTransform("fields[20].positionType","GetFirstCharacters(`#2`,ReplaceIfMatch(ReplaceIfMatch($worker.additionalPositionData[0].positionTimeTypes[0], `FT`, `Full_time`), `PT`, `Part_time`))"));
        transforms.add(new FieldTransform("fields[21].termReason","``"));
        transforms.add(new FieldTransform("fields[22].statCommonCode","``"));
        transforms.add(new FieldTransform("fields[23].loaStartDate","^sourceSystemAttributes.leaveOfAbsences[0].leaveStartDate"));
        transforms.add(new FieldTransform("fields[24].loaEndDate","^sourceSystemAttributes.leaveOfAbsences[0].leaveEndDate"));
        transforms.add(new FieldTransform("fields[25].senorityDate","^sourceSystemAttributes.status.seniorityDate"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker12.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker13.json"));


        final Input input = new Input(inputDocuments, transforms, transformMetadata);
        final OutputResponse response = extractTransformLoad(input);

        //Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output))
                .withCSVParser(new CSVParserBuilder().withSeparator(FILE_DELIMITER.getDelimiterType().charAt(0)).build()).build();

        final List<String[]> rows = reader.readAll();
        Assertions.assertThat(rows.size()).isEqualTo(inputDocuments.size() + 1); // Account for header

        //Generate a list for each column
        //Assumption: All rows have the same number of columns
        final List<List<String>> columns = getColumnsFromRows(rows, false);

        final List<String> lastName = columns.get(0);
        final List<String> firstName = columns.get(1);
        final List<String> job = columns.get(2);
        final List<String> loc = columns.get(3);
        final List<String> status = columns.get(4);
        final List<String> baseRate = columns.get(5);
        final List<String> effDate = columns.get(6);
        final List<String> employeeID = columns.get(7);
        final List<String> hireDate = columns.get(8);
        final List<String> gender = columns.get(9);
        final List<String> effAddressChange = columns.get(10);
        final List<String> addressLine1 = columns.get(11);
        final List<String> addressLine2 = columns.get(12);
        final List<String> city = columns.get(13);
        final List<String> state = columns.get(14);
        final List<String> zipCode = columns.get(15);
        final List<String> phoneNumber = columns.get(16);
        final List<String> dateOfBirth = columns.get(17);
        final List<String> terminationDate = columns.get(18);
        final List<String> ssn = columns.get(19);
        final List<String> positionType = columns.get(20);
        final List<String> termReason = columns.get(21);
        final List<String> statCommonCode = columns.get(22);
        final List<String> loaStartDate = columns.get(23);
        final List<String> loaEndDate = columns.get(24);
        final List<String> seniorityDate = columns.get(25);

        // Spot check for expected entries in each column
        Assertions.assertThat(lastName).contains("Madden");
        Assertions.assertThat(firstName).contains("Joseph");
        Assertions.assertThat(job).contains("Dispatcher");
        Assertions.assertThat(loc).contains("HDQ");
        Assertions.assertThat(status).contains("A");
        Assertions.assertThat(baseRate).contains("54.31", "0.00");
        Assertions.assertThat(effDate).contains("01/01/2020", "");
        Assertions.assertThat(employeeID).contains("00528111","00528112");
        Assertions.assertThat(hireDate).contains("04/02/1990");
        Assertions.assertThat(gender).contains("M");
        Assertions.assertThat(effAddressChange).contains("06/16/2022");
        Assertions.assertThat(addressLine1).contains("1234 LUV Dr");
        Assertions.assertThat(addressLine2).contains("Apt 123");
        Assertions.assertThat(city).contains("Dallas");
        Assertions.assertThat(state).contains("TX");
        Assertions.assertThat(zipCode).contains("75441");
        Assertions.assertThat(phoneNumber).contains("4692487779");
        Assertions.assertThat(dateOfBirth).contains("03/29/1951");
        Assertions.assertThat(terminationDate).contains("");
        Assertions.assertThat(ssn).contains("123456789");
        Assertions.assertThat(positionType).contains("FT");
        Assertions.assertThat(termReason).contains("");
        Assertions.assertThat(statCommonCode).contains("");
        Assertions.assertThat(loaStartDate).contains("");
        Assertions.assertThat(loaEndDate).contains("");
        Assertions.assertThat(seniorityDate).contains("01/01/2020");

        //Check sorting by employee id field
        Assertions.assertThat(employeeID.get(1)).isEqualTo("00528111");

        //Check the formatting of specific columns
        for (String eid : employeeID.subList(1, employeeID.size())) {
            Assertions.assertThat(eid).hasSize(8);
        }

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("INT5032b_TWU555Masterdata")
                .endsWith(".txt");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(26,40);
        filenameFormatter.parse(dateSubstring);
    }

}
