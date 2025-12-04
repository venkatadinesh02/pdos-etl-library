package com.swacorp.pdos.etl.library.transfom;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.dto.ExtractToTransformDto;
import com.swacorp.pdos.etl.library.dto.TransformToLoadDto;
import com.swacorp.pdos.etl.library.enumerable.FileType;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Transformer {

    private static final ZonedDateTime ZONED_DATE_TIME_NULL = ZonedDateTime.of(1111,1,1,1,1,1,1, ZoneId.of("UTC"));

    public TransformToLoadDto transform(ExtractToTransformDto extractToTransformDto) throws DSLTransformException {
        final List<Map<String, String>> transformedDocuments = createTransformedDocuments(extractToTransformDto);
        final String header = createMetaDataTransformation(extractToTransformDto.getHeader(),
                extractToTransformDto.getInputDocuments());
        final String footer = createMetaDataTransformation(extractToTransformDto.getFooter(),
                extractToTransformDto.getInputDocuments());
        final String fileName = createMetaDataTransformation(extractToTransformDto.getFileName(),
                extractToTransformDto.getInputDocuments());
        return new TransformToLoadDto(transformedDocuments, header, footer, fileName,
                extractToTransformDto.getMetadata());
    }

    private List<Map<String, String>> createTransformedDocuments(ExtractToTransformDto extractToTransformDto)
            throws DSLTransformException {
        final List<Document> inputDocuments = extractToTransformDto.getInputDocuments();
        final Map<String, Node<?>> parsedFieldTransformations = extractToTransformDto.getParsedFieldTransformations();
        var functionLibrary = FunctionLibrary.getInstance();
        List<Map<String, String>> transformedDocuments = new ArrayList<>();
        var exceptionString = new StringBuilder();
        var docCounter = 1;
        for (Document document : inputDocuments) {
            Map<String, String> transformedDocument = new HashMap<>();
            for (Map.Entry<String, Node<?>> field : parsedFieldTransformations.entrySet()) {
                try {
                    String transformedValue =
                            createFieldTransformation(field, document, functionLibrary, extractToTransformDto);
                    transformedDocument.put(field.getKey(), transformedValue);
                } catch (DSLTransformException e) {
                        exceptionString.append(String.format("Transform Exception caught for field %s for document %s out of %s : %s %n",
                                field.getKey(), docCounter, inputDocuments.size(), e.getMessage()));
                        exceptionString.append(String.format("documentID : %s %n", document.getDocumentID()));
                } catch (Exception e) {
                    throw new DSLTransformException(String.format(
                            "There was an issue during the transformation process : %s %n documentID: %s %n field: %s",
                            e.getClass().getCanonicalName(), document.getDocumentID(), field.getKey()));
                }
            }
            transformedDocuments.add(transformedDocument);
            docCounter++;
        }
        if (!exceptionString.toString().isEmpty()) {
            throw new DSLTransformException(exceptionString.toString());
        } else {
            return transformedDocuments;
        }
    }

    private String createMetaDataTransformation(Node<?> function, List<Document> inputDocuments)
            throws DSLTransformException {
        var functionLibrary = FunctionLibrary.getInstance();
        return function.transformMetadata(inputDocuments, functionLibrary).toString();
    }

    private String createFieldTransformation(Map.Entry<String, Node<?>> field, Document document,
                                             FunctionLibrary functionLibrary,
                                             ExtractToTransformDto extractToTransformDto) throws DSLTransformException {
        final String null_field = extractToTransformDto.getMetadata().getNullFormat().getPlaceholder();
        final String null_date = extractToTransformDto.getMetadata().getNullDateFormat();
        String transformedValue = null;
        Object transformObject = field.getValue().transformFields(document, functionLibrary);
        String dateFormat = extractToTransformDto.getMetadata().getDateFormat();
        String dateZoneId = extractToTransformDto.getMetadata().getTimeZone();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat).withZone(ZoneId.of(dateZoneId));
        if (!Objects.isNull(transformObject)) {
            if (transformObject instanceof ZonedDateTime) {
                transformedValue = ((ZonedDateTime) transformObject).format(formatter);
                transformedValue = ((ZonedDateTime) transformObject).isEqual(ZONED_DATE_TIME_NULL) ?
                        null_date : transformedValue;
            } else if (FileType.CSV.equals(extractToTransformDto.getMetadata().getFileType())) {

                // If empty CSV values are present, replace with null placeholder.
                // Otherwise, if the CSV file's delimiter, double quotes, or newline characters (\n \r\n) are present in
                // the value, wrap the value in double quotes. Further, if double-quotes are present in a double-quote
                // escaped value, they themselves are escaped with a preceding double quote
                if (transformObject.toString().isEmpty()) {
                    transformedValue = null_field;
                } else if (csvValueNeedsEscaping(extractToTransformDto, transformObject)) {
                    transformedValue = String.format("%s%s%s",
                            "\"", transformObject.toString().replace("\"", "\"\""), "\"");
                } else {
                    transformedValue = transformObject.toString();
                }
            } else {
                transformedValue = transformObject.toString();
            }
        } else {
            transformedValue = null_field;
        }

        return transformedValue;
    }

    // Helper function, determines whether CSV escaping is needed
    private boolean csvValueNeedsEscaping(ExtractToTransformDto extractToTransformDto, Object transformObject) {
        // Escaping is needed if a value contains the CSV delimiter, double quotes, or CRLF
        return transformObject.toString().contains(extractToTransformDto.getMetadata().getFileDelimiter()
                .getDelimiterType()) ||
                transformObject.toString().contains("\"") ||
                transformObject.toString().contains("\n") ||
                transformObject.toString().contains("\r\n");
    }
}