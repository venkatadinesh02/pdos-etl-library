package com.swacorp.pdos.etl.library.extract;

import com.swacorp.pdos.etl.library.document.AggregatedDocument;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.document.DocumentWithSupportDocuments;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.dto.RecursiveInput;
import com.swacorp.pdos.etl.library.dto.ExtractToTransformDto;
import com.swacorp.pdos.etl.library.enumerable.DocumentType;
import com.swacorp.pdos.etl.library.enumerable.TypeKey;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.model.FieldTransform;
import com.swacorp.pdos.etl.library.model.SupportingDocumentsModel;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecursiveExtractor {

    public static final String SORT_BY_FIELD_NAME = "sortByField";

    public ExtractToTransformDto extract(RecursiveInput input) throws DSLParseException, DSLTransformException {
        Map<String, Node<?>> parsedFieldTransformations = parseFieldTransformations(input.getFieldTransformations());
        List<Document> parsedDocuments = null;
        //if input strings in input are null, we want to call finalExtract(input) method to run final extract tasks (ex. clear unpaired DocumentsWithSupportDocuments)
        if (input.getInputDocuments() == null){
            finalExtract(input);
            parsedDocuments = input.getInputExtractedDocuments();
        }
        else {
            parsedDocuments = parseInputDocuments(input);
        }
        Node<?> parsedHeader = Node.parse(input.getMetadata().getHeaderTemplate());
        Node<?> parsedFooter = Node.parse(input.getMetadata().getFooterTemplate());
        Node<?> parsedFileName = Node.parse(input.getMetadata().getFileNameTemplate());
        extractSortByField(input.getMetadata().getSortBy(), parsedFieldTransformations);

        return new ExtractToTransformDto(parsedFieldTransformations, input.getMetadata(), parsedHeader, parsedFooter,
                parsedFileName, parsedDocuments);
    }

    private List<Document> parseInputDocuments(RecursiveInput input) throws DSLParseException, DSLTransformException {
        // If no supportingDocumentsModels received, is AggregatedDocument(s)
        if (!isDocumentWithSupportDocumentsInput(input)) {
            return parseInputDocuments(input.getInputDocuments(), input.getInputExtractedDocuments(),
                    input.getMetadata().getAggregateOn());
        }
        //if supportingDocumentsModels received, is DocumentWithSupportDocuments
        else {
            boolean isMainDocument = true;
            SupportingDocumentsModel targetSupportingDocumentsModel =
                    input.getMetadata().getSupportingDocumentsModels().get(0);
            for (SupportingDocumentsModel model : input.getMetadata().getSupportingDocumentsModels()) {
                if(model.getLocation().equals(input.getLocation())) {
                    targetSupportingDocumentsModel = model;
                    isMainDocument = false;
                }
            }
            return parseInputDocuments(targetSupportingDocumentsModel, DocumentType.JSONDocument,
                    input.getInputDocuments(), input.getInputExtractedDocuments(), isMainDocument);
        }
    }

    private List<Document> parseInputDocuments(List<String> inputDocuments, List<Document> aggregateDocuments,
                                               List<List<String>> aggregateOn) throws DSLParseException {
        if (aggregateOn == null || aggregateOn.isEmpty()) {
            throw new DSLParseException("AggregateOn does not have any fields to aggregate input documents on.  The Rescursive extractor must only be used for documents with Aggregation enabled or for documents with support documents.");
        }
        else {
            return AggregatedDocument.getAggregatedDocuments(aggregateOn, inputDocuments, aggregateDocuments);
        }
    }

    private List<Document> parseInputDocuments(SupportingDocumentsModel supportingDocumentMetadata,
                                               DocumentType typeOfMainDocument, List<String> documentStrings,
                                               List<Document> extractedDocuments, Boolean isMainDocument)
            throws DSLTransformException {
        return DocumentWithSupportDocuments.getDocumentsWithSupportingDocuments(supportingDocumentMetadata,
                typeOfMainDocument, documentStrings, extractedDocuments, isMainDocument);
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

    private boolean isDocumentWithSupportDocumentsInput(RecursiveInput input) {
        return (!input.getMetadata().getSupportingDocumentsModels().isEmpty());
    }

    private void finalExtract(RecursiveInput input) {
        if(isDocumentWithSupportDocumentsInput(input)) {
            documentWithSupportDocumentsFinalExtract(input);
        }
    }

    //all final extract tasks related to documentWithSupportDocuments
    private void documentWithSupportDocumentsFinalExtract(RecursiveInput input) {
        removeUnpairedDocuments(input);
    }

    private void removeUnpairedDocuments(RecursiveInput input) {
        List<Document> unPairedDocuments = new ArrayList<>();
        for (SupportingDocumentsModel model : input.getMetadata().getSupportingDocumentsModels()) {
            if(model.isDiscardUnpaired()){
                for (Document document : input.getInputExtractedDocuments()) {
                    DocumentWithSupportDocuments documentWithSupportDocuments = (DocumentWithSupportDocuments) document;
                    if (documentWithSupportDocuments.getSupportingDocuments().isEmpty()){
                        unPairedDocuments.add(document);
                    }
                }
                input.getInputExtractedDocuments().removeAll(unPairedDocuments);
            }
        }
    }
}
