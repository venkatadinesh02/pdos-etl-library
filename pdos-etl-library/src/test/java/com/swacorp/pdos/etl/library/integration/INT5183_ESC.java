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
class INT5183_ESC {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.COMMA;

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForESC_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5183_ESCdata_`, FormatDate(`yyyyMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.csv`)",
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
                        "`Base_Employee_ID__c,FirstName,MiddleName,LastName,Suffix,SWACM_Preferred_Name__c," +
                                "SWACM_Gender__c,Email,SWACM_Personal_Email__c,Phone,HomePhone,MobilePhone,Title,Department," +
                                "SWACM_Manager_ID__c,SWACM_Manager_Name__c,SWACM_MGMT_Level__c,SWACM_Name_of_Employee_Group__c," +
                                "SWACM_Is_Manager__c,SWACM_Personnel_Area__c,SWACM_Personnel_Area_Description__c," +
                                "SWACM_Employee_Sub_Group__c,SWACM_Work_State__c,SWACM_Work_Zip__c,Base_Hire_Date__c," +
                                "SWACM_Union_Code__c,SWACM_Union_Name__c,SWACM_Last_Day_of_work__c," +
                                "SWACM_Customer_Specific_Employee_Status__c,SWACM_cvab_adjusted_step_date__c,MailingStreet," +
                                "MailingCity,MailingStateCode,MailingPostalCode,MailingCountryCode,SWA_Race__c," +
                                "SWA_airTran_conversion_date__c,SWA_Mail_Code__c,Birthdate,SWA_OJI_Date__c,SWA_Deceased__c," +
                                "SWA_LOA_Reason__c,SWA_Original_Hire_Date__c,SWACM_Job_Title_Effective_Date__c," +
                                "Base_Termination_Date_del__c,Base_Term_Reason__c,SWACM_Position_Title__c,Job_Code__c," +
                                "GL_Group__c,Working_Style__c,Work_Classification__c,Department_Code__c,Pilot_Identifier__c," +
                                "Reporting_Business_Site__c,Address_Is_Public__c,Email_Is_Public__c,Home_Phone_Is_Public__c," +
                                "Mobile_Is_Public__c,Is_Home_Phone_Primary__c,Is_Mobile_Primary__c, Cost_Center_Number__c, " +
                                "Cost_Center_Name__c`",
                        "",
                        new EncryptionAttributes(null, ""), false, new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[00].Base_Employee_ID__c","IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), $worker.userId, `Contractor`, IfMatchOrElse($worker.personnelStatusCode, Join(`e`, IfMissingThenReplace(RegexString(`\\d+`,$worker.userId), RegexString(`\\d+`,$worker.personnelNumber))), `C`, IfMatchOrElse(GetFirstCharacters(`#1`, $worker.userId), Join(`e`, RegexString(`\\d+`,$worker.personnelNumber)), `x`, Join(ReplaceIfMatch(ReplaceIfMatch(RegexString(`[eErR]{1}`,$worker.userId), `e`, `E`), `r`, `R`), RegexString(`\\d+`,$worker.userId)))))"));
        transforms.add(new FieldTransform("fields[01].FirstName","$personalInformation.name.firstName"));
        transforms.add(new FieldTransform("fields[02].MiddleName","$personalInformation.name.middleName"));
        transforms.add(new FieldTransform("fields[03].LastName","$personalInformation.name.lastName"));
        transforms.add(new FieldTransform("fields[04].Suffix","$personalInformation.name.socialSuffix"));
        transforms.add(new FieldTransform("fields[05].SWACM_Preferred_Name__c","$personalInformation.nickname.firstName"));
        transforms.add(new FieldTransform("fields[06].SWACM_Gender__c","$eeocInformation.genderDescription"));
        transforms.add(new FieldTransform("fields[07].Email","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter(IfMissingThenReplace($worker.workerType, IfMatchOrElse(GetFirstCharacters(`#1`,$worker.userId), `contractor`, `x`, `employee`))), $personalInformation.workEmailAddress.emailAddress, `Employee`, Join(Join(`x`, $worker.personnelNumber), `@wnco.com`)), ``)"));
        transforms.add(new FieldTransform("fields[08].SWACM_Personal_Email__c","$personalInformation.personalEmailAddress.emailAddress"));
        transforms.add(new FieldTransform("fields[09].Phone", "IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), IfMissingThenReplace(Join($worker.workPhoneData[?(@.isPrimary==true)].internationalPhoneCode, $worker.workPhoneData[?(@.isPrimary==true)].phoneAreaCode, $worker.workPhoneData[?(@.isPrimary==true)].phoneNumber),`$#N/A`), `Employee`, `$#N/A`), `$#N/A`)"));
        transforms.add(new FieldTransform("fields[10].HomePhone", "IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), IfMissingThenReplace(Join($personalInformation.phoneData[?(@.phoneDeviceType == 'Landline' && @.isPrimary == true)].internationalPhoneCode, $personalInformation.phoneData[?(@.phoneDeviceType == 'Landline' && @.isPrimary == true)].phoneAreaCode, $personalInformation.phoneData[?(@.phoneDeviceType == 'Landline' && @.isPrimary == true)].phoneNumber),`$#N/A`), `Employee`, `$#N/A`), `$#N/A`)"));
        transforms.add(new FieldTransform("fields[11].MobilePhone", "IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), IfMissingThenReplace(Join($personalInformation.phoneData[?(@.phoneDeviceType=='Mobile' && @.isPrimary == true)].internationalPhoneCode, $personalInformation.phoneData[?(@.phoneDeviceType=='Mobile' && @.isPrimary == true)].phoneAreaCode, $personalInformation.phoneData[?(@.phoneDeviceType=='Mobile' && @.isPrimary == true)].phoneNumber), Join(GetFirstFieldFromArray(|personalInformation.phoneData[?(@.phoneDeviceType=='Mobile')], `internationalPhoneCode`), GetFirstFieldFromArray(|personalInformation.phoneData[?(@.phoneDeviceType=='Mobile')], `phoneAreaCode`), GetFirstFieldFromArray(|personalInformation.phoneData[?(@.phoneDeviceType=='Mobile')], `phoneNumber`))), `Employee`, `$#N/A`), `$#N/A`)"));
        transforms.add(new FieldTransform("fields[12].Title","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), $worker.additionalPositionData[?(@.primaryPosition==true)].jobProfileData.jobTitle, `Employee`, $worker.positionTitle), ``)"));
        transforms.add(new FieldTransform("fields[13].Department","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), IfMissingThenReplace($worker.supervisoryOrganization.department.name,$worker.supervisoryOrganization.organizationData.additionalInformation.name), `Employee`, $worker.supervisoryOrganization.department.name), $worker.supervisoryOrganization.organizationName)"));
        transforms.add(new FieldTransform("fields[14].SWACM_Manager_ID__c","ReplaceIfMatch(Join(`e`,$worker.leaderData[0].supervisorID), `$#N/A`, `e`)"));
        transforms.add(new FieldTransform("fields[15].SWACM_Manager_Name__c,","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), $worker.leaderData[0].supervisorName, `Employee`, `$#N/A`), `$#N/A`)"));
        transforms.add(new FieldTransform("fields[16].SWACM_MGMT_Level__c","ReplaceString(`_`, $worker.additionalPositionData[?(@.primaryPosition==true)].managementLevel, ` `)"));
        transforms.add(new FieldTransform("fields[17].SWACM_Name_of_Employee_Group__c","$worker.additionalPositionData[?(@.primaryPosition==true)].employeeType"));
        transforms.add(new FieldTransform("fields[18].SWACM_Is_Manager__c", "IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), IfMatchOrElse(ReplaceIfMatch(ReplaceIfMatch(GetFirstCharacters(`#22`, $worker.additionalPositionData[?(@.primaryPosition==true)].managementLevel),`False`, `Individual_Contributor`), `False`, `Supervisor_Team_Lead`), `False`,`False`, `True`), `Employee`, `False`), `False`)"));
        transforms.add(new FieldTransform("fields[19].SWACM_Personnel_Area__c","$worker.workLocationCode"));
        transforms.add(new FieldTransform("fields[20].SWACM_Personnel_Area_Description__c","$worker.workLocationCodeDescription"));
        transforms.add(new FieldTransform("fields[21].SWACM_Employee_Sub_Group__c","ReplaceString(`_`, $worker.additionalPositionData[?(@.primaryPosition==true)].positionTimeTypes[0], ` `)"));
        transforms.add(new FieldTransform("fields[22].SWACM_Work_State__c","$worker.additionalPositionData[?(@.primaryPosition==true)].businessSiteRegionDescription"));
        transforms.add(new FieldTransform("fields[23].SWACM_Work_Zip__c","$worker.additionalPositionData[?(@.primaryPosition==true)].businessSitePostalCode"));
        transforms.add(new FieldTransform("fields[24].Base_Hire_Date__c","IfMatchOrElse(CapitalizeFirstLetter(GetFirstCharacters(`#1`,$worker.userId)), ^sourceSystemAttributes.swaContractorFields.swaContractorStartDate, `X`, ^worker.continuousServiceDate)"));
        transforms.add(new FieldTransform("fields[25].SWACM_Union_Code__c","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), IfMissingThenReplace(RemoveNonDigitCharacters(IfNotRegexStringReturnEmptyString(`\\(([\\d+]+)\\)`,$sourceSystemAttributes.additionalInformation.unionMembership)),`00`), `Employee`, `$#N/A`), `$#N/A`)"));
        transforms.add(new FieldTransform("fields[26].SWACM_Union_Name__c","$sourceSystemAttributes.additionalInformation.unionMembership"));
        transforms.add(new FieldTransform("fields[27].SWACM_Last_Day_of_work__c","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), ^sourceSystemAttributes.status.terminationLastDayOfWork, `Employee`, ^sourceSystemAttributes.swaContractorFields.swaContractorExpirationDate), ``)"));
        transforms.add(new FieldTransform("fields[28].SWACM_Customer_Specific_Employee_Status__c","$worker.personnelStatusDescription"));
        transforms.add(new FieldTransform("fields[29].SWACM_cvab_adjusted_step_date__c","^sourceSystemAttributes.additionalInformation.adjustedStepDate"));
        transforms.add(new FieldTransform("fields[30].MailingStreet","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), JoinWithDelimiter(` `, $personalInformation.homeAddresses[?(@.isPrimary==true)].addressLineDatas[?(@.label=='Address Line 1')].value, $personalInformation.homeAddresses[?(@.isPrimary==true)].addressLineDatas[?(@.label=='Address Line 2')].value), `Employee`, `$#N/A`), `$#N/A`)"));
        transforms.add(new FieldTransform("fields[31].MailingCity","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), $personalInformation.homeAddresses[?(@.isPrimary==true)].municipality, `Employee`, `$#N/A`), `$#N/A`)"));
        transforms.add(new FieldTransform("fields[32].MailingStateCode","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), $personalInformation.homeAddresses[?(@.isPrimary==true)].regionDescription, `Employee`, `$#N/A`), `$#N/A`)"));
        transforms.add(new FieldTransform("fields[33].MailingPostalCode","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), $personalInformation.homeAddresses[?(@.isPrimary==true)].postalCode, `Employee`, `$#N/A`), `$#N/A`)"));
        transforms.add(new FieldTransform("fields[34].MailingCountryCode", "IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), $personalInformation.homeAddresses[?(@.isPrimary==true)].country, `Employee`, `$#N/A`), `$#N/A`)"));
        transforms.add(new FieldTransform("fields[35].SWA_Race__c","RemoveLeadingWhiteSpace(ReplaceString(`USA`, ReplaceString(`_`, $eeocInformation.ethnicities[0].ethnicityCode, ` `), ``))"));
        transforms.add(new FieldTransform("fields[36].SWA_airTran_conversion_date__c","^sourceSystemAttributes.status.companyServiceDate"));
        transforms.add(new FieldTransform("fields[37].SWA_Mail_Code__c","$sourceSystemAttributes.additionalInformation.mailCode"));
        transforms.add(new FieldTransform("fields[38].Birthdate","^personalInformation.birthDate"));
        transforms.add(new FieldTransform("fields[39].SWA_OJI_Date__c","^sourceSystemAttributes.additionalInformation.injuryDate"));
        transforms.add(new FieldTransform("fields[40].SWA_Deceased__c","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), IfMatchOrElse(IfMissingThenReplace(^sourceSystemAttributes.additionalInformation.dateOfDeath, `No`), `No`, `No`, `Yes`), `Employee`, `$#N/A`), `$#N/A`)"));
        transforms.add(new FieldTransform("fields[41].SWA_LOA_Reason__c","RemoveGivenCharacters(`[^a-zA-Z ]`, ReplaceString(`_`, $sourceSystemAttributes.leaveOfAbsences[0].leaveOfAbsenceType, ` `))"));
        transforms.add(new FieldTransform("fields[42].SWA_Original_Hire_Date__c","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), ^worker.originalHireDate, `Employee`, ^sourceSystemAttributes.swaContractorFields.swaContractorStartDate), ``)"));
        transforms.add(new FieldTransform("fields[43].SWACM_Job_Title_Effective_Date__c","IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), ^worker.additionalPositionData[?(@.primaryPosition==true)].effectiveDate, `Employee`, ^sourceSystemAttributes.swaContractorFields.swaContractorStartDate), ``)"));
        transforms.add(new FieldTransform("fields[44].Base_Termination_Date_del__c", "IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), ^worker.terminationDate, `Employee`, ``), ``)"));
        transforms.add(new FieldTransform("fields[45].Base_Term_Reason__c", "ReplaceIfMatch(ReplaceIfMatch(%sourceSystemAttributes.status.terminated, $businessProcessReasons.terminationReason.reason, `%true`), `$#N/A`, `%false`)"));
        transforms.add(new FieldTransform("fields[46].SWACM_Position_Title__c", "IfMissingThenReplace(IfMatchOrElse(CapitalizeFirstLetter($worker.workerType), $worker.additionalPositionData[?(@.primaryPosition==true)].jobProfileData.jobTitle, `Employee`, $worker.positionTitle), ``)"));
        transforms.add(new FieldTransform("fields[47].Job_Code__c", "IfMissingThenReplace($worker.jobProfileID, `N/A`)"));
        transforms.add(new FieldTransform("fields[48].GL_Group__c", "|worker.additionalPositionData[0].jobClassificationDatas[?(@.jobClassificationGroup == 'USA_GL')].jobClassificationDescription"));
        transforms.add(new FieldTransform("fields[49].Working_Style__c", "|worker.additionalPositionData[0].jobClassificationDatas[?(@.jobClassificationGroup == 'USA_Working_Style')].jobClassification"));
        transforms.add(new FieldTransform("fields[50].Work_Classification__c", "|worker.additionalPositionData[0].jobClassificationDatas[?(@.jobClassificationGroup == 'USA_Remote_Work_Class')].jobClassification"));
        transforms.add(new FieldTransform("fields[51].Department_Code__c", "$worker.supervisoryOrganization.department.code"));
        transforms.add(new FieldTransform("fields[52].Pilot_Identifier__c", "|worker.additionalPositionData[0].jobClassificationDatas[?(@.jobClassificationGroup == 'Licensing_Certifications')].jobClassification"));
        transforms.add(new FieldTransform("fields[53].Reporting_Business_Site__c", "$worker.supervisoryOrganization.organizationData.primaryBusinessSiteReference"));
        transforms.add(new FieldTransform("fields[54].Address_Is_Public__c", "IfMissingThenReplace(%personalInformation.homeAddresses[?(@.isPrimary==true)].addressIsPublic, `%False`)"));
        transforms.add(new FieldTransform("fields[55].Email_Is_Public__c", "IfMissingThenReplace(%personalInformation.personalEmailAddress.emailIsPublic, `%False`)"));
        transforms.add(new FieldTransform("fields[56].Home_Phone_Is_Public__c", "IfMissingThenReplace(IfMissingThenReplace(%personalInformation.phoneData[?(@.phoneDeviceType=='Landline' && @.isPrimary == true)].phoneIsPublic, GetBooleanFieldFromArray(|personalInformation.phoneData[?(@.phoneDeviceType=='Landline')], `phoneIsPublic`)), `%False`)"));
        transforms.add(new FieldTransform("fields[57].Mobile_Is_Public__c", "IfMissingThenReplace(IfMissingThenReplace(%personalInformation.phoneData[?(@.phoneDeviceType=='Mobile' && @.isPrimary == true)].phoneIsPublic, GetBooleanFieldFromArray(|personalInformation.phoneData[?(@.phoneDeviceType=='Mobile')], `phoneIsPublic`)), `%False`)"));
        transforms.add(new FieldTransform("fields[58].Is_Home_Phone_Primary__c", "IfMissingThenReplace(%personalInformation.phoneData[?(@.phoneDeviceType == 'Landline' && @.isPrimary == true)].isPrimary, `%False`)"));
        transforms.add(new FieldTransform("fields[59].Is_Mobile_Primary__c", "IfMissingThenReplace(%personalInformation.phoneData[?(@.phoneDeviceType=='Mobile' && @.isPrimary == true)].isPrimary, `%False`)"));
        transforms.add(new FieldTransform("fields[60].Cost_Center_Number__c", "$worker.costCenter.organization"));
        transforms.add(new FieldTransform("fields[61].Cost_Center_Name__c", "$worker.costCenter.organizationName"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker6.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker8.json"));
        // Converted contractor with an xID in userId
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker16.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("contractors/contractor7.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("contractors/contractor2.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("contractors/contractor3.json"));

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
        final List<String> homePhoneNumber = columns.get(10);
        final List<String> MobilePhone = columns.get(11);
        final List<String> Title = columns.get(12);
        final List<String> Department = columns.get(13);
        final List<String> SWACM_Manager_ID__c = columns.get(14);
        final List<String> SWACM_Manager_Name__c = columns.get(15);
        final List<String> SWACM_MGMT_Level__c = columns.get(16);
        final List<String> SWACM_Name_of_Employee_Group__c = columns.get(17);
        final List<String> SWACM_Is_Manager__c = columns.get(18);
        final List<String> SWACM_Personnel_Area__c = columns.get(19);
        final List<String> SWACM_Personnel_Area_Description__c = columns.get(20);
        final List<String> SWACM_Employee_Sub_Group__c = columns.get(21);
        final List<String> SWACM_Work_State__c = columns.get(22);
        final List<String> SWACM_Work_Zip__c = columns.get(23);
        final List<String> Base_Hire_Date__c = columns.get(24);
        final List<String> SWACM_Union_Code__c = columns.get(25);
        final List<String> SWACM_Union_Name__c = columns.get(26);
        final List<String> SWACM_Last_Day_of_work__c = columns.get(27);
        final List<String> SWACM_Customer_Specific_Employee_Status__c = columns.get(28);
        final List<String> SWACM_cvab_adjusted_step_date__c = columns.get(29);
        final List<String> MailingStreet = columns.get(30);
        final List<String> MailingCty = columns.get(31);
        final List<String> MailingStateCode = columns.get(32);
        final List<String> MailingPostalCode = columns.get(33);
        final List<String> MailingCountryCode = columns.get(34);
        final List<String> SWA_Race__c = columns.get(35);
        final List<String> SWA_airTran_conversion_date__c = columns.get(36);
        final List<String> SWA_Mail_Code__c = columns.get(37);
        final List<String> Birthdate = columns.get(38);
        final List<String> SWA_OJI_Date__c = columns.get(39);
        final List<String> SWA_Deceased__c = columns.get(40);
        final List<String> SWA_LOA_Reason__c = columns.get(41);
        final List<String> SWA_Original_Hire_Date__c = columns.get(42);
        final List<String> SWACM_Job_Title_Effective_Date__c = columns.get(43);
        final List<String> Base_Termination_Date_del__c = columns.get(44);
        final List<String> Base_Term_Reason__c = columns.get(45);
        final List<String> SWACM_Position_Title__c = columns.get(46);
        final List<String> Job_Code__c = columns.get(47);
        final List<String> GL_Group__c = columns.get(48);
        final List<String> Working_Style__c = columns.get(49);
        final List<String> Work_Classification__c = columns.get(50);
        final List<String> Department_Code__c = columns.get(51);
        final List<String> Pilot_Identifier__c = columns.get(52);
        final List<String> Reporting_Business_Site = columns.get(53);
        final List<String> Address_Is_Public__c = columns.get(54);
        final List<String> Email_Is_Public__c = columns.get(55);
        final List<String> Home_Phone_Is_Public__c = columns.get(56);
        final List<String> Mobile_Is_Public__c = columns.get(57);
        final List<String> Is_Home_Phone_Primary__c = columns.get(58);
        final List<String> Is_Mobile_Primary__c = columns.get(59);
        final List<String> Cost_Center_Number__c = columns.get(60);
        final List<String> Cost_Center_Name__c = columns.get(61);

        // Spot check for expected entries in each column, check for multiple values when complex transformation
        Assertions.assertThat(Base_Employee_ID__c).contains("e1001981", "e2000000", "e2123456", "x10013", "x10014", "x11024");
        Assertions.assertThat(FirstName).contains("Veronica", "Sandra", "Greg", "John", "John C", "David");
        Assertions.assertThat(MiddleName).contains("Lianne", "Anne", "Max", "C", "#N/A", "C");
        Assertions.assertThat(LastName).contains("Mars", "Dee", "Sanders", "Green", "Green", "Brown");
        Assertions.assertThat(Suffix).contains("#N/A", "Jr", "#N/A", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(SWACM_Preferred_Name__c).contains("Roni", "Sandy", "G", "John", "John", "Jack");
        Assertions.assertThat(SWACM_Gender__c).contains("Female", "Female", "Male", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(Email).contains("veronica.mars@wncoexample.com",
                "sandra.dee@wncoexample.com",
                "veronica.mars@wncoexample.com",
                "x10013@wnco.com",
                "x10014@wnco.com",
                "x11024@wnco.com");
        Assertions.assertThat(SWACM_Personal_Email__c).contains("vmars@example.com",
                "sdee@example.com",
                "vmars@example.com",
                "contractor3@makecor.com",
                "hours@makecor.com",
                "contrator7@makecor.com");
        Assertions.assertThat(Phone).contains("14692587978", "14692587977", "14692587978", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(homePhoneNumber).contains("#N/A", "#N/A", "14692587980", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(MobilePhone).contains("14692587979",
                "14696008000",
                "#N/A",
                "#N/A",
                "#N/A",
                "#N/A");
        Assertions.assertThat(Title).contains("Station Services Specialist",
                "Station Services Specialist",
                "Station Services Specialist",
                "INTL Station Manager",
                "Customer Relations Representative",
                "Customer Relations Representative Mgr");
        Assertions.assertThat(Department).contains("Ground Operations",
                "Ground Operations",
                "Ground Operations",
                "Commercial & Planning",
                "Technology",
                "Technology");
        Assertions.assertThat(SWACM_Manager_ID__c).contains("e81897", "e81897", "e81897", "e10010", "e10010", "e10010");
        Assertions.assertThat(SWACM_Manager_Name__c).contains("Lawrence Kleinman", "M Burns", "Lawrence Kleinman", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(SWACM_MGMT_Level__c).contains("Supervisor Team Lead",
                "Director",
                "Supervisor Team Lead",
                "#N/A",
                "#N/A",
                "#N/A");
        Assertions.assertThat(SWACM_Name_of_Employee_Group__c).contains("Regular", "Regular", "Regular", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(SWACM_Is_Manager__c).contains("False", "True", "False", "False", "False", "False");
        Assertions.assertThat(SWACM_Personnel_Area__c).contains("HDQ", "SMP", "HDQ", "HDQ", "HDQ", "HDQ");
        Assertions.assertThat(SWACM_Personnel_Area_Description__c).contains("TX-Headquarters-HDQ",
                "SF-Headquarters-SMP",
                "TX-Headquarters-HDQ",
                "TX-Headquarters-HDQ",
                "TX-Headquarters-HDQ",
                "TX-Headquarters-HDQ");
        Assertions.assertThat(SWACM_Employee_Sub_Group__c).contains("Full time", "Part time", "Full time", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(SWACM_Work_State__c).contains("TX", "PA", "CA", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(SWACM_Work_Zip__c).contains("04102", "04102", "04102", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(Base_Hire_Date__c).contains("2019-04-09", "2019-04-08", "#N/A", "2021-08-09", "2021-08-09", "2021-10-09");
        Assertions.assertThat(SWACM_Union_Code__c).contains("04", "00", "00", "00", "00", "00");
        Assertions.assertThat(SWACM_Union_Name__c).contains("Res/CSA Agents - IAM (04)",
                "#N/A",
                "Ramp/Op/Prov - TWU 555 ",
                "#N/A",
                "#N/A",
                "#N/A");
        Assertions.assertThat(SWACM_Last_Day_of_work__c).contains("1900-01-01", "1900-01-01", "1900-01-01", "2022-09-09", "2022-09-09", "2022-09-09");
        Assertions.assertThat(SWACM_Customer_Specific_Employee_Status__c).contains("Active", "Leave", "Active", "Expired", "Expired", "Active");
        Assertions.assertThat(SWACM_cvab_adjusted_step_date__c).contains("2019-04-08", "2019-04-08", "2019-04-08", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(MailingStreet).contains("1370 Sunset Cliffs Blvd Suite 3",
                "742 Evergreen Terrace Apt #1",
                "1370 Sunset Cliffs Blvd Suite 3",
                "#N/A",
                "#N/A",
                "#N/A");
        Assertions.assertThat(MailingCty).contains("San Diego", "Dallas", "San Diego", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(MailingStateCode).contains("TX", "TX", "CA", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(MailingPostalCode).contains("75244", "75000", "75244", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(MailingCountryCode).contains("US", "US", "US", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(SWA_Race__c).contains("Hispanic Or Latino", "White", "Hispanic Or Latino", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(SWA_airTran_conversion_date__c).contains("1900-01-01", "1900-01-01", "1900-01-01", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(SWA_Mail_Code__c).contains("01", "08", "01", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(Birthdate).contains("1987-08-22", "1956-12-05", "1987-08-22", "1989-12-19", "1989-12-19", "1989-12-19");
        Assertions.assertThat(SWA_OJI_Date__c).contains("2021-01-01", "1900-01-01", "2021-01-01", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(SWA_Deceased__c).contains("No", "Yes", "No", "No", "No", "No");
        Assertions.assertThat(SWA_LOA_Reason__c).contains("Military Caregiver",
                "Military Caregiver",
                "Military Caregiver",
                "#N/A",
                "#N/A",
                "#N/A");
        Assertions.assertThat(SWA_Original_Hire_Date__c).contains("2019-04-08", "2019-04-08", "2019-04-08", "2021-08-09", "2021-08-09", "2021-10-09");
        Assertions.assertThat(SWACM_Job_Title_Effective_Date__c).contains("2020-08-13", "2020-11-13", "2020-08-13", "2021-08-09", "2021-08-09", "2021-10-09");
        Assertions.assertThat(Base_Termination_Date_del__c).contains("1900-01-01", "1900-01-01", "1900-01-01", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(Base_Term_Reason__c).contains("#N/A", "#N/A", "Maternity", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(SWACM_Position_Title__c).contains("Station Services Specialist",
                "Station Services Specialist",
                "Station Services Specialist",
                "INTL Station Manager",
                "Customer Relations Representative",
                "Customer Relations Representative Mgr");
        Assertions.assertThat(Job_Code__c).contains("14B", "28B", "14B", "X52A", "X52A", "N/A");
        Assertions.assertThat(GL_Group__c).contains("#N/A", "[\"D3 - 250 (Spend Authority Level)\"]", "#N/A", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(Working_Style__c).contains("[\"USA_WORK_STYLE_WS3\"]",
                "[\"USA_WORK_STYLE_WS3\"]",
                "[\"USA_WORK_STYLE_WS3\"]",
                "#N/A",
                "#N/A",
                "#N/A");
        Assertions.assertThat(Work_Classification__c).contains("#N/A", "[\"USA_REMOTE\"]", "#N/A", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(Department_Code__c).contains("03", "03", "03", "96", "96", "96");
        Assertions.assertThat(Pilot_Identifier__c).contains("#N/A", "[\"CERTIFICATE_1\",\"CERTIFICATE_2\"]", "#N/A", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(Reporting_Business_Site).contains("HDQ", "AMA", "AMA", "#N/A", "#N/A", "#N/A");
        Assertions.assertThat(Address_Is_Public__c).contains("false", "true", "false", "false", "false", "false");
        Assertions.assertThat(Email_Is_Public__c).contains("true", "true", "false", "false", "false", "false");
        Assertions.assertThat(Home_Phone_Is_Public__c).contains("true", "true", "false", "false", "false", "false");
        Assertions.assertThat(Mobile_Is_Public__c).contains("false", "true", "false", "false", "false", "false");
        Assertions.assertThat(Is_Home_Phone_Primary__c).contains("false", "false", "true", "false", "false", "false");
        Assertions.assertThat(Is_Mobile_Primary__c).contains("false", "true", "false", "false", "false", "false");
        Assertions.assertThat(Cost_Center_Number__c).contains("14592", "12000", "14592", "35001", "35001", "35001");
        Assertions.assertThat(Cost_Center_Name__c).contains("PWM Station", "PWM Station", "PWM Station", "#N/A", "#N/A", "#N/A");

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