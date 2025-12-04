package com.swacorp.pdos.etl.library.integration;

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
import java.io.LineNumberReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static com.swacorp.pdos.etl.library.TestUtils.extractTransformLoad;

@SpringJUnitConfig()
class INT5018_Cintas {

    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.NONE;

    @Test
    void givenWorkerDocumentsAndCintasCRR_whenETLIsCalled_thenExcepectedOutputIsGenerated() throws IOException, LoadFileTypeException, DSLTransformException, DSLParseException {
        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5018_Cintas_`, FormatDate(`yyyyMMddHHmmss`, `America/Chicago`,`00000000`,GetCurrentDate()), `.txt`)",
                        FileType.FIXED_WIDTH,
                        FILE_DELIMITER,
                        "MM/dd/yyyy",
                        "UTC",
                        "00000000",
                        NullFormat.BLANK,
                        SortingDirection.ASCENDING,
                        "`$worker.personnelNumber`",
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
        transforms.add(new FieldTransform("fields[00].employeeID","FixedWidth(`#10`,LeadingZeros(`#10`,$worker.personnelNumber))"));
        transforms.add(new FieldTransform("fields[01].status","FixedWidth(`#1`,GetFirstCharacters(`#1`,$worker.personnelStatusCode))"));
        transforms.add(new FieldTransform("fields[02].firstName","FixedWidth(`#20`,$personalInformation.name.firstName)"));
        transforms.add(new FieldTransform("fields[03].middleInitial","FixedWidth(`#1`,GetFirstCharacters(`#1`, $personalInformation.name.middleName))"));
        transforms.add(new FieldTransform("fields[04].lastName","FixedWidth(`#20`,$personalInformation.name.lastName)"));
        transforms.add(new FieldTransform("fields[05].addressLine1","FixedWidth(`#45`,$personalInformation.homeAddresses[?(@.isPrimary == true)].addressLineDatas[?(@.label == 'Address Line 1')].value)"));
        transforms.add(new FieldTransform("fields[06].addressLine2","FixedWidth(`#45`,$personalInformation.homeAddresses[?(@.isPrimary == true)].addressLineDatas[?(@.label == 'Address Line 2')].value)"));
        transforms.add(new FieldTransform("fields[07].addressLine3","FixedWidth(`#45`,$personalInformation.homeAddresses[?(@.isPrimary == true)].addressLineDatas[?(@.label == 'Address Line 3')].value)"));
        transforms.add(new FieldTransform("fields[08].city","FixedWidth(`#30`,$personalInformation.homeAddresses[?(@.isPrimary == true)].municipality)"));
        transforms.add(new FieldTransform("fields[09].state","FixedWidth(`#2`,$personalInformation.homeAddresses[?(@.isPrimary == true)].regionDescription)"));
        transforms.add(new FieldTransform("fields[10].zipCode","FixedWidth(`#10`,$personalInformation.homeAddresses[?(@.isPrimary == true)].postalCode)"));
        transforms.add(new FieldTransform("fields[11].lastHireDate","FixedWidth(`#8`,FormatDate(`yyyyMMdd`, `America/Chicago`, `00000000`,^worker.continuousServiceDate))"));
        transforms.add(new FieldTransform("fields[12].effectiveDate","FixedWidth(`#8`,FormatDate(`yyyyMMdd`, `America/Chicago`, `00000000`,^worker.additionalPositionData[0].effectiveDate))"));
        transforms.add(new FieldTransform("fields[13].seniorityDate","FixedWidth(`#8`,FormatDate(`yyyyMMdd`, `America/Chicago`, `00000000`,^sourceSystemAttributes.status.seniorityDate))"));
        transforms.add(new FieldTransform("fields[14].ssn","FixedWidth(`#9`,LeftPad(`#9`, `NULL`, ` `))"));
        transforms.add(new FieldTransform("fields[15].fullPartTime","FixedWidth(`#1`,GetFirstCharacters(`#1`,$worker.additionalPositionData[0].positionTimeTypes[0]))"));
        transforms.add(new FieldTransform("fields[16].gender","FixedWidth(`#1`,GetFirstCharacters(`#1`,$eeocInformation.genderDescription))"));
        transforms.add(new FieldTransform("fields[17].adjustedStepDate","FixedWidth(`#8`,FormatDate(`YYYYMMdd`, `America/Chicago`, `00000000`,^sourceSystemAttributes.additionalInformation.adjustedStepDate))"));
        transforms.add(new FieldTransform("fields[18].department","FixedWidth(`#3`,GetFirstCharacters(`#3`,$worker.supervisoryOrganization.department.name))"));
        transforms.add(new FieldTransform("fields[19].departmentCode","FixedWidth(`#2`,$worker.supervisoryOrganization.department.code)"));
        transforms.add(new FieldTransform("fields[20].location","FixedWidth(`#30`,$worker.workLocationCode)"));
        transforms.add(new FieldTransform("fields[21].locationCode","FixedWidth(`#10`,$worker.workLocationCode)"));
        transforms.add(new FieldTransform("fields[22].jobCode","FixedWidth(`#30`,$worker.jobProfileID)"));
        transforms.add(new FieldTransform("fields[23].emailAddress","FixedWidth(`#30`,$personalInformation.workEmailAddress.emailAddress)"));
        transforms.add(new FieldTransform("fields[24].costCenter","FixedWidth(`#30`,$worker.costCenter.organization)"));
        transforms.add(new FieldTransform("fields[25].preferredName","FixedWidth(`#15`,$personalInformation.nickname.firstName)"));
        transforms.add(new FieldTransform("fields[26].mailCode","FixedWidth(`#30`,$sourceSystemAttributes.additionalInformation.mailCode)"));
        transforms.add(new FieldTransform("fields[27].country","FixedWidth(`#3`,$personalInformation.homeAddresses[?(@.isPrimary == true)].regionCountryDescription)"));
        transforms.add(new FieldTransform("fields[28].classificationDate","FixedWidth(`#8`,FormatDate(`yyyyMMdd`, `America/Chicago`, `00000000`,^sourceSystemAttributes.additionalInformation.wNSLISeniority))"));

        // Add documents. Worker 12 and 13 should generate nearly the same output (differing IDs), but 12 has multiple SSN
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker12.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker13.json"));


        final Input input = new Input(inputDocuments, transforms, transformMetadata);
        final OutputResponse response = extractTransformLoad(input);

        //Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final LineNumberReader reader = new LineNumberReader(new StringReader(output));

        final String workerOneString = reader.readLine();
        final String workerTwoString = reader.readLine();

        // Output is fixed width
        final String expectedWorkerOneOutput =  "0000528112AJoseph              MMadden              1234 LUV Dr                                  Apt 123                                      Dallas                                       Dallas                        TX75441     199004021980040220200101     NULLFM20200101Tec04HDQ                           HDQ       DP01                          Joe.Madden@example.com        O-11000                                      HNL 3RO                       USA20200101";
        final String expectedWorkerTwoOutput =  "0000528111AJoseph              MMadden              1234 LUV Dr                                  Apt 123                                      Dallas                                       Dallas                        TX75441     199004021980040220200101     NULLFM20200101Tec04HDQ                           HDQ       DP01                          Joe.Madden@example.com        O-11000                                      HNL 3RO                       USA20200101";

        Assertions.assertThat(workerOneString).isEqualTo(expectedWorkerOneOutput);
        Assertions.assertThat(workerTwoString).isEqualTo(expectedWorkerTwoOutput);
    }
}
