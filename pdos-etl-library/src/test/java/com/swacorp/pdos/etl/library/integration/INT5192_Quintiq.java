package com.swacorp.pdos.etl.library.integration;

import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;
import com.swacorp.pdos.etl.library.TestUtils;
import com.swacorp.pdos.etl.library.dto.*;
import com.swacorp.pdos.etl.library.enumerable.FileDelimiter;
import com.swacorp.pdos.etl.library.enumerable.FileType;
import com.swacorp.pdos.etl.library.enumerable.NullFormat;
import com.swacorp.pdos.etl.library.enumerable.SortingDirection;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.exception.LoadFileTypeException;
import com.swacorp.pdos.etl.library.extract.RecursiveExtractor;
import com.swacorp.pdos.etl.library.load.Loader;
import com.swacorp.pdos.etl.library.model.EncryptionAttributes;
import com.swacorp.pdos.etl.library.model.FieldTransform;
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

class INT5192_Quintiq {

    @Test
    void giveWorkerProfilesAndTheConsumerRegistryEntryForQuintiq_whenETLIsCalled_thenAnAcceptableOutputIsGenerated()
            throws IOException, DSLParseException, DSLTransformException, LoadFileTypeException, CsvException {
        // Generate input object
        final TransformMetadata transformMetadata =
                new TransformMetadata("Join(`TEST_INT5192_Quintiq_`, FormatDate(`YYYYMMddHHmmss`, `America/Chicago`,`00000000`,GetCurrentDate()), `.txt`)",
                        FileType.CSV,
                        FileDelimiter.PIPE,
                        "MMDDYYYY",
                        "UTC",
                        "00000000",
                        NullFormat.BLANK,
                        SortingDirection.ASCENDING,
                        "",
                        "",
                        List.of(List.of("$.worker.workLocationCode"),
                                List.of("$.worker.jobProfileID"),
                                List.of("$.worker.positionTitle"),
                                List.of("$.worker.additionalPositionData[0].positionTimeTypes[0]")),
                        StandardCharsets.UTF_8,
                        "`StationID|Job Code|WU|IsPartTime|Count`",
                        "",
                        new EncryptionAttributes(null, ""), false, new ArrayList<>());

        //Transforms
        final List<FieldTransform> transforms = new ArrayList<>();
        transforms.add(new FieldTransform("fields[00].stationID", "$worker.workLocationCode"));
        transforms.add(new FieldTransform("fields[01].jobCode", "$worker.jobProfileID"));
        transforms.add(new FieldTransform("fields[02].wu", "$worker.positionTitle"));
        transforms.add(new FieldTransform("fields[03].IsPartTime", "IfMatchOrElse($worker.additionalPositionData[0].positionTimeTypes[0], `1`, `Part_time`, `0`)"));
        transforms.add(new FieldTransform("fields[04].Count", "GetCountOfAggregatedDocuments()"));

        //Add documents
        final List<String> firstInputDocuments = new ArrayList<>();
        firstInputDocuments.add(TestUtils.buildStringFromFile("workers/worker6.json"));
        firstInputDocuments.add(TestUtils.buildStringFromFile("workers/worker7.json"));

        final RecursiveInput firstInput = new RecursiveInput(firstInputDocuments, transforms, transformMetadata,
                new ArrayList<>(), "");
        final RecursiveExtractor extractor = new RecursiveExtractor();
        final ExtractToTransformDto firstExtract = extractor.extract(firstInput);

        final List<String> secondInputDocuments = new ArrayList<>();
        secondInputDocuments.add(TestUtils.buildStringFromFile("workers/worker8.json"));
        secondInputDocuments.add(TestUtils.buildStringFromFile("workers/worker9.json"));
        final RecursiveInput secondInput = new RecursiveInput(secondInputDocuments, transforms, transformMetadata,
                firstExtract.getInputDocuments(), "");
        final ExtractToTransformDto secondExtract = extractor.extract(secondInput);

        final Transformer transformer = new Transformer();
        final Loader loader = new Loader();
        final TransformToLoadDto transformToLoadDto = transformer.transform(secondExtract);
        final OutputResponse response = loader.load(transformToLoadDto);

        //Validate output
        final String output = new String(response.getFile(), transformMetadata.getFileEncoding());
        final CSVReader reader = new CSVReaderBuilder(new StringReader(output))
                .withCSVParser(new CSVParserBuilder().withSeparator(FileDelimiter.PIPE.getDelimiterType().charAt(0))
                        .build()).build();

        final List<String[]> rows = reader.readAll();
        //The correct number of aggregate documents plus the header
        Assertions.assertThat(rows.size()).isEqualTo(3+1);

        //Generate a list for each column
        //Assumption: All rows have the same number of columns
        final List<List<String>> columns = getColumnsFromRows(rows, false);

        final List<String> stationIDs = columns.get(0);
        final List<String> jobCodes = columns.get(1);
        final List<String> wus = columns.get(2);
        final List<String> isPartTimes = columns.get(3);
        final List<String> counts = columns.get(4);

        //Validate column outputs
        Assertions.assertThat(stationIDs).contains("HDQ","SMP");
        Assertions.assertThat(jobCodes).contains("14B","28B");
        Assertions.assertThat(wus).contains("Workforce Optimization Analyst", "Nuclear Safety Inspector",
                "Nasa Safety Inspector");
        Assertions.assertThat(isPartTimes).contains("0", "1");
        Assertions.assertThat(counts).contains("1", "2");

        //Check that filename was generated correctly
        final String filename = response.getFileName();
        Assertions.assertThat(filename)
                .startsWith("TEST_INT5192_Quintiq_")
                .endsWith(".txt");
    }
}
