package com.swacorp.pdos.etl.library.integration;

import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;
import com.swacorp.pdos.etl.library.TestUtils;
import com.swacorp.pdos.etl.library.dto.RecursiveInput;
import com.swacorp.pdos.etl.library.dto.ExtractToTransformDto;
import com.swacorp.pdos.etl.library.dto.OutputResponse;
import com.swacorp.pdos.etl.library.dto.TransformToLoadDto;
import com.swacorp.pdos.etl.library.enumerable.*;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.exception.LoadFileTypeException;
import com.swacorp.pdos.etl.library.extract.RecursiveExtractor;
import com.swacorp.pdos.etl.library.load.Loader;
import com.swacorp.pdos.etl.library.model.EncryptionAttributes;
import com.swacorp.pdos.etl.library.model.FieldTransform;
import com.swacorp.pdos.etl.library.model.SupportingDocumentsModel;
import com.swacorp.pdos.etl.library.model.TransformMetadata;
import com.swacorp.pdos.etl.library.transfom.Transformer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static com.swacorp.pdos.etl.library.TestUtils.getColumnsFromRows;

class INT5201_SWAPA_BP {

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForSWAPABP_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {
        //Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5201_SWAPAUnionBusinessProcessOutbound_`, FormatDate(`YYYYMMddHHmmss`, `America/Chicago`,`00000000`,GetCurrentDate()), `.txt`)",
                        FileType.CSV,
                        FileDelimiter.PIPE,
                        "MMDDYYYY",
                        "UTC",
                        "00000000",
                        NullFormat.BLANK,
                        SortingDirection.ASCENDING,
                        "",
                        "",
                        new ArrayList<>(),
                        StandardCharsets.UTF_8,
                        "`Employee ID|Business Process|Business Process Reason|Business Process Effective Date|WID|Employee Status|Employee Description`",
                        "",
                        new EncryptionAttributes(null, ""), false,
                        List.of(new SupportingDocumentsModel("workday-worker-people-dev0-v1",
                                "worker",
                                "$.worker.personnelNumber",
                                "$.employeeID",
                                "$.wid",
                                DocumentType.JSONDocument,
                                true)));

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[00].employeeID", "$~worker~worker.personnelNumber"));
        transforms.add(new FieldTransform("fields[01].bp", "$businessProcessName"));
        transforms.add(new FieldTransform("fields[02].bpReason", "$businessProcessReason"));
        transforms.add(new FieldTransform("fields[03].bpEffectiveDate", "$effectiveDate"));
        transforms.add(new FieldTransform("fields[04].wid", "$wid"));
        transforms.add(new FieldTransform("fields[05].employeeStatus", "$~worker~worker.personnelStatusCode"));
        transforms.add(new FieldTransform("fields[06].employeeDescription", "$~worker~worker.personnelStatusDescription"));

        //Add documents
        final List<String> firstInputDocuments = new ArrayList<>();
        firstInputDocuments.add(TestUtils.buildStringFromFile("bps/bp1.json"));
        firstInputDocuments.add(TestUtils.buildStringFromFile("bps/bp2.json"));
        firstInputDocuments.add(TestUtils.buildStringFromFile("bps/bp3.json"));

        final RecursiveInput firstInput = new RecursiveInput(firstInputDocuments, transforms, transformMetadata, new ArrayList<>(),"bp");
        final RecursiveExtractor extractor = new RecursiveExtractor();
        final ExtractToTransformDto firstExtract = extractor.extract(firstInput);

        final List<String> secondInputDocuments = new ArrayList<>();
        secondInputDocuments.add(TestUtils.buildStringFromFile("workers/worker1.json"));
        secondInputDocuments.add(TestUtils.buildStringFromFile("workers/worker2.json"));
        secondInputDocuments.add(TestUtils.buildStringFromFile("workers/worker3.json"));
        final RecursiveInput secondInput = new RecursiveInput(secondInputDocuments, transforms, transformMetadata, firstExtract.getInputDocuments(),"workday-worker-people-dev0-v1");
        final ExtractToTransformDto secondExtract = extractor.extract(secondInput);

        final Transformer transformer = new Transformer();
        final Loader loader = new Loader();
        final TransformToLoadDto transformToLoadDto = transformer.transform(secondExtract);
        final OutputResponse response = loader.load(transformToLoadDto);

        //Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output))
                .withCSVParser(new CSVParserBuilder().withSeparator(FileDelimiter.PIPE.getDelimiterType().charAt(0)).build()).build();

        final List<String[]> rows = reader.readAll();
        //The correct number of aggregate documents plus the header
        Assertions.assertThat(rows.size()).isEqualTo(3+1);

        //Generate a list for each column
        //Assumption: All rows have the same number of columns
        final List<List<String>> columns = getColumnsFromRows(rows, false);
        final List<String> employeeID = columns.get(0);
        final List<String> bp = columns.get(1);
        final List<String> bpReason = columns.get(2);
        final List<String> bpEffectiveDate = columns.get(3);
        final List<String> wid = columns.get(4);
        final List<String> employeeStatus = columns.get(5);
        final List<String> employeeDescription = columns.get(6);

        //Validate column outputs
        Assertions.assertThat(employeeID).contains("528111","12345","0052366");
        Assertions.assertThat(bp).contains("Dependent Event","Dependent Event 2", "Dependent Event 3");
        Assertions.assertThat(bpReason).contains("Data Changes > Change Job Details", "Data Changes > Change Job Details 2", "Data Changes > Change Job Details 3");
        Assertions.assertThat(bpEffectiveDate).contains("2020-06-19", "2020-08-05","2020-10-19");
        Assertions.assertThat(wid).contains("9ef41b932fd2013be349bb2e0e059001", "9ef41b932fd2013be349bb2e0e059202","9ef41b932fd2013be349bb2e0e058003");
        Assertions.assertThat(employeeStatus).contains("A", "L", "L");
        Assertions.assertThat(employeeDescription).contains("Active", "OnLeave", "OnLeave");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5201_SWAPAUnionBusinessProcessOutbound_")
                .endsWith(".txt");
    }

}
