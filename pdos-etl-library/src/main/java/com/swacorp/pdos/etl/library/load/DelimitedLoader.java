package com.swacorp.pdos.etl.library.load;

import com.swacorp.pdos.etl.library.dto.OutputResponse;
import com.swacorp.pdos.etl.library.dto.TransformToLoadDto;
import com.swacorp.pdos.etl.library.enumerable.ProcessResult;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;

import java.io.FileNotFoundException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.util.List;

@Log4j2
class DelimitedLoader extends AbstractFileLoader {

    @Override
    OutputResponse loadToFileFormatAndEncrypt(TransformToLoadDto transformToLoadDto) throws FileNotFoundException, UnsupportedEncodingException {
        List<List<String>> transformedDocumentFields = extractTransformedDocumentFields(transformToLoadDto.getTransformedDocuments());
        StringBuilder csvBuilder = createCSVStringBuilder(transformToLoadDto, transformedDocumentFields);
        return saveCSVFile(csvBuilder,transformedDocumentFields, transformToLoadDto);
    }

    StringBuilder createCSVStringBuilder(TransformToLoadDto transformToLoadDto, List<List<String>> transformedDocumentFields){
        StringBuilder csvBuilder = new StringBuilder();
        if(!StringUtils.isBlank(transformToLoadDto.getHeader())){
            csvBuilder.append(transformToLoadDto.getHeader());
            csvBuilder.append("\n");
        }
        String delimiter = transformToLoadDto.getTransformMetadata().getFileDelimiter().getDelimiterType();
        for (List<String> fields : transformedDocumentFields) {
            csvBuilder.append(String.join(delimiter, fields));
            csvBuilder.append("\n");
        }
        if(!StringUtils.isBlank(transformToLoadDto.getFooter())){
            csvBuilder.append(transformToLoadDto.getFooter());
        }
        return csvBuilder;
    }

    OutputResponse saveCSVFile(StringBuilder csvBuilder, List<List<String>> transformedDocumentFields, TransformToLoadDto transformToLoadDto) throws FileNotFoundException, UnsupportedEncodingException {
        String fileName = transformToLoadDto.getFileName();
        Charset fileEncoding = transformToLoadDto.getTransformMetadata().getFileEncoding();
        byte[] file = csvBuilder.toString().getBytes(fileEncoding);
        if (csvBuilder.toString().isEmpty()) {
            return new OutputResponse(fileName, file, ProcessResult.SUCCESS_EMPTY);
        }
        return new OutputResponse(fileName, file, ProcessResult.SUCCESS);
    }
}
