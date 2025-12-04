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
class INT5183_ESC_SAP {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.COMMA;

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForESC_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata(
                        "Join(`TEST_INT5183_ESCdata_`, FormatDate(`yyyyMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.csv`)",
                        FileType.CSV,
                        FILE_DELIMITER,
                        "yyyy-MM-dd",
                        "UTC",
                        NullFormat.NUMBER_SIGN_N_FORWARD_SLASH_A.getPlaceholder(),
                        NullFormat.NUMBER_SIGN_N_FORWARD_SLASH_A,
                        SortingDirection.ASCENDING,
                        "`fields[00].Base_Employee_ID__c`",
                        "",
                        new ArrayList<>(),
                        StandardCharsets.UTF_8,
                        "`Base_Employee_ID__c,FirstName,MiddleName,LastName,Suffix,SWACM_Preferred_Name__c,SWACM_Gender__c,Email,SWACM_Personal_Email__c,Phone,MobilePhone,Title,Department,SWACM_Manager_ID__c,SWACM_Manager_Name__c,SWACM_MGMT_Level__c,SWACM_Name_of_Employee_Group__c,SWACM_Is_Manager__c,SWACM_Personnel_Area__c,SWACM_Personnel_Area_Description__c,SWACM_Employee_Sub_Group__c,SWACM_Employee_Sub_Group_Description__c,SWACM_Work_State__c,SWACM_Work_Zip__c,Base_Hire_Date__c,SWACM_Union_Code__c,SWACM_Union_Name__c,SWACM_Position_Title__c,SWACM_Last_Day_of_work__c,SWACM_Customer_Specific_Employee_Status__c,SWACM_cvab_adjusted_step_date__c,MailingStreet,MailingCity,MailingStateCode,MailingPostalCode,MailingCountryCode,SWA_Race__c,SWA_airTran_conversion_date__c,SWA_Mail_Code__c,Birthdate,SWA_OJI_Date__c,SWA_Deceased__c,SWA_LOA_Reason__c,SWA_Original_Hire_Date__c,SWACM_Job_Title_Effective_Date__c,Base_Termination_Date_del__c`",
                        "",
                        new EncryptionAttributes(null, ""),
                        false,
                        new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[00].Base_Employee_ID__c","Join(IfMatchOrElse(ReplaceIfMatch(ReplaceIfMatch($worker.personnelStatusCode, `r`, `R`), `r`, `S`), `r`,`r`,`e`), $worker.personnelNumber)"));
        transforms.add(new FieldTransform("fields[01].FirstName","$personalInformation.name.firstName"));
        transforms.add(new FieldTransform("fields[02].MiddleName","$personalInformation.name.middleName"));
        transforms.add(new FieldTransform("fields[03].LastName","$personalInformation.name.lastName"));
        transforms.add(new FieldTransform("fields[04].Suffix","$personalInformation.name.socialSuffix"));
        transforms.add(new FieldTransform("fields[05].SWACM_Preferred_Name__c","$personalInformation.nickname.firstName"));
        transforms.add(new FieldTransform("fields[06].SWACM_Gender__c","$eeocInformation.genderDescription"));
        transforms.add(new FieldTransform("fields[07].Email","$personalInformation.workEmailAddress.emailAddress"));
        transforms.add(new FieldTransform("fields[08].SWACM_Personal_Email__c","$personalInformation.personalEmailAddress.emailAddress"));
        transforms.add(new FieldTransform("fields[09].Phone", "IfMissingThenReplace($worker.workPhoneData[?(@.isPrimary==true)].formattedPhoneNumber,`$#N/A`)"));
        transforms.add(new FieldTransform("fields[10].MobilePhone","IfMissingThenReplace($personalInformation.phoneData[?(@.isPrimary==true)].formattedPhoneNumber,`$#N/A`)"));
        transforms.add(new FieldTransform("fields[11].Title","$worker.additionalPositionData[?(@.primaryPosition==true)].jobProfileData.jobTitle"));
        transforms.add(new FieldTransform("fields[12].Department","IfMissingThenReplace($worker.supervisoryOrganization.department.name, IfMissingThenReplace($worker.supervisoryOrganization.organizationData.additionalInformation.name, $worker.supervisoryOrganization.department.code))"));
        transforms.add(new FieldTransform("fields[13].SWACM_Manager_ID__c","ReplaceIfMatch(Join(`e`,$worker.leaderData[0].supervisorID), `$#N/A`, `e`)"));
        transforms.add(new FieldTransform("fields[14].SWACM_Manager_Name__c,","$worker.leaderData[0].supervisorName"));
        transforms.add(new FieldTransform("fields[15].SWACM_MGMT_Level__c","Join(Join($sourceSystemAttributes.additionalInformation.employeeTypeCode, `-`), $sourceSystemAttributes.additionalInformation.employeeType)"));
        transforms.add(new FieldTransform("fields[16].SWACM_Name_of_Employee_Group__c","$sourceSystemAttributes.additionalInformation.employeeType"));
        transforms.add(new FieldTransform("fields[17].SWACM_Is_Manager__c", "IfMatchOrElse(ReplaceIfMatch(ReplaceIfMatch(ReplaceIfMatch($sourceSystemAttributes.additionalInformation.employeeTypeCode, `True`, `E`), `True`, `F`), `True`, `G`), `True`, `True`, `False`)"));
        transforms.add(new FieldTransform("fields[18].SWACM_Personnel_Area__c","$worker.workLocationCode"));
        transforms.add(new FieldTransform("fields[19].SWACM_Personnel_Area_Description__c","$worker.workLocationDescription"));
        transforms.add(new FieldTransform("fields[20].SWACM_Employee_Sub_Group__c","$sourceSystemAttributes.additionalInformation.positionTimeTypeCode"));
        transforms.add(new FieldTransform("fields[21].SWACM_Employee_Sub_Group_Description__c","ReplaceString(`_`, $sourceSystemAttributes.additionalInformation.positionTimeTypeDescription, ` `)"));
        transforms.add(new FieldTransform("fields[22].SWACM_Work_State__c","$worker.additionalPositionData[?(@.primaryPosition==true)].businessSiteRegionDescription"));
        transforms.add(new FieldTransform("fields[23].SWACM_Work_Zip__c","$worker.additionalPositionData[?(@.primaryPosition==true)].businessSitePostalCode"));
        transforms.add(new FieldTransform("fields[24].Base_Hire_Date__c","^worker.continuousServiceDate"));
        transforms.add(new FieldTransform("fields[25].SWACM_Union_Code__c","$sourceSystemAttributes.additionalInformation.unionMembershipType"));
        transforms.add(new FieldTransform("fields[26].SWACM_Union_Name__c","$sourceSystemAttributes.additionalInformation.unionMembership"));
        transforms.add(new FieldTransform("fields[27].SWACM_Position_Title__c","$worker.additionalPositionData[?(@.primaryPosition==true)].businessTitle"));
        transforms.add(new FieldTransform("fields[28].SWACM_Last_Day_of_work__c","^sourceSystemAttributes.leaveOfAbsences[0].leaveLastDayOfWork"));
        transforms.add(new FieldTransform("fields[29].SWACM_Customer_Specific_Employee_Status__c","ReplaceIfMatch(ConvertHCMWorkerStatusCodeOrDescription($worker.personnelStatusCode), `LOA`, `Inactive`)"));
        transforms.add(new FieldTransform("fields[30].SWACM_cvab_adjusted_step_date__c","^sourceSystemAttributes.additionalInformation.adjustedStepDate"));
        transforms.add(new FieldTransform("fields[31].MailingStreet","JoinWithDelimiter(` `, $personalInformation.homeAddresses[?(@.isPrimary==true)].addressLineDatas[?(@.label=='Address Line 1')].value, $personalInformation.homeAddresses[?(@.isPrimary==true)].addressLineDatas[?(@.label=='Address Line 2')].value)"));
        transforms.add(new FieldTransform("fields[32].MailingCity","$personalInformation.homeAddresses[?(@.isPrimary==true)].municipality"));
        transforms.add(new FieldTransform("fields[33].MailingStateCode","ConvertRegionName($personalInformation.homeAddresses[?(@.isPrimary==true)].region)"));
        transforms.add(new FieldTransform("fields[34].MailingPostalCode","$personalInformation.homeAddresses[?(@.isPrimary==true)].postalCode"));
        transforms.add(new FieldTransform("fields[35].MailingCountryCode","$personalInformation.homeAddresses[?(@.isPrimary==true)].country"));
        transforms.add(new FieldTransform("fields[36].SWA_Race__c","RemoveLeadingWhiteSpace(ReplaceString(`USA`, ReplaceString(`_`, $eeocInformation.ethnicities[0].ethnicityCode, ` `), ``))"));
        transforms.add(new FieldTransform("fields[37].SWA_airTran_conversion_date__c","^sourceSystemAttributes.status.companyServiceDate"));
        transforms.add(new FieldTransform("fields[38].SWA_Mail_Code__c","$sourceSystemAttributes.additionalInformation.mailCode"));
        transforms.add(new FieldTransform("fields[39].Birthdate","^personalInformation.birthDate"));
        transforms.add(new FieldTransform("fields[40].SWA_OJI_Date__c","^sourceSystemAttributes.additionalInformation.injuryDate"));
        transforms.add(new FieldTransform("fields[41].SWA_Deceased__c","IfMatchOrElse(IfMissingThenReplace(^sourceSystemAttributes.additionalInformation.dateOfDeath, `No`), `No`, `No`, `Yes`)"));
        transforms.add(new FieldTransform("fields[42].SWA_LOA_Reason__c","RemoveGivenCharacters(`[^a-zA-Z ]`, ReplaceString(`_`, $sourceSystemAttributes.leaveOfAbsences[0].leaveOfAbsenceType, ` `))"));
        transforms.add(new FieldTransform("fields[43].SWA_Original_Hire_Date__c","^worker.originalHireDate"));
        transforms.add(new FieldTransform("fields[44].SWACM_Job_Title_Effective_Date__c","^worker.additionalPositionData[?(@.primaryPosition==true)].effectiveDate"));
        transforms.add(new FieldTransform("fields[45].Base_Termination_Date_del__c","^worker.terminationDate"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("sap_employees/employee1.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("sap_employees/employee2.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("sap_employees/employee3.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("sap_employees/employee4.json"));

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
        final List<String> Base_Employee_ID__c = columns.get(0);
        final List<String> FirstName = columns.get(1);
        final List<String> MiddleName = columns.get(2);
        final List<String> LastName = columns.get(3);
        final List<String> Suffix = columns.get(4);
        final List<String> SWACM_Preferred_Name__c = columns.get(5);
        final List<String> SWACM_Gender__c = columns.get(6);
        final List<String> Email = columns.get(7);
        final List<String> SWACM_Personal_Email__c = columns.get(8);
        final List<String> Phone = columns.get(9);
        final List<String> MobilePhone = columns.get(10);
        final List<String> Title = columns.get(11);
        final List<String> Department = columns.get(12);
        final List<String> SWACM_Manager_ID__c = columns.get(13);
        final List<String> SWACM_Manager_Name__c = columns.get(14);
        final List<String> SWACM_MGMT_Level__c = columns.get(15);
        final List<String> SWACM_Name_of_Employee_Group__c = columns.get(16);
        final List<String> SWACM_Is_Manager__c = columns.get(17);
        final List<String> SWACM_Personnel_Area__c = columns.get(18);
        final List<String> SWACM_Personnel_Area_Description__c = columns.get(19);
        final List<String> SWACM_Employee_Sub_Group__c = columns.get(20);
        final List<String> SWACM_Employee_Sub_Group_Description__c = columns.get(21);
        final List<String> SWACM_Work_State__c = columns.get(22);
        final List<String> SWACM_Work_Zip__c = columns.get(23);
        final List<String> Base_Hire_Date__c = columns.get(24);
        final List<String> SWACM_Union_Code__c = columns.get(25);
        final List<String> SWACM_Union_Name__c = columns.get(26);
        final List<String> SWACM_Position_Title__c = columns.get(27);
        final List<String> SWACM_Last_Day_of_work__c = columns.get(28);
        final List<String> SWACM_Customer_Specific_Employee_Status__c = columns.get(29);
        final List<String> SWACM_cvab_adjusted_step_date__c = columns.get(30);
        final List<String> MailingStreet = columns.get(31);
        final List<String> MailingCity = columns.get(32);
        final List<String> MailingStateCode = columns.get(33);
        final List<String> MailingPostalCode = columns.get(34);
        final List<String> MailingCountryCode = columns.get(35);
        final List<String> SWA_Race__c = columns.get(36);
        final List<String> SWA_airTran_conversion_date__c = columns.get(37);
        final List<String> SWA_Mail_Code__c = columns.get(38);
        final List<String> Birthdate = columns.get(39);
        final List<String> SWA_OJI_Date__c = columns.get(40);
        final List<String> SWA_Deceased__c = columns.get(41);
        final List<String> SWA_LOA_Reason__c = columns.get(42);
        final List<String> SWA_Original_Hire_Date__c = columns.get(43);
        final List<String> SWACM_Job_Title_Effective_Date__c = columns.get(44);
        final List<String> Base_Termination_Date_del__c = columns.get(45);

        // Spot check for expected entries in each column, check for multiple values when complex transformation
        Assertions.assertThat(Base_Employee_ID__c).contains("e1001981", "e2000000");
        Assertions.assertThat(FirstName).contains("Veronica", "Sandra");
        Assertions.assertThat(MiddleName).contains("Anne", "Lianne");
        Assertions.assertThat(LastName).contains("Mars", "Dee");
        Assertions.assertThat(Suffix).contains("Jr", "#N/A");
        Assertions.assertThat(SWACM_Preferred_Name__c).contains("Roni", "Sandy");
        Assertions.assertThat(SWACM_Gender__c).contains("Female");
        Assertions.assertThat(Email).contains("sandra.dee@wncoexample.com", "veronica.mars@wncoexample.com");
        Assertions.assertThat(SWACM_Personal_Email__c).contains("vmars@example.com", "sdee@example.com");
        Assertions.assertThat(Phone).contains("+1 (469) 2587978", "+1 (469) 2587977");
        Assertions.assertThat(MobilePhone).contains("+1 (469) 2587978", "+1 (469) 6008000");
        Assertions.assertThat(Title).contains("Station Services Specialist");
        Assertions.assertThat(Department).contains("Department Name of Employee 1", "03", "Division Name of Employee 4", "Division Name of Employee 2");
        Assertions.assertThat(SWACM_Manager_ID__c).contains("e81897");
        Assertions.assertThat(SWACM_Manager_Name__c).contains("Lawrence Kleinman", "M Burns");
        Assertions.assertThat(SWACM_MGMT_Level__c).contains("E-Executive", "D-Regular");
        Assertions.assertThat(SWACM_Name_of_Employee_Group__c).contains("Executive", "Regular");
        Assertions.assertThat(SWACM_Is_Manager__c).contains("False", "True");
        Assertions.assertThat(SWACM_Personnel_Area__c).contains("SMP", "HDQ");
        Assertions.assertThat(SWACM_Personnel_Area_Description__c).contains("Conversion", "Airport");
        Assertions.assertThat(SWACM_Employee_Sub_Group__c).contains("01","02");
        Assertions.assertThat(SWACM_Employee_Sub_Group_Description__c).contains("Full time","Hourly");
        Assertions.assertThat(SWACM_Work_State__c).contains("CA");
        Assertions.assertThat(SWACM_Work_Zip__c).contains("04102");
        Assertions.assertThat(Base_Hire_Date__c).contains("2019-04-09");
        Assertions.assertThat(SWACM_Union_Code__c).contains("04");
        Assertions.assertThat(SWACM_Union_Name__c).contains("Res/CSA Agents - IAM (04)");
        Assertions.assertThat(SWACM_Position_Title__c).contains("Customer Service Supervisor II");
        Assertions.assertThat(SWACM_Last_Day_of_work__c).contains("1900-01-01");
        Assertions.assertThat(SWACM_Customer_Specific_Employee_Status__c).contains("Active", "LOA");
        Assertions.assertThat(SWACM_cvab_adjusted_step_date__c).contains("2019-04-08");
        Assertions.assertThat(MailingStreet).contains("1370 Sunset Cliffs Blvd Suite 3", "742 Evergreen Terrace Apt #1");
        Assertions.assertThat(MailingCity).contains("San Diego", "Dallas");
        Assertions.assertThat(MailingStateCode).contains("CA", "TX");
        Assertions.assertThat(MailingPostalCode).contains("75244", "75000");
        Assertions.assertThat(MailingCountryCode).contains("US", "US");
        Assertions.assertThat(SWA_Race__c).contains("White", "Hispanic Or Latino");
        Assertions.assertThat(SWA_airTran_conversion_date__c).contains("1900-01-01");
        Assertions.assertThat(SWA_Mail_Code__c).contains("01", "08");
        Assertions.assertThat(Birthdate).contains("1987-08-22", "1956-12-05");
        Assertions.assertThat(SWA_OJI_Date__c).contains("2021-01-01");
        Assertions.assertThat(SWA_Deceased__c).contains("No", "Yes");
        Assertions.assertThat(SWA_LOA_Reason__c).contains("Military Caregiver");
        Assertions.assertThat(SWA_Original_Hire_Date__c).contains("2019-04-08");
        Assertions.assertThat(SWACM_Job_Title_Effective_Date__c).contains("2020-08-13", "2020-11-13");
        Assertions.assertThat(Base_Termination_Date_del__c).contains("1900-01-01", "1900-01-02");

        //Check the formatting of specific columns
        Base_Employee_ID__c.forEach((n) -> Assertions.assertThat(n).hasSize(8));

        //Check sorting by employee id field
        Assertions.assertThat(Base_Employee_ID__c.get(0)).isEqualTo("e1001981");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5183_ESCdata_")
                .endsWith(".csv");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(21,35);
        filenameFormatter.parse(dateSubstring);
    }
    
}