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
import java.util.ArrayList;
import java.util.List;

import static com.swacorp.pdos.etl.library.TestUtils.extractTransformLoad;
import static com.swacorp.pdos.etl.library.TestUtils.getColumnsFromRows;

public class INT5073_Kronos {

    @Test
    public void giveWorkerProfilesAndTheConsumerRegistryEntryForKronosMaster_whenETLIsCalled_thenAnAcceptableOutputIsGenerated() throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5073_KronosMasterdata_`, FormatDate(`yyyyMMddHHmmss`, `America/Chicago`,`00000000`,GetCurrentDate()), `.txt`)",
                        FileType.CSV,
                        FileDelimiter.PIPE,
                        "MM/dd/yyyy",
                        "UTC",
                        "00000000",
                        NullFormat.BLANK,
                        SortingDirection.ASCENDING,
                        "$transactionLogData.transactionLogEntries[*].businessProcessEventData.effectiveDate",
                        "$.transactionLogData.transactionLogEntries[*].businessProcessEventData",
                        new ArrayList<>(),
                        StandardCharsets.UTF_8,
                        "",
                        "",
                        new EncryptionAttributes(null, ""), false, new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[00].personnelNumber", "LeadingZeros(`#7`,$worker.personnelNumber)"));
        transforms.add(new FieldTransform("fields[01].firstName", "$personalInformation.name.firstName"));
        transforms.add(new FieldTransform("fields[02].lastName", "$personalInformation.name.lastName"));
        transforms.add(new FieldTransform("fields[03].status", "GetFirstCharacters(`#1`,$worker.personnelStatusCode)"));
        transforms.add(new FieldTransform("fields[04].jobCode", "$worker.jobProfileID"));
        transforms.add(new FieldTransform("fields[05].businessArea", "RegexString(`\\d*\\d`, $worker.additionalPositionData[0].jobClassificationDatas[?(@.jobClassificationGroup == 'USA_GL')].jobClassification)"));
        transforms.add(new FieldTransform("fields[06].startDate", "FormatDate(`MM/dd/yyyy hh:mm:ss`, `America/Chicago`,`blank`, ^transactionLogData.transactionLogEntries[*].businessProcessEventData.effectiveDate)"));
        transforms.add(new FieldTransform("fields[07].continuousServiceDate", "^worker.continuousServiceDate"));
        transforms.add(new FieldTransform("fields[08].nickName", "$personalInformation.nickname.firstName"));
        transforms.add(new FieldTransform("fields[09].payrollArea", "$worker.additionalPositionData[0].organizationDatas[?(@.organizationType == 'Pay_Group')].organizationData.organizationCode"));
        transforms.add(new FieldTransform("fields[10].addressTimeZone", "$sourceSystemAttributes.additionalInformation.workLocationTimeZone"));
        transforms.add(new FieldTransform("fields[11].swa", "`SWA`"));
        transforms.add(new FieldTransform("fields[12].org2Code", "$worker.supervisoryOrganization.department.code"));
        transforms.add(new FieldTransform("fields[13].costCenter", "$worker.costCenter.organization"));
        transforms.add(new FieldTransform("fields[14].locationCode", "$worker.supervisoryOrganization.organizationData.primaryBusinessSiteReference"));
        transforms.add(new FieldTransform("fields[15].loaStartDate", "^sourceSystemAttributes.leaveOfAbsences[0].leaveStartDate"));
        transforms.add(new FieldTransform("fields[16].loaEndDate", "^sourceSystemAttributes.leaveOfAbsences[0].leaveEndDate"));
        transforms.add(new FieldTransform("fields[17].seniorityDate", "^sourceSystemAttributes.status.seniorityDate"));
        transforms.add(new FieldTransform("fields[18].unionStartDate", "^sourceSystemAttributes.additionalInformation.unionStartDate"));
        transforms.add(new FieldTransform("fields[19].adjustedStepDate", "^sourceSystemAttributes.additionalInformation.adjustedStepDate"));
        transforms.add(new FieldTransform("fields[20].dualSeniorityDate", "^sourceSystemAttributes.additionalInformation.dualSeniorityDate"));
        transforms.add(new FieldTransform("fields[21].longevityDate", "IfMissingThenReplace(^sourceSystemAttributes.additionalInformation.longevityDate, ^worker.continuousServiceDate)"));
        transforms.add(new FieldTransform("fields[22].union", "RegexString(`\\d*\\d`, $worker.additionalPositionData[0].jobProfileData.additionalInformation.unionID)"));
        transforms.add(new FieldTransform("fields[23].dateOfLastHire", "^worker.continuousServiceDate"));
        transforms.add(new FieldTransform("fields[24].lastDayPaid", "^sourceSystemAttributes.additionalInformation.aLDP"));
        transforms.add(new FieldTransform("fields[25].dateOfBirth", "^personalInformation.birthDate"));
        transforms.add(new FieldTransform("fields[26].titleEffectiveDate", "^worker.additionalPositionData[0].effectiveDate"));
        transforms.add(new FieldTransform("fields[27].state", "$personalInformation.homeAddresses[?(@.isPrimary == true)].regionDescription"));
        transforms.add(new FieldTransform("fields[28].unionRequired", "$sourceSystemAttributes.additionalInformation.unionRequired"));
        transforms.add(new FieldTransform("fields[29].positionTimeSubtype", "$worker.additionalPositionData[0].positionTimeTypes[0]"));
        transforms.add(new FieldTransform("fields[30].payRateType", "$worker.additionalPositionData[0].payRateType"));
        transforms.add(new FieldTransform("fields[31].jobClassificationRefID", "$worker.additionalPositionData[0].jobClassificationDatas[?(@.jobClassificationGroup == 'USA_Payroll_Area')].jobClassification"));
        transforms.add(new FieldTransform("fields[32].leader", "LeadingZeros(`#7`, $worker.leaderData[0].supervisorID)"));
        transforms.add(new FieldTransform("fields[33].leaderName", "$worker.leaderData[0].supervisorName"));
        transforms.add(new FieldTransform("fields[34].flAtlSeniorityDate", "^sourceSystemAttributes.additionalInformation.aTLSeniority"));
        transforms.add(new FieldTransform("fields[35].contractDate", "^sourceSystemAttributes.additionalInformation.contractDate"));
        transforms.add(new FieldTransform("fields[36].wnSliSeniority", "^sourceSystemAttributes.additionalInformation.wNSLISeniority"));
        transforms.add(new FieldTransform("fields[37].categorySeniority", "^sourceSystemAttributes.additionalInformation.categorySeniority"));
        transforms.add(new FieldTransform("fields[38].integrationSeniority", "^sourceSystemAttributes.additionalInformation.integrationSeniority"));
        transforms.add(new FieldTransform("fields[39].baseStnSeniority", "^sourceSystemAttributes.additionalInformation.baseSTNDate"));
        transforms.add(new FieldTransform("fields[40].revisedSeniority", "^sourceSystemAttributes.additionalInformation.revisedSeniorityDate"));
        transforms.add(new FieldTransform("fields[41].workerStatusData", "^worker.originalHireDate"));
        transforms.add(new FieldTransform("fields[42].actionType", "$transactionLogData.transactionLogEntries[*].businessProcessEventData.businessProcessName"));
        transforms.add(new FieldTransform("fields[43].reasonForAction", "$transactionLogData.transactionLogEntries[*].businessProcessEventData.businessProcessReason"));
        transforms.add(new FieldTransform("fields[44].bpStatus", "$transactionLogData.transactionLogEntries[*].businessProcessEventData.status"));
        transforms.add(new FieldTransform("fields[45].bpTransactionId", "$transactionLogData.transactionLogEntries[*].businessProcessEventData.wid"));
        transforms.add(new FieldTransform("fields[46].primaryLocation", "$worker.supervisoryOrganization.organizationData.primaryBusinessSiteReference"));
        transforms.add(new FieldTransform("fields[47].terminationDate", "^worker.terminationDate"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker25.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker26.json"));

        final Input input = new Input(inputDocuments, transforms, transformMetadata);
        final OutputResponse response = extractTransformLoad(input);

        //Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output))
                .withCSVParser(new CSVParserBuilder().withSeparator(FileDelimiter.PIPE.getDelimiterType().charAt(0)).build()).build();

        final List<String[]> rows = reader.readAll();
        Assertions.assertThat(rows.size()).isEqualTo(inputDocuments.size()+1);

        //Generate a list for each column
        //Assumption: All rows have the same number of columns
        final List<List<String>> columns = getColumnsFromRows(rows, false);

        final List<String> personnelNumber = columns.get(0);
        final List<String> firstName = columns.get(1);
        final List<String> lastName = columns.get(2);
        final List<String> status = columns.get(3);
        final List<String> jobCode = columns.get(4);
        final List<String> businessArea = columns.get(5);
        final List<String> startDate = columns.get(6);
        final List<String> continuousServiceDate = columns.get(7);
        final List<String> nickName = columns.get(8);
        final List<String> payrollArea = columns.get(9);
        final List<String> addressTimeZone = columns.get(10);
        final List<String> swa = columns.get(11);
        final List<String> org2Code = columns.get(12);
        final List<String> costCenter = columns.get(13);
        final List<String> locationCode = columns.get(14);
        final List<String> loaStartDate = columns.get(15);
        final List<String> loaEndDate = columns.get(16);
        final List<String> seniorityDate = columns.get(17);
        final List<String> unionStartDate = columns.get(18);
        final List<String> adjustedStepDate = columns.get(19);
        final List<String> dualSeniorityDate = columns.get(20);
        final List<String> longevityDate = columns.get(21);
        final List<String> union = columns.get(22);
        final List<String> dateOfLastHire = columns.get(23);
        final List<String> lastDayPaid = columns.get(24);
        final List<String> dateOfBirth = columns.get(25);
        final List<String> titleEffectiveDate = columns.get(26);
        final List<String> state = columns.get(27);
        final List<String> unionRequired = columns.get(28);
        final List<String> positionTimeSubtype = columns.get(29);
        final List<String> payRateType = columns.get(30);
        final List<String> jobClassificationRefID = columns.get(31);
        final List<String> leader = columns.get(32);
        final List<String> leaderName = columns.get(33);
        final List<String> flAtlSeniorityDate = columns.get(34);
        final List<String> contractDate = columns.get(35);
        final List<String> wnSliSeniority = columns.get(36);
        final List<String> categorySeniority = columns.get(37);
        final List<String> integrationSeniority = columns.get(38);
        final List<String> baseStnSeniority = columns.get(39);
        final List<String> revisedSeniority = columns.get(40);
        final List<String> workerStatusData = columns.get(41);
        final List<String> actionType = columns.get(42);
        final List<String> reasonForAction = columns.get(43);
        final List<String> bpStatus = columns.get(44);
        final List<String> bpTransactionId = columns.get(45);
        final List<String> primaryLocation = columns.get(46);
        final List<String> terminationDate = columns.get(47);

        //The output document doesn't have a header row, so we validate column order by checking for 2 expected
        //entries in each column.
        Assertions.assertThat(personnelNumber).contains("1001981","1000000");
        Assertions.assertThat(firstName).contains("Veronica","Homer");
        Assertions.assertThat(lastName).contains("Mars","Simpson");
        Assertions.assertThat(status).contains("A","A");
        Assertions.assertThat(jobCode).contains("14B","14B");
        Assertions.assertThat(businessArea).contains("3","");
        Assertions.assertThat(startDate).contains("blank","10/24/2020 07:00:00");
        Assertions.assertThat(continuousServiceDate).contains("04/09/2019","04/08/2019");
        Assertions.assertThat(nickName).contains("Roni","Homer");
        Assertions.assertThat(payrollArea).contains("S2","S3");
        Assertions.assertThat(addressTimeZone).contains("PST","CST");
        Assertions.assertThat(swa).contains("SWA","SWA");
        Assertions.assertThat(org2Code).contains("03","09");
        Assertions.assertThat(costCenter).contains("14592","12000");
        Assertions.assertThat(locationCode).contains("HDQ","AMA");
        Assertions.assertThat(loaStartDate).contains("01/01/1900","02/01/1900");
        Assertions.assertThat(loaEndDate).contains("01/01/1900","04/01/1900");
        Assertions.assertThat(seniorityDate).contains("04/07/2019","04/08/2019");
        Assertions.assertThat(unionStartDate).contains("02/01/1900","01/01/1900");
        Assertions.assertThat(adjustedStepDate).contains("04/08/2019","05/08/2019");
        Assertions.assertThat(dualSeniorityDate).contains("05/01/1900","01/01/1900");
        Assertions.assertThat(longevityDate).contains("02/01/1900","01/01/1900");
        Assertions.assertThat(union).contains("05","02");
        Assertions.assertThat(dateOfLastHire).contains("04/09/2019","04/08/2019");
        Assertions.assertThat(lastDayPaid).contains("02/02/1900","01/01/1900");
        Assertions.assertThat(dateOfBirth).contains("08/22/1987","12/05/1956");
        Assertions.assertThat(titleEffectiveDate).contains("08/13/2020","11/13/2020");
        Assertions.assertThat(state).contains("TX","");
        Assertions.assertThat(unionRequired).contains("yes","no");
        Assertions.assertThat(positionTimeSubtype).contains("Full_time","Part_time");
        Assertions.assertThat(payRateType).contains("Hourly","Salary");
        Assertions.assertThat(jobClassificationRefID).contains("USA_BACKGROUND_A_S","");
        Assertions.assertThat(leader).contains("0081897","0081800");
        Assertions.assertThat(leaderName).contains("Lawrence Kleinman","M Burns");
        Assertions.assertThat(flAtlSeniorityDate).contains("01/01/1901","01/01/1900");
        Assertions.assertThat(contractDate).contains("01/01/1901","01/01/1900");
        Assertions.assertThat(wnSliSeniority).contains("01/01/1901","01/01/1900");
        Assertions.assertThat(categorySeniority).contains("01/01/1902","01/01/1900");
        Assertions.assertThat(integrationSeniority).contains("01/01/1956","01/01/1900");
        Assertions.assertThat(baseStnSeniority).contains("01/01/2000","01/01/1900");
        Assertions.assertThat(revisedSeniority).contains("01/01/2020","01/01/1900");
        Assertions.assertThat(workerStatusData).contains("04/08/2017","04/08/2019");
        System.out.println(bpTransactionId);
        Assertions.assertThat(actionType).contains("Request Compensation Change","Dependent Event");
        Assertions.assertThat(reasonForAction).contains("Data Change > Data Changes > Change Job Details","Transfer > Transfer > Move to Another Manager");
        Assertions.assertThat(bpStatus).contains("Successfully Completed","Successfully Completed");
        Assertions.assertThat(bpTransactionId).contains("9ef41b932fd2013be349bb2e0e059001","9ef41b932fd201676177ad2e0e058001");
        Assertions.assertThat(primaryLocation).contains("HDQ","AMA");
        Assertions.assertThat(terminationDate).contains("01/01/1900","01/01/1900");

        //Check the formatting of specific columns
        personnelNumber.forEach((n) -> Assertions.assertThat(n).hasSize(7));

//        Check sorting by employee id field
        Assertions.assertThat(personnelNumber.get(0)).isEqualTo("1000000");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5073_KronosMasterdata_")
                .endsWith(".txt");
    }
}
