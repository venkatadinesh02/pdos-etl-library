package com.swacorp.pdos.etl.library.integration;

import com.opencsv.CSVParser;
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
import com.swacorp.pdos.etl.library.function.INT5078_Shoebox_ProjectName;
import com.swacorp.pdos.etl.library.model.EncryptionAttributes;
import com.swacorp.pdos.etl.library.model.FieldTransform;
import com.swacorp.pdos.etl.library.model.TransformMetadata;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static com.swacorp.pdos.etl.library.TestUtils.extractTransformLoad;
import static com.swacorp.pdos.etl.library.TestUtils.getColumnsFromRows;

@SpringJUnitConfig()
public class ExtractTransformLoadTest {

    private static final Pattern emailPattern = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern phoneNumberPattern = Pattern.compile("\\d{3}-\\d{3}-\\d{4}");
    private static final Pattern ssnPattern = Pattern.compile("\\d{3}-\\d{2}-\\d{4}");
    private static final Pattern expectedDateFormat = Pattern.compile("\\d{2}/\\d{2}/\\d{4}");

    @Test
    public void givenAConsumerRegistryEntryAndWorkerProfiles_whenETLIsCalled_thenExpectedOutputIsGenerated() throws IOException, DSLTransformException, DSLParseException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`out_`, FormatDate(`YYYYMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.csv`)",
                        FileType.FIXED_WIDTH,
                        FileDelimiter.PIPE,
                        "",
                        "UTC",
                        "00/00/0000",
                        NullFormat.BLANK,
                        SortingDirection.ASCENDING,
                        //Sort by a specific field - For INT5105, INT5126
                        "`fields[00].employeeID`",
                        "",
                        new ArrayList<>(),
                        StandardCharsets.UTF_8,
                        //Header row with field names - For INT5126, INT5105
                        "`employeeID|First Name|Middle Name|Position Time Type|Phone Number (Dashes)|" +
                                "Phone Number (Digits)|Code|Job Profile|Email|SSN|Change Date|Position Time Type Again|Address Line 2|" +
                                "Birth Date|Region|Passport Id|Partial ID|EmployeeId Joined|BP Reason|Is Full Time| First Business| " +
                                "Compensation Change Reason|Right Pad Emp ID|Left Pad Emp ID|Time Since|Shoebox Project|Shoebox Status`",
                        "",
                        new EncryptionAttributes(null, ""), false,
                        new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();

        //Employee # with leading "e" - For INT5107, INT5158
        transforms.add(new FieldTransform("fields[00].employeeID", "JoinWithDelimiter(`-`,`e`,$worker.personnelNumber)"));

        //Fixed width column - For INT5018
        transforms.add(new FieldTransform("fields[01].firstName", "FixedWidth(`#10`, $personalInformation.name.firstName)"));

        //Capitalized middle initial - For INT5036, INT5018
        transforms.add(new FieldTransform("fields[02].middleName", "CapitalizeFirstLetter(GetFirstCharacters(`#1`, $personalInformation.name.middleName))"));

        //2 character positionTimeType values - For INT5032b
        transforms.add(new FieldTransform("fields[03].PositionTimeType", "ReplaceIfMatch(ReplaceIfMatch($worker.additionalPositionData[0].positionTimeTypes[0], `FT`, `Full_time`), `PT`, `Part_time`)"));

        //10 digit phone number with dashes - INT5114, INT5127, INT5107, INT5158, INT5105
        transforms.add(new FieldTransform("fields[04].PhoneNumber (Dashes)", "FormatAsDashPhoneNumber(GetLastCharacters(`#10`,RemoveNonDigitCharacters($personalInformation.phoneDatas[0].formattedPhoneNumber)))"));

        //Phone number no dashes or spaces - For INT5032B
        transforms.add(new FieldTransform("fields[05].PhoneNumber","RemoveNonDigitCharacters($personalInformation.phoneDatas[0].formattedPhoneNumber)"));

        //Hard code field with "null" value - For INT5052A
        transforms.add(new FieldTransform("fields[06].code", "`null`"));

        //Left Justify - For 5032b
        transforms.add(new FieldTransform("fields[07].jobProfile", "RemoveLeadingWhiteSpace($worker.jobProfileID)"));

        //If missing email, then replace with employee#@wnco.com - For INT5018, INT5078, INT5052A
        transforms.add(new FieldTransform("fields[08].email", "IfMissingThenReplace($personalInformation.workEmailAddress[0].emailAddress, Join(`e`, $worker.personnelNumber, `@wnco.com`))"));

        //Format full SSN with dashes - For INT5114
        transforms.add(new FieldTransform("fields[09].SSN", "FormatAsSSN($personalInformation.identificationDatas[?(@.idtype == 'USA-SSN')].id)"));

        //Apply a specific format to a date  - For INT5017, INT5018, INT5078, INT5114, INT5052A, INT5127, INT5143
        transforms.add(new FieldTransform("fields[10].ChangeDate","FormatDate(`MM/dd/yyyy`, `America/Chicago`, `00/00/0000`, ^sourceSystemAttributes.sourceHeader.currentEffectiveTime)"));

        transforms.add(new FieldTransform("fields[11].positionType", "GetFirstCharacters(`#2`,ReplaceIfMatch(ReplaceIfMatch($worker.additionalPositionData[0].positionTimeTypes[0], `FT`, `Full_time`), `PT`, `Part_time`))"));

        //If not address line two then blank
        transforms.add(new FieldTransform("fields[12].email", "IfMissingThenReplace($personalInformation.homeAddresses[0].addressLineDatas[1].value, ``)"));

        //Apply a specific format to a date  - For INT5017, INT5018, INT5078, INT5114, INT5052A, INT5127, INT5143
        transforms.add(new FieldTransform("fields[13].birthDate","FormatDate(`MM/dd/yyyy`, `America/Chicago`, `00/00/0000`, ^personalInformation.birthDate)"));

        //Apply a specific format to a date  - For INT5017, INT5018, INT5078, INT5114, INT5052A, INT5127, INT5143
        transforms.add(new FieldTransform("fields[14].region","ConvertRegionName($personalInformation.homeAddresses[0].region)"));

        //Get a variable from an array with wildcards and matching
        transforms.add(new FieldTransform("fields[15].passportId", "$personalInformation.identificationDatas[?(@.identification == 'Passport')].id"));

        //Get a substring from another string
        transforms.add(new FieldTransform("fields[16].partialId", "GetSubString(`#2`, $worker.personnelNumber, `#5`)"));

        //Employee # with leading "e" - For INT5107, INT5158
        transforms.add(new FieldTransform("fields[17].joinedEmployeeId", "Join(`e`,$worker.personnelNumber)"));

        //Get business process reason
        transforms.add(new FieldTransform("fields[18].businessProcessReason",
                "GetBusinessProcessReason(GetMostRecentBPField(|transactionLogData.transactionLogEntries[*].businessProcessEventData, `businessProcessName`), " +
                        "GetMostRecentBPField(|transactionLogData.transactionLogEntries[*].businessProcessEventData, `businessProcessReasonCategoryText`), " +
                        "GetMostRecentBPField(|transactionLogData.transactionLogEntries[*].businessProcessEventData, `businessProcessReasonText`))"
        ));

        //Add a flag if is full time worker
        transforms.add(new FieldTransform("fields[19].fullTimeFlag", "IfMatchOrElse($worker.additionalPositionData[0].positionTimeTypes[0], `Y`, `Full_time`, `N`)"));

        //Select first business Process name from worker
        transforms.add(new FieldTransform("fields[20].firstBusinessProcess", "GetFirstFieldFromArray(|transactionLogData.transactionLogEntries[*].businessProcessEventData, `businessProcessName`)"));

        //Replace a string inside of parameter with another string
        transforms.add(new FieldTransform("fields[21].compensationChangeReason", "ReplaceString(`_`, $compensations.compensationDataEntries[0].compensationChangeReason, ` `)"));

        //Right pad with characters
        transforms.add(new FieldTransform("fields[22].employeeIDRightPad", "RightPad(`#10`, $worker.personnelNumber, `-`)"));

        //Left pad with characters
        transforms.add(new FieldTransform("fields[23].employeeIDLeftPad", "LeftPad(`#10`, $worker.personnelNumber, `-`)"));

        // Time since a date
        transforms.add(new FieldTransform("fields[24].timeSince", "TimeSince(^sourceSystemAttributes.sourceHeader.currentEffectiveTime, `YEARS`)"));

        // Shoebox Project: For INT5078
        transforms.add(new FieldTransform("fields[25].shoeboxProjectName", "INT5078_Shoebox_ProjectName($worker.supervisoryOrganization.department.name, $worker.positionTitle, $worker.supervisoryOrganization.organizationData.primaryBusinessSiteReference, $worker.jobProfileID)"));

        // Shoebox Status: For INT5078
        transforms.add(new FieldTransform("fields[25].shoeboxStatus", "INT5078_Shoebox_Status($worker.supervisoryOrganization.department.name, $worker.personnelStatusCode)"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker1.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker2.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker3.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker4.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker5.json"));

        final Input input = new Input(inputDocuments, transforms, transformMetadata);
        final OutputResponse response = extractTransformLoad(input);

        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final CSVParser csvParser = new CSVParserBuilder().withSeparator('|').build();
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output)).withCSVParser(csvParser).build();
        final List<String[]> rows = reader.readAll();

