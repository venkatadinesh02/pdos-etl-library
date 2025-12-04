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
class INT5050_Tech_Ops {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.COMMA;

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForTechOps_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5050_Tech_Ops_data_`, FormatDate(`yyyyMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.csv`)",
                        FileType.CSV,
                        FILE_DELIMITER,
                        "yyyy-MM-dd",
                        "UTC",
                        "NULL",
                        NullFormat.BLANK,
                        SortingDirection.ASCENDING,
                        "`fields[04].Last_Name__c`",
                        "",
                        new ArrayList<>(),
                        StandardCharsets.UTF_8,
                        "`Employee_ID__c,Status__c,First_Name__c,Middle_Initial__c,Last_Name__c,Nickname__c,Work_Email__c,Leader_Name__c,Leader_EID__c,Worker_Type__c,Cost_Center__c,Work_Location__c,Department_Code__c,Department_Desc__c,Org_Unit__c,Org_Code__c,Mgmt_Level__c,Job_Title__c,Job_Title_Code__c,Company__c,Original_Hire_Date__c,Contract_Start_Date__c,Contract_End_Date__c,BP_Name__c,BP_Completion_Date__c,Employee_Retirement_Date__c,Employee_Termination_Date__c,Last_Hire_Date__c`",
                        "",
                        new EncryptionAttributes(null, ""),
                        false,
                        new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[00].Employee_ID__c","Join(IfMissingThenReplace(GetFirstCharacters(`#1`,$worker.userId), `e`), $worker.personnelNumber)"));
        transforms.add(new FieldTransform("fields[01].Status__c","IfMissingThenReplace($worker.personnelStatusCode, `T`)"));
        transforms.add(new FieldTransform("fields[02].First_Name__c","$personalInformation.name.firstName"));
        transforms.add(new FieldTransform("fields[03].Middle_Initial__c","IfMissingThenReplace(GetFirstCharacters(`#1`, $personalInformation.name.middleName), ``)"));
        transforms.add(new FieldTransform("fields[04].Last_Name__c","$personalInformation.name.lastName"));
        transforms.add(new FieldTransform("fields[05].Nickname__c","IfMissingThenReplace($personalInformation.nickname.firstName, ``)"));
        transforms.add(new FieldTransform("fields[06].Work_Email__c","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter(IfMissingThenReplace($worker.workerType, IfMatchOrElse(GetFirstCharacters(`#1`,$worker.userId), `contractor` , `x`, `employee`))), $personalInformation.workEmailAddress.emailAddress, `Employee`, $personalInformation.personalEmailAddress.emailAddress), ``)"));
        transforms.add(new FieldTransform("fields[07].Leader_Name__c","$worker.leaderData[0].supervisorName"));
        transforms.add(new FieldTransform("fields[08].Leader_EID__c","$worker.leaderData[0].supervisorID"));
        transforms.add(new FieldTransform("fields[09].Worker_Type__c","CapitalizeFirstLetter(IfMissingThenReplace($worker.workerType, IfMatchOrElse(GetFirstCharacters(`#1`,$worker.userId), `contractor` , `x`, `employee`)))"));
        transforms.add(new FieldTransform("fields[10].Cost_Center__c","IfMissingThenReplace($worker.costCenter.organization, ``)"));
        transforms.add(new FieldTransform("fields[11].Work_Location__c","IfMissingThenReplace($worker.workLocationCodeDescription, `N/A`)"));
        transforms.add(new FieldTransform("fields[12].Department_Code__c","IfMissingThenReplace($worker.supervisoryOrganization.department.code, `N/A`)"));
        transforms.add(new FieldTransform("fields[13].Department_Desc__c","IfMissingThenReplace($worker.supervisoryOrganization.department.name, ``)"));
        transforms.add(new FieldTransform("fields[14].Org_Unit__c","IfMissingThenReplace($worker.supervisoryOrganization.organizationName, ``)"));
        transforms.add(new FieldTransform("fields[15].Org_Code__c","IfMissingThenReplace($worker.supervisoryOrganization.organization, ``)"));
        transforms.add(new FieldTransform("fields[16].Mgmt_Level__c","IfMatchOrElse(CapitalizeFirstLetter(IfMissingThenReplace($worker.workerType, IfMatchOrElse(GetFirstCharacters(`#1`,$worker.userId), `contractor` , `x`, `employee`))), $worker.additionalPositionData[0].managementLevel, `Employee`, IfMatchOrElse(IfNotRegexStringReturnEmptyString(`((?i)Supervisor(?-i))`, $worker.positionTitle), `Supervisor`, `Supervisor`, IfMatchOrElse(IfNotRegexStringReturnEmptyString(`((?i)INTL Station Manager(?-i))`, $worker.positionTitle), `Manager`, `INTL Station Manager`, IfMatchOrElse(IfNotRegexStringReturnEmptyString(`((?i)Supv(?-i))`, $worker.positionTitle), `Supervisor`, `Supv`, IfMatchOrElse(IfNotRegexStringReturnEmptyString(`((?i)Mgr(?-i))`, $worker.positionTitle), `Manager`, `Mgr`, `Individual_Contributor`)))))"));
        transforms.add(new FieldTransform("fields[17].Job_Title__c","IfMissingThenReplace($worker.positionTitle, `N/A`)"));
        transforms.add(new FieldTransform("fields[18].Job_Title_Code__c","IfMissingThenReplace($worker.jobProfileID, `N/A`)"));
        transforms.add(new FieldTransform("fields[19].Company__c","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter(GetFirstCharacters(`#1`,$worker.userId)), `Southwest Airlines Co.`, `E`, $sourceSystemAttributes.swaContractorFields.company), `N/A`)"));
        transforms.add(new FieldTransform("fields[20].Original_Hire_Date__c","IfMatchOrElse(CapitalizeFirstLetter(GetFirstCharacters(`#1`,$worker.userId)), ^sourceSystemAttributes.swaContractorFields.swaContractorStartDate, `X`, $worker.originalHireDate)"));
        transforms.add(new FieldTransform("fields[21].Contract_Start_Date__c","IfMissingThenReplace(FixedWidth(`#10`,FormatDate(`yyyy-MM-dd`, `America/Chicago`, ``,^sourceSystemAttributes.swaContractorFields.swaContractorStartDate)), ``)"));
        transforms.add(new FieldTransform("fields[22].Contract_End_Date__c","IfMissingThenReplace(FixedWidth(`#10`,FormatDate(`yyyy-MM-dd`, `America/Chicago`, ``,^sourceSystemAttributes.swaContractorFields.swaContractorExpirationDate)), ``)"));
        transforms.add(new FieldTransform("fields[23].BP_Name__c","IfMissingThenReplace(GetMostRecentBPField(|transactionLogData.transactionLogEntries[*].businessProcessEventData, `businessProcessName`), ``)"));
        transforms.add(new FieldTransform("fields[24].BP_Completion_Date__c","IfMissingThenReplace(GetMostRecentBPField(|transactionLogData.transactionLogEntries[*].businessProcessEventData, `completedDateTime`), ``)"));
        transforms.add(new FieldTransform("fields[25].Employee_Retirement_Date__c","IfMissingThenReplace(^sourceSystemAttributes.status.retirementDate, ``)"));
        transforms.add(new FieldTransform("fields[26].Employee_Termination_Date__c","IfMatchOrElse(CapitalizeFirstLetter(GetFirstCharacters(`#1`,$worker.userId)), ^worker.terminationDate, `E`, ``)"));
        transforms.add(new FieldTransform("fields[27].Last_Hire_Date__c","IfMatchOrElse(CapitalizeFirstLetter(GetFirstCharacters(`#1`,$worker.userId)), ^sourceSystemAttributes.swaContractorFields.swaContractorStartDate, `X`, ^worker.continuousServiceDate)"));


        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker21.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker22.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker23.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker24.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("contractors/contractor4.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("contractors/contractor5.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("contractors/contractor3.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("contractors/contractor6.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("contractors/contractor7.json"));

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
        final List<String> Employee_ID__c = columns.get(0);
        final List<String> Status__c = columns.get(1);
        final List<String> First_Name__c = columns.get(2);
        final List<String> Middle_Initial__c = columns.get(3);
        final List<String> Last_Name__c = columns.get(4);
        final List<String> Nickname__c = columns.get(5);
        final List<String> Work_Email__c = columns.get(6);
        final List<String> Leader_Name__c = columns.get(7);
        final List<String> Leader_EID__c = columns.get(8);
        final List<String> Worker_Type__c = columns.get(9);
        final List<String> Cost_Center__c = columns.get(10);
        final List<String> Work_Location__c = columns.get(11);
        final List<String> Department_Code__c = columns.get(12);
        final List<String> Department_Desc__c = columns.get(13);
        final List<String> Org_Unit__c = columns.get(14);
        final List<String> Org_Code__c = columns.get(15);
        final List<String> Mgmt_Level__c = columns.get(16);
        final List<String> Job_Title__c = columns.get(17);
        final List<String> Job_Title_Code__c = columns.get(18);
        final List<String> Company__c = columns.get(19);
        final List<String> Original_Hire_Date__c = columns.get(20);
        final List<String> Contract_Start_Date__c = columns.get(21);
        final List<String> Contract_End_Date__c = columns.get(22);
        final List<String> BP_Name__c = columns.get(23);
        final List<String> BP_Completion_Date__c = columns.get(24);
        final List<String> Employee_Retirement_Date__c = columns.get(25);
        final List<String> Employee_Termination_Date__c = columns.get(26);
        final List<String> Last_Hire_Date__c = columns.get(27);


        // Spot check for expected entries in each column, check for multiple values when complex transformation

        Assertions.assertThat(Employee_ID__c).contains("e454545", "x11000", "e774400", "x11022","e774401", "x11023", "x11024", "e123456", "x10013");
        Assertions.assertThat(Status__c).contains("L", "T", "C");
        Assertions.assertThat(First_Name__c).contains("Sandra", "Jack", "Cole", "David", "John");
        Assertions.assertThat(Middle_Initial__c).contains("A", "C", "B", "C");
        Assertions.assertThat(Last_Name__c).contains("Dee", "Green", "Broderick", "Brown", "Tennant");
        Assertions.assertThat(Nickname__c).contains("Sandy", "Jack", "David", "Jack");
        Assertions.assertThat(Work_Email__c).contains("worker22@wncoexample.com", "worker23@wncoexample.com", "contractor5@makecor.com", "contrator6@makecor.com", "contrator7@makecor.com", "worker21@wncoexample.com", "contractor4@makecor.com", "contractor3@makecor.com");
        Assertions.assertThat(Leader_Name__c).contains("M Burns", "Haq, Wahaj", "Michael Slow", "Haq, Wahaj", "Very Slow");
        Assertions.assertThat(Leader_EID__c).contains("81897", "10010", "090909", "10010", "090901");
        Assertions.assertThat(Worker_Type__c).contains("Employee", "Contractor");
        Assertions.assertThat(Cost_Center__c).contains("12000", "35001", "12011", "35001", "12012");
        Assertions.assertThat(Work_Location__c).contains("SF-Headquarters-SMP", "HDQ", "N/A", "HDQ");
        Assertions.assertThat(Department_Code__c).contains("09", "96", "N/A", "96");
        Assertions.assertThat(Department_Desc__c).contains("Power Plant", "Technology", "", "Conversion Term", "", "Technology", "", "Technology", "Technology");
        Assertions.assertThat(Org_Unit__c).contains("PWM Station", "", "", "");
        Assertions.assertThat(Org_Code__c).contains("O-50224187", "", "", "");
        Assertions.assertThat(Mgmt_Level__c).contains("Supervisor_Team_Lead", "Supervisor", "Supervisor Team Lead", "Individual_Contributor", "Manager", "");
        Assertions.assertThat(Mgmt_Level__c.stream().filter(s -> s.equals("Supervisor") || s.equals("Manager")).count()).isEqualTo(4);
        Assertions.assertThat(Job_Title__c).containsExactly("N/A", "N/A", "Customer Relations Representative", "Customer Relations Representative Supv", "Customer Relations Representative Mgr", "Nasa Safety Inspector", "Customer Relations Supervisor Representative", "INTL Station Manager", "N/A");
        Assertions.assertThat(Job_Title_Code__c).containsExactly("N/A", "N/A", "N/A", "N/A", "N/A", "28B", "X52A", "X52A", "N/A");
        Assertions.assertThat(Company__c).contains("Southwest Airlines Co.", "MAKE Corporation", "Southwest Airlines Co.", "MAKE Corporation");
        Assertions.assertThat(Original_Hire_Date__c).contains("2019-04-08", "2021-08-09", "2015-04-08", "2021-08-09", "2015-04-09");
        Assertions.assertThat(Contract_Start_Date__c).contains("", "2021-08-09", "", "2021-08-09");
        Assertions.assertThat(Contract_End_Date__c).contains("", "2022-09-09", "", "2022-09-09");
        Assertions.assertThat(BP_Name__c).contains("Data Changes", "", "Data Changes", "");
        Assertions.assertThat(BP_Completion_Date__c).contains("2020-10-24T19:30:34.825-07:00", "", "2020-10-24T19:30:34.825-07:00", "");
        Assertions.assertThat(Employee_Retirement_Date__c).contains("1900-01-01", "1900-02-01", "1901-01-04", "2000-01-01");
        Assertions.assertThat(Employee_Termination_Date__c).contains("1900-01-01", "1940-01-01");
        Assertions.assertThat(Last_Hire_Date__c).contains("2021-08-09", "2021-09-09", "2022-08-09", "2021-08-10", "2021-10-09", "2019-04-08", "2019-04-09", "2020-04-09", "2022-04-08");

//        Check sorting by last name field
        Assertions.assertThat(Last_Name__c.get(0)).isEqualTo("Broderick");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5050_Tech_Ops_data_")
                .endsWith(".csv");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(27,41);
        filenameFormatter.parse(dateSubstring);
    }

}