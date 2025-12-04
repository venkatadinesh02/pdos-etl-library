package com.swacorp.pdos.etl.library.extract;

import com.swacorp.pdos.etl.library.document.AggregatedDocument;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.document.EncapsulatedDocument;
import com.swacorp.pdos.etl.library.document.JSONDocument;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.dto.ExtractToTransformDto;
import com.swacorp.pdos.etl.library.dto.Input;
import com.swacorp.pdos.etl.library.enumerable.TypeKey;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.model.FieldTransform;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Log4j2
public class Extractor {
    public static final String SORT_BY_FIELD_NAME = "sortByField";

    public ExtractToTransformDto extract(Input input) throws DSLParseException {
        Map<String, Node<?>> parsedFieldTransformations = parseFieldTransformations(input.getFieldTransformations());
        List<Document> parsedDocuments = parseInputDocuments(input.getInputDocuments(),
                input.getMetadata().getDuplicateOn(), input.getMetadata().getAggregateOn());
        Node<?> parsedHeader = Node.parse(input.getMetadata().getHeaderTemplate());
        Node<?> parsedFooter = Node.parse(input.getMetadata().getFooterTemplate());
        Node<?> parsedFileName = Node.parse(input.getMetadata().getFileNameTemplate());
        extractSortByField(input.getMetadata().getSortBy(), parsedFieldTransformations);
        return new ExtractToTransformDto(parsedFieldTransformations, input.getMetadata(), parsedHeader, parsedFooter,
                parsedFileName, parsedDocuments);
    }

    private List<Document> parseInputDocuments(List<String> inputDocuments, String duplicateOn,
                                               List<List<String>> aggregateOn) {
        if (StringUtils.isBlank(duplicateOn) && (aggregateOn == null || aggregateOn.isEmpty())) {
            return inputDocuments.stream().map(JSONDocument::new).collect(Collectors.toList());
        }
        else if (StringUtils.isBlank(duplicateOn)) {
            log.warn("The extractor was used to extract aggregate input documents. If multiple sets of documents need to be extracted then please use the RecursiveExtractor instead.");
            return AggregatedDocument.getAggregatedDocuments(aggregateOn, inputDocuments);
        }
        else {
            return EncapsulatedDocument.getEncapsulatedItems(inputDocuments, duplicateOn);
        }
    }

    private Map<String, Node<?>> parseFieldTransformations(List<FieldTransform> fieldTransformations)
            throws DSLParseException {
        Map<String, Node<?>> parsedFieldTransformations = new HashMap<>();
        StringBuilder exceptionString = new StringBuilder();
        for (FieldTransform field: fieldTransformations) {
            try {
                parsedFieldTransformations.put(field.getFieldName(), Node.parse(field.getTransformation()));
            } catch (DSLParseException e) {
                exceptionString.append("Parse Exception caught for field ").append(field.getFieldName()).append(": ")
                        .append(e.getMessage()).append("\n");
            }
        }
        if (exceptionString.toString().isEmpty()) {
            return parsedFieldTransformations;
        }
        else {
            throw new DSLParseException(exceptionString.toString());
        }
    }

    private void extractSortByField(String sortBy, Map<String, Node<?>> parsedFieldTransformations)
            throws DSLParseException {
        if (!StringUtils.isBlank(sortBy)) {
            TypeKey sortByFieldType = TypeKey.findByKey(sortBy.charAt(0));
            if (sortByFieldType != TypeKey.Literal) {
                Node<?> parsedSortByFields = Node.parse(sortBy);
                parsedFieldTransformations.put(SORT_BY_FIELD_NAME, parsedSortByFields);
            }
        }
    }
}
