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

public class INT5126_OrgMaster {

    private final DateTimeFormatter filenameFormatter = DateTimeFormatter.ofPattern("YYYYMMddHHmmss").withZone(ZoneId.of("UTC"));

    @Test
    public void giveWorkerProfilesAndTheConsumerRegistryEntryForPerroneLeather_whenETLIsCalled_thenAnAcceptableOutputIsGenerated() throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {

        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5126_Org_`, FormatDate(`YYYYMMddHHmmss`, `America/Chicago`,`blank`,GetCurrentDate()), `.txt`)",
                        FileType.CSV,
                        FileDelimiter.PIPE,
                        "",
                        "UTC",
                        "",
                        NullFormat.BLANK,
                        SortingDirection.ASCENDING,
                        "$organizationHierarchy",
                        "",
                        new ArrayList<>(),
                        StandardCharsets.UTF_8,
                        "`OrgUnitObjectID|SubOrgUnitObjectID|OrgUnitDescription`",
                        "",
                        new EncryptionAttributes(null, ""), false, new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[0].OrgUnitObjectID", "RegexString(`[^O-]+`, ReplaceIfMatch($superiorOrganization, $organizationID, `SWA_TOP`))"));
        transforms.add(new FieldTransform("fields[1].SubOrgUnitObjectID", "RegexString(`[^O-]+`, ReplaceIfMatch(ReplaceIfMatch($superiorOrganization, ``, `SWA_TOP`), $organizationID, $superiorOrganization))"));
        transforms.add(new FieldTransform("fields[2].OrgUnitDescription", "$organizationName"));

        //Add documents
        final List<String> inputDocuments = new ArrayList<>();
        inputDocuments.add(TestUtils.buildStringFromFile("orgs/org1.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("orgs/org2.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("orgs/org3.json"));
        inputDocuments.add(TestUtils.buildStringFromFile("orgs/org4.json"));

        final Input input = new Input(inputDocuments, transforms, transformMetadata);
        final OutputResponse response = extractTransformLoad(input);

        //Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        CSVParser parser = new CSVParserBuilder().withSeparator('|').build();
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output)).withCSVParser(parser).build();
        final List<String[]> rows = reader.readAll();
        // header row and all documents
        Assertions.assertThat(rows.size()).isEqualTo(inputDocuments.size()+1);

        //Generate a list for each column
        //Assumption: All rows have the same number of columns
        final List<List<String>> columns = getColumnsFromRows(rows, false);

        final List<String> superiorOrg = columns.get(0);
        final List<String> orgId = columns.get(1);
        final List<String> name = columns.get(2);

        //The output document doesn't have a header row, so we validate column order by checking for 2 expected
        //entries in each column.
        Assertions.assertThat(superiorOrg).contains("41000106", "41000106", "41001070", "41000106");
        Assertions.assertThat(orgId).contains("", "41001070", "41005555", "41005556");
        Assertions.assertThat(name).contains("Chairman & CEO", "AMA Freight Agents", "AMA Freight Agents Sub Org", "AMA Freight Agents Sister Org");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5126_Org_")
                .endsWith(".txt");

        //Check if date within filename has expected position and format
        final String dateSubstring = filename.substring(17,31);
        filenameFormatter.parse(dateSubstring);
    }
}
