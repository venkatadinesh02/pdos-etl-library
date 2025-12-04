package com.swacorp.pdos.etl.library.document;

import com.jayway.jsonpath.JsonPathException;
import com.swacorp.pdos.etl.library.exception.DSLParseRuntimeException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AggregatedDocument implements Document {

    @Getter
    private final Map<String, Object> fieldsAggregatedOn;

    @Getter
    private final int countOfDocumentsAggregated;

    AggregatedDocument(Map<String, Object> fieldsAggregatedOn, int countOfDocumentsAggregated) {
        this.fieldsAggregatedOn = fieldsAggregatedOn;
        this.countOfDocumentsAggregated = countOfDocumentsAggregated;
    }

    public static List<Document> getAggregatedDocuments(List<List<String>> fieldSetsToAggregateOn,
                                                        List<String> documentStrings) {
        List<JSONDocument> inputDocuments = documentStrings.stream().map(JSONDocument::new)
                .collect(Collectors.toList());
        Map<Object, List<JSONDocument>> aggregatedInputs = inputDocuments.stream()
                .collect(Collectors.groupingBy(doc -> {
                    try {
                        return getUniqueIdForAggregation(fieldSetsToAggregateOn, doc);
                    } catch (DSLParseRuntimeException e) {
                        e.printStackTrace();
                        throw e;
                    }
                }));

        List<Document> aggregatedDocuments = new ArrayList<>();
        for (Map.Entry<Object, List<JSONDocument>> aggregatedInputSet : aggregatedInputs.entrySet()) {

            // For simplicity and to support subsequent steps for transformation, the first field in a fieldSet will be
            // used as a key in an entry of fieldsAggregatedOn
            Map<String, Object> fieldsAggregatedOn = new HashMap<>();
            for (List<String> fieldSet : fieldSetsToAggregateOn) {
                // Key used to retrieve the value from the AggregatedDocument during transform
                String aggregatedOnKey = fieldSet.get(0);

                Object fieldValue = null;
                int i = 0;
                while (fieldValue == null || i < fieldSet.size()) {
                    try {
                        fieldValue = aggregatedInputSet.getValue().get(0).read(fieldSet.get(i));
                    } catch (JsonPathException ignored) {
                        // No action required yet, a DSLParseRuntimeException is thrown below if all fields yield a
                        // JsonPathException
                    }
                    i++;

                    // If a value cannot be retrieved from any fields in the fieldSet, throw a DSLParseRuntimeException
                    if (fieldValue == null && i == fieldSet.size()) {
                        throw new DSLParseRuntimeException(String.format(
                                "Unable to retrieve a value from any fields in fieldSet %s. Unable to aggregate.",
                                fieldSet));
                    }
                }

                fieldsAggregatedOn.put(aggregatedOnKey, fieldValue);
            }

            aggregatedDocuments.add(new AggregatedDocument(fieldsAggregatedOn, aggregatedInputSet.getValue().size()));
        }

        return aggregatedDocuments;
    }

    public static List<Document> getAggregatedDocuments(List<List<String>> fieldsToAggregateOn,
                                                        List<String> documentStrings,
                                                        List<Document> inputAggregateDocuments) {
        List<Document> aggregatedDocuments = getAggregatedDocuments(fieldsToAggregateOn, documentStrings);
        return combineAggregatedDocuments(aggregatedDocuments, inputAggregateDocuments);
    }

    private static List<Document> combineAggregatedDocuments(List<Document> aggregatedDocuments,
                                                             List<Document> inputAggregateDocuments) {
        Map<Map<String, Object>, Integer> mappedDocuments = aggregatedDocuments.stream()
                .map(AggregatedDocument.class::cast)
                .collect(Collectors.toMap(AggregatedDocument::getFieldsAggregatedOn,
                        AggregatedDocument::getCountOfDocumentsAggregated));

        for (Document doc : inputAggregateDocuments) {
            AggregatedDocument aggDoc = (AggregatedDocument) doc;
            Map<String, Object> fieldAggregatedOn = aggDoc.getFieldsAggregatedOn();
            if (mappedDocuments.containsKey(fieldAggregatedOn)) {
                mappedDocuments.put(fieldAggregatedOn,
                        aggDoc.getCountOfDocumentsAggregated() + mappedDocuments.get(fieldAggregatedOn));
            } else {
                mappedDocuments.put(fieldAggregatedOn, aggDoc.getCountOfDocumentsAggregated());
            }
        }

        return mappedDocuments.entrySet().stream()
                .map(doc -> new AggregatedDocument(doc.getKey(), doc.getValue()))
                .collect(Collectors.toList());
    }

    private static String getUniqueIdForAggregation(List<List<String>> groupingFieldSets, JSONDocument document) {
        StringBuilder uniqueId = new StringBuilder();
        for (List<String> fieldSet : groupingFieldSets) {
            String partialUniqueId = null;
            int i = 0;
            // Check for a value at each of the fields in the fieldSet. When multiple fields are present in a fieldSet,
            // it is expected that only one field will yield a value
            while (partialUniqueId == null || i < fieldSet.size()) {
                try {
                    partialUniqueId = document.read(fieldSet.get(i)).toString();
                } catch (JsonPathException ignored) {
                    // No action required yet, a DSLParseRuntimeException is thrown below if all fields yield a
                    // JsonPathException
                }
                i++;

                // If a value cannot be retrieved from any fields in the fieldSet, throw a DSLParseRuntimeException
                if (partialUniqueId == null && i >= fieldSet.size()) {
                    throw new DSLParseRuntimeException(String.format(
                        "Unable to retrieve a value from any fields in fieldSet %s. Unable to aggregate.",
                            fieldSet));
                }
            }

            uniqueId.append(partialUniqueId);
        }

        return uniqueId.toString();
    }

    @Override
    public <T> T read(String path) throws DSLTransformException {
        if (fieldsAggregatedOn.containsKey(path)) {
            return (T) fieldsAggregatedOn.get(path);
        }
        else {
            throw new DSLTransformException(String.format(
                    "Error reading variable %s from aggregated document. Variable was not aggregated on.", path));
        }
    }

    @Override
    public String getDocumentID ()  {
        if (fieldsAggregatedOn == null || fieldsAggregatedOn.isEmpty()) {
            return null;
        }
        else {
            return fieldsAggregatedOn.toString();
        }
    }
}