        final List<List<String>> columns = getColumnsFromRows(rows, true);
        final List<String> employeeIds = columns.get(0);
        final List<String> firstNames = columns.get(1);
        final List<String> middleInitials = columns.get(2);
        final List<String> positionTimeTypes = columns.get(3);
        final List<String> phoneNumbersDashes = columns.get(4);
        final List<String> phoneNumbers = columns.get(5);
        final List<String> code = columns.get(6);
        final List<String> jobProfiles = columns.get(7);
        final List<String> emails = columns.get(8);
        final List<String> SSNs = columns.get(9);
        final List<String> changeDates = columns.get(10);
        final List<String> posTimeTypes = columns.get(11);
        final List<String> email = columns.get(12);
        final List<String> birthDate = columns.get(13);
        final List<String> regions = columns.get(14);
        final List<String> passportId = columns.get(15);
        final List<String> partialId = columns.get(16);
        final List<String> joinedIds = columns.get(17);
        final List<String> BPReason = columns.get(18);
        final List<String> fullTimeFlag = columns.get(19);
        final List<String> firstBPName = columns.get(20);
        final List<String> reasons = columns.get(21);
        final List<String> rightPaddedFirstName = columns.get(22);
        final List<String> leftPaddedFirstName = columns.get(23);
        final List<String> timeSince = columns.get(24);
        final List<String> shoeboxProjectName = columns.get(25);
        final List<String> shoeboxStatus = columns.get(26);

        //Assertions
        employeeIds.forEach(n -> Assertions.assertThat(n).startsWith("e"));
        firstNames.forEach(n -> Assertions.assertThat(n.length()).isEqualTo(10));
        middleInitials.forEach(n -> Assertions.assertThat(n.length()).isLessThanOrEqualTo(1));
        positionTimeTypes.forEach(n -> Assertions.assertThat(n).isIn("FT", "PT"));
        phoneNumbersDashes.forEach(n -> { if (!n.equals("")) Assertions.assertThat(n).matches(phoneNumberPattern);});
        phoneNumbers.forEach(n -> {if (!n.equals("")) Assertions.assertThat(StringUtils.isNumeric(n)).isTrue();});
        code.forEach(n -> Assertions.assertThat(n).isEqualTo("null"));
        jobProfiles.forEach(n -> Assertions.assertThat(StringUtils.containsWhitespace(n)).isFalse());
        emails.forEach(n -> Assertions.assertThat(n).matches(emailPattern));
        SSNs.forEach(n -> Assertions.assertThat(n).matches(ssnPattern));
        changeDates.forEach(n -> Assertions.assertThat(n).matches(expectedDateFormat));
        posTimeTypes.forEach(n -> Assertions.assertThat(n).isIn("FT", "PT"));
        email.forEach(n-> Assertions.assertThat(n).isNotNull());
        birthDate.forEach(n -> Assertions.assertThat(n).matches(expectedDateFormat));
        regions.forEach(n -> Assertions.assertThat(n.length()).isEqualTo(2));
        Assertions.assertThat(passportId.size()).isEqualTo(5);
        partialId.forEach(n -> Assertions.assertThat(n.length()).isEqualTo(3));
        joinedIds.forEach(n -> Assertions.assertThat(n).startsWith("e"));
        Assertions.assertThat(BPReason.size()).isEqualTo(5);
        fullTimeFlag.forEach(n -> Assertions.assertThat(n.length()).isEqualTo(1));
        Assertions.assertThat(firstBPName.size()).isEqualTo(5);
        reasons.forEach(n -> Assertions.assertThat(n.contains("_")).isFalse());
        rightPaddedFirstName.forEach(n -> Assertions.assertThat(n).endsWith("-"));
        leftPaddedFirstName.forEach(n -> Assertions.assertThat(n).startsWith("-"));
        rightPaddedFirstName.forEach(n -> Assertions.assertThat(n).hasSize(10));
        leftPaddedFirstName.forEach(n -> Assertions.assertThat(n).hasSize(10));
        timeSince.forEach(n -> Assertions.assertThat(Long.parseLong(n)).isGreaterThanOrEqualTo(0L));
        shoeboxProjectName.forEach(n -> Assertions.assertThat(n).isEqualTo("HDQ"));
        Assertions.assertThat(shoeboxStatus).contains("A", "I");
    }
}
