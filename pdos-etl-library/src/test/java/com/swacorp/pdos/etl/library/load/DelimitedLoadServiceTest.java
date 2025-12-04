package com.swacorp.pdos.etl.library.load;

import com.swacorp.pdos.etl.library.dto.OutputResponse;
import com.swacorp.pdos.etl.library.dto.TransformToLoadDto;
import com.swacorp.pdos.etl.library.enumerable.EncryptionType;
import com.swacorp.pdos.etl.library.enumerable.FileDelimiter;
import com.swacorp.pdos.etl.library.enumerable.FileType;
import com.swacorp.pdos.etl.library.enumerable.NullFormat;
import com.swacorp.pdos.etl.library.enumerable.ProcessResult;
import com.swacorp.pdos.etl.library.enumerable.SortingDirection;
import com.swacorp.pdos.etl.library.exception.LoadFileTypeException;
import com.swacorp.pdos.etl.library.model.EncryptionAttributes;
import com.swacorp.pdos.etl.library.model.TransformMetadata;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.swacorp.pdos.etl.library.TestUtils.buildStringFromFile;


@SpringJUnitConfig()
public class DelimitedLoadServiceTest {

    private String header;
    private String footer;
    private String fileName;
    private TransformMetadata transformMetadata;
    private Loader loader;

    @BeforeEach
    public void setup() {
        loader = new Loader();
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void givenValidTransformedDocuments_WhenProcessIsCalled_ThenValidFileIsOutput() throws IOException, LoadFileTypeException {
        fileName = "validLoadedCSV.csv";
        transformMetadata = createFileTransformMetadata(FileDelimiter.COMMA, FileType.CSV);
        List<Map<String,String>> transformedDocuments = createValidTransformedDocuments();
        TransformToLoadDto transformToLoadDto = new TransformToLoadDto(transformedDocuments, header, footer, fileName, transformMetadata);

        OutputResponse outputResponse = loader.load(transformToLoadDto);

        String testCsvInputStream = new String(outputResponse.getFile(), Charset.defaultCharset());
        String validFile = buildStringFromFile(fileName);

        Assertions.assertThat(testCsvInputStream).isEqualToIgnoringNewLines(validFile);
        Assertions.assertThat(outputResponse.getProcessResult()).isEqualTo(ProcessResult.SUCCESS);
    }

    @Test
    public void givenValidTransformedDocumentsWithHeaders_WhenProcessIsCalled_ThenValidFileIsOutput() throws IOException, LoadFileTypeException {
        fileName = "validLoadedCSVWithHeadersAndFooters.csv";
        transformMetadata = createFileTransformMetadata(FileDelimiter.COMMA, FileType.CSV);
        List<Map<String,String>> transformedDocuments = createValidTransformedDocuments();
        header = "firstName,lastName,employeeID";
        footer = "footer,2";
        TransformToLoadDto transformToLoadDto = new TransformToLoadDto(transformedDocuments, header, footer, fileName, transformMetadata);

        OutputResponse outputResponse = loader.load(transformToLoadDto);

        String testCsvInputStream = new String(outputResponse.getFile(), Charset.defaultCharset());
        String validFile = buildStringFromFile(fileName);

        Assertions.assertThat(testCsvInputStream).isEqualToIgnoringNewLines(validFile);
        Assertions.assertThat(outputResponse.getProcessResult()).isEqualTo(ProcessResult.SUCCESS);
    }

    @Test
    public void givenValidTransformedDocumentsWithPipeDelimiter_WhenProcessIsCalled_ThenValidFileIsOutput() throws IOException, LoadFileTypeException {
        fileName = "validLoadedPipeDelimited.txt";
        transformMetadata = createFileTransformMetadata(FileDelimiter.PIPE, FileType.CSV);
        List<Map<String,String>> transformedDocuments = createValidTransformedDocuments();

        TransformToLoadDto transformToLoadDto = new TransformToLoadDto(transformedDocuments, header, footer, fileName, transformMetadata);

        OutputResponse outputResponse = loader.load(transformToLoadDto);

        String testCsvInputStream = new String(outputResponse.getFile(), Charset.defaultCharset());
        String validFile = buildStringFromFile(fileName);

        Assertions.assertThat(testCsvInputStream).isEqualToIgnoringNewLines(validFile);
        Assertions.assertThat(outputResponse.getProcessResult()).isEqualTo(ProcessResult.SUCCESS);
    }

    @Test
    public void givenValidTransformedDocumentsWithNoDelimiterAndFixedWidthType_WhenProcessIsCalled_ThenValidFileIsOutput() throws IOException, LoadFileTypeException {
        fileName = "validLoadedFixedWidth.txt";
        transformMetadata = createFileTransformMetadata(FileDelimiter.NONE, FileType.FIXED_WIDTH);
        List<Map<String,String>> transformedDocuments = createValidTransformedDocuments();

        TransformToLoadDto transformToLoadDto = new TransformToLoadDto(transformedDocuments, header, footer, fileName, transformMetadata);

        OutputResponse outputResponse = loader.load(transformToLoadDto);

        String testCsvInputStream = new String(outputResponse.getFile(), Charset.defaultCharset());
        String validFile = buildStringFromFile(fileName);

        Assertions.assertThat(testCsvInputStream).isEqualToIgnoringNewLines(validFile);
        Assertions.assertThat(outputResponse.getProcessResult()).isEqualTo(ProcessResult.SUCCESS);
    }

    @Test
    public void givenNoTransformedDocuments_WhenProcessIsCalled_ThenEmptyFileIsOutput() throws IOException, LoadFileTypeException {
        fileName = "emptyCSV.csv";
        transformMetadata = createFileTransformMetadata(FileDelimiter.COMMA, FileType.CSV);
        List<Map<String,String>> transformedDocuments = new ArrayList<>();
        TransformToLoadDto transformToLoadDto = new TransformToLoadDto(transformedDocuments, header, footer, fileName, transformMetadata);

        OutputResponse outputResponse = loader.load(transformToLoadDto);

        String testInputStream = new String(outputResponse.getFile(), Charset.defaultCharset());

        Assertions.assertThat(testInputStream).isEmpty();
        Assertions.assertThat(outputResponse.getProcessResult()).isEqualTo(ProcessResult.SUCCESS_EMPTY);
    }


    private List<Map<String, String>> createValidTransformedDocuments(){
        List<Map<String, String>> transformedDocuments= new ArrayList<>();
        Map<String, String> empDocument1 = new HashMap<>();
        empDocument1.put("fields[0].firstName", "first1");
        empDocument1.put("fields[1].lastName", "last1");
        empDocument1.put("fields[2].employeeID", "x123456");
        Map<String, String> empDocument2 = new HashMap<>();
        empDocument2.put("fields[0].firstName", "first2");
        empDocument2.put("fields[1].lastName", "last2");
        empDocument2.put("fields[2].employeeID", "x234567");
        transformedDocuments.add(empDocument1);
        transformedDocuments.add(empDocument2);
        return transformedDocuments;
    }


    private TransformMetadata createFileTransformMetadata(FileDelimiter fileDelimiter, FileType fileType){
        EncryptionAttributes encryptionAttributes = new EncryptionAttributes(EncryptionType.PGP,"pathToKey");
        return new TransformMetadata("", fileType, fileDelimiter, "","", "", NullFormat.NULL ,SortingDirection.ASCENDING,"","", new ArrayList<>(), Charset.defaultCharset(), "", "", encryptionAttributes, false, new ArrayList<>());
    }


}
