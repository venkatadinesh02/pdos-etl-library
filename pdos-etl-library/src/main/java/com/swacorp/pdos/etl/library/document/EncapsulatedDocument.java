package com.swacorp.pdos.etl.library.document;

import com.jayway.jsonpath.JsonPathException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import net.minidev.json.JSONArray;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EncapsulatedDocument implements Document {

    private Map<String, Object> encapsulatedItem;

    private int documentKey;

    private Map<Integer, Document> documents;

    private String pathToEncapsulatedItems;

    private String pathToRemoveFromEncapsulatedItemPath;

    private final static String DOCUMENT_ID_PATH = "$.worker.personnelNumber";

    EncapsulatedDocument(Map<String, Object> encapsulatedItem, Map<Integer, Document> documents, int documentKey, String pathToEncapsulatedItems) {
        this.encapsulatedItem = encapsulatedItem;
        this.documentKey = documentKey;
        this.documents = documents;
        this.pathToEncapsulatedItems = pathToEncapsulatedItems;
        this.pathToRemoveFromEncapsulatedItemPath = pathToEncapsulatedItems + ".";
    }

    public static List<Document> getEncapsulatedItems(List<String> documents, String pathToEncapsulatedItems) {
        Map<Integer, Document> parsedDocuments = new HashMap<>();
        List<Document> encapsulatedItems = new ArrayList<>();
        int key = 0;
        for (String document: documents) {
            Document parsedDocument = new JSONDocument(document);
            parsedDocuments.put(key, parsedDocument);
            List<Map<String, Object>> encapsulatedValues = getEncapsulatedValues(parsedDocument, pathToEncapsulatedItems);
            if (encapsulatedValues == null) {
                encapsulatedItems.add(new EncapsulatedDocument(null, parsedDocuments, key, pathToEncapsulatedItems));
            } else {
                for (Map<String, Object> encapsulatedItem : encapsulatedValues) {
                    encapsulatedItems.add(new EncapsulatedDocument(encapsulatedItem, parsedDocuments, key, pathToEncapsulatedItems));
                }
            }
            key++;
        }
        return encapsulatedItems;
    }

    private static List<Map<String, Object>> getEncapsulatedValues(Document document, String pathToEncapsulatedItems) {
        try {
            List<Map<String, Object>> array = document.read(pathToEncapsulatedItems);
            if (array == null || array.isEmpty()) {
                return null;
            } else {
                return array;
            }
        } catch (JsonPathException | DSLTransformException e) {
            return null;
        }
    }

    @Override
    public <T> T read(String path) throws DSLTransformException {
        if (path.contains(pathToEncapsulatedItems)) {
            if (encapsulatedItem == null) {
                return null;
            } else {
                String pathToVariable = path.replace(pathToRemoveFromEncapsulatedItemPath, "");

                JSONArray nestedArray = findNestedArray(pathToVariable);
                if (nestedArray != null) {
                    return readNestedArray(nestedArray, pathToVariable);
                } else {
                    return (T) encapsulatedItem.get(pathToVariable);
                }
            }
        } else {
            return documents.get(documentKey).read(path);
        }
    }

    // Helper function to allow an encapsulatedItem to access data inside a nested array
    // See ES_EC_Dependent consumer for an example
    private <T> T readNestedArray(JSONArray nestedArray, String pathToVariable) throws DSLTransformException {
        // Get index of requested object, e.g. the 0 in nameDatas[0].formattedName
        int index = Integer.parseInt(pathToVariable.substring(pathToVariable.indexOf('[') + 1, pathToVariable.indexOf(']')));

        if (index >= nestedArray.size()) {
            throw new DSLTransformException(
                    "Need at least " + (index + 1) + " values in nested array for transformation " + pathToEncapsulatedItems);
        }

        Object nestedObject = nestedArray.get(index);
        if (nestedObject instanceof HashMap) {
            String nestedKey = pathToVariable.substring(pathToVariable.indexOf(']') + 2);
            HashMap<Object, Object> map = (HashMap<Object, Object>) nestedObject;
            return (T) map.get(nestedKey);
        } else {
            return (T) nestedObject;
        }
    }

    // Helper function to search a path for an array access (ex. "[0]") and return the JSONArray that it's referencing
    // Return null if no array is referenced in the path
    private JSONArray findNestedArray(String pathToVariable) {
        if (pathToVariable.contains("[") && pathToVariable.indexOf('[') < pathToVariable.indexOf(']')) {
            String[] splitPath = pathToVariable.split("\\.");

            int i = 0;
            while (i < splitPath.length && !splitPath[i].contains("[")) {
                encapsulatedItem = (HashMap) encapsulatedItem.get(splitPath[i]);
                i++;
            }

            Object bracketedField = encapsulatedItem.get(splitPath[i].substring(0, splitPath[i].indexOf('[')));
            return bracketedField instanceof JSONArray ? (JSONArray) bracketedField : null;
        }

        return null;
    }

    @Override
    public String getDocumentID() {
        try {
            return read(DOCUMENT_ID_PATH);
        } catch (Exception e) {
            return null;
        }
    }
}
