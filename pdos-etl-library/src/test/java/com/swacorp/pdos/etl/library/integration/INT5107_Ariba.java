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
public class INT5107_Ariba {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("YYYYMMddHHmmss").withZone(ZoneId.of("UTC"));
    private static final FileDelimiter FILE_DELIMITER = FileDelimiter.TAB;

    @Test
    public void giveWorkerProfilesAndTheConsumerRegistryEntryForAriba_whenETLIsCalled_thenAnAcceptableOutputIsGenerated() throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5107_Ariba_`, FormatDate(`YYYYMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.txt`)",
                    FileType.CSV,
                    FILE_DELIMITER,
                    "",
                    "UTC",
                    "",
                    NullFormat.BLANK,
                    SortingDirection.ASCENDING,
                    "$worker.userId",
                        "",
                        new ArrayList<>(),
                    StandardCharsets.UTF_8,
                    "",
                    "",
                    new EncryptionAttributes(null, ""), false, new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[00].designator","`#9003`"));
        transforms.add(new FieldTransform("fields[01].loginId","GetFirstCharacters(`#8`,$worker.userId)"));
        transforms.add(new FieldTransform("fields[02].firstName","GetFirstCharacters(`#40`,$personalInformation.name.firstName)"));
        transforms.add(new FieldTransform("fields[03].lastName","GetFirstCharacters(`#40`,$personalInformation.name.lastName)"));
        transforms.add(new FieldTransform("fields[04].email","GetFirstCharacters(`#241`,$personalInformation.workEmailAddress.emailAddress)"));
        transforms.add(new FieldTransform("fields[05].phoneNumber","GetFirstCharacters(`#30`,FormatAsDashPhoneNumber(Join($personalInformation.phoneData[0].phoneAreaCode, $personalInformation.phoneData[0].phoneNumber)))"));
        transforms.add(new FieldTransform("fields[06].department","$worker.supervisoryOrganization.department.name"));
        transforms.add(new FieldTransform("fields[07].title","$worker.positionTitle"));
        transforms.add(new FieldTransform("fields[08].workLocationCode","GetFirstCharacters(`#4`, $worker.workLocationCode)"));
        transforms.add(new FieldTransform("fields[09].supervisor","Join(`e`,$worker.supervisoryOrganization.organizationData.manager)"));
        transforms.add(new FieldTransform("fields[10].minimumLimit","`#0`"));
        transforms.add(new FieldTransform("fields[11].approvalLimitClassification","RegexString(`[A-Z]\\d*`,$worker.additionalPositionData[0].jobClassificationDatas[?(@.jobClassificationGroup == 'USA_Working_Style')].jobClassificationDescription)"));
        transforms.add(new FieldTransform("fields[12].approvalLimit","RemoveLeadingWhiteSpace(RegexString(` \\d*\\d`,$worker.additionalPositionData[0].jobClassificationDatas[?(@.jobClassificationGroup == 'USA_Working_Style')].jobClassificationDescription))"));
        transforms.add(new FieldTransform("fields[13].costCenter","GetFirstCharacters(`#10`, $worker.costCenter.organization)"));
        transforms.add(new FieldTransform("fields[14].shipTo","$sourceSystemAttributes.additionalInformation[?(@.mailCode)].mailCode"));
        transforms.add(new FieldTransform("fields[15].deliverTo","JoinWithDelimiter(` `,$personalInformation.name.firstName,$personalInformation.name.lastName)"));
        transforms.add(new FieldTransform("fields[16].language","`EN`"));
        transforms.add(new FieldTransform("fields[17].currency","`USD`"));
        transforms.add(new FieldTransform("fields[18].importType","`CLIENT`"));
        transforms.add(new FieldTransform("fields[19].orgUnit","`SWA002`"));
        transforms.add(new FieldTransform("fields[20].costCenterOrgUnit","`SWA002`"));
        transforms.add(new FieldTransform("fields[21].signingLimit","`#2`"));
        transforms.add(new FieldTransform("fields[22].class","`9B`"));
        transforms.add(new FieldTransform("fields[23].shortOrg","``"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker6.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("workers/worker7.json"));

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

        final List<String> designators = columns.get(0);
        final List<String> employeeIds = columns.get(1);
        final List<String> firstNames = columns.get(2);
        final List<String> lastNames = columns.get(3);
        final List<String> emails = columns.get(4);
        final List<String> phoneNumbers = columns.get(5);
        final List<String> departments = columns.get(6);
        final List<String> titles = columns.get(7);
        final List<String> workLocationCodes = columns.get(8);
        final List<String> supervisors = columns.get(9);
        final List<String> minimumLimits = columns.get(10);
        final List<String> approvalLimitClassifications = columns.get(11);
        final List<String> approvalLimits = columns.get(12);
        final List<String> costCenters = columns.get(13);
        final List<String> shipTos = columns.get(14);
        final List<String> deliverTos = columns.get(15);
        final List<String> languages = columns.get(16);
        final List<String> currencies = columns.get(17);
        final List<String> importTypes = columns.get(18);
        final List<String> orgUnits = columns.get(19);
        final List<String> costCenterOrgUnits = columns.get(20);
        final List<String> signingLimits = columns.get(21);
        final List<String> classes = columns.get(22);
        final List<String> shortOrgs = columns.get(23);

        //The output document doesn't have a header row, so we validate column order by checking for 2 expected
        //entries in each column.
        Assertions.assertThat(designators).contains("9003");
        Assertions.assertThat(employeeIds).contains("e1001981","e1000000");
        Assertions.assertThat(firstNames).contains("Veronica","Homer");
        Assertions.assertThat(lastNames).contains("Mars","Simpson");
        Assertions.assertThat(emails).contains("veronica.mars@wncoexample.com","homer.simpson@wncoexample.com");
        Assertions.assertThat(phoneNumbers).contains("469-258-7979","469-600-8000");
        Assertions.assertThat(departments).contains("Ground Operations","Power Plant");
        Assertions.assertThat(titles).contains("Workforce Optimization Analyst","Nuclear Safety Inspector");
        Assertions.assertThat(workLocationCodes).contains("HDQ","SMP");
        Assertions.assertThat(supervisors).contains("e107451","e200000");
        Assertions.assertThat(minimumLimits).contains("0");
        Assertions.assertThat(approvalLimitClassifications).contains("A1","D3");
        Assertions.assertThat(approvalLimits).contains("0","250");
        Assertions.assertThat(costCenters).contains("14592","12000");
        Assertions.assertThat(shipTos).contains("01","08");
        Assertions.assertThat(deliverTos).contains("Veronica Mars","Homer Simpson");
        Assertions.assertThat(languages).contains("EN");
        Assertions.assertThat(currencies).contains("USD");
        Assertions.assertThat(importTypes).contains("CLIENT");
        Assertions.assertThat(orgUnits).contains("SWA002");
        Assertions.assertThat(costCenterOrgUnits).contains("SWA002");
        Assertions.assertThat(signingLimits).contains("2");
        Assertions.assertThat(classes).contains("9B");
        Assertions.assertThat(shortOrgs).contains("");

        //Check the formatting of specific columns
        employeeIds.forEach((n) -> Assertions.assertThat(n).hasSize(8));

        //Check sorting by employee id field
        Assertions.assertThat(employeeIds.get(0)).isEqualTo("e1000000");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5107_Ariba")
                .endsWith(".txt");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(19,33);
        filenameFormatter.parse(dateSubstring);
    }

}