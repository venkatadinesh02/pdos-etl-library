package com.swacorp.pdos.etl.library.document;

import com.swacorp.pdos.etl.library.enumerable.DocumentType;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.model.SupportingDocumentsModel;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

public class DocumentWithSupportDocuments implements Document {
    private Map<String, Map<String, Document>> supportingDocuments;
    private final Document mainDocument;
    private final String documentIdPath;

    private static String SUPPORTING_DOC_OPEN_STRING = "~";
    private static String SUPPORTING_DOC_CLOSE_STRING = SUPPORTING_DOC_OPEN_STRING;

    public DocumentWithSupportDocuments(Document mainDocument, String documentIdPath) {
        this.mainDocument = mainDocument;
        this.documentIdPath = documentIdPath;
        this.supportingDocuments = new HashMap<>();
    }

    //#not supported
    //public DocumentWithSupportDocuments(Map<String,Document>> supportingDocuments) {}


    //Requirement - all main documents are processed and added to extractedDocuments before supporting Documents processed
    public static List<Document> getDocumentsWithSupportingDocuments(SupportingDocumentsModel supportingDocumentMetadata,
                                                                     DocumentType typeOfMainDocument,
                                                                     List<String> documentStrings,
                                                                     List<Document> extractedDocuments,
                                                                     boolean isMainDocument) throws DSLTransformException {
        if (isMainDocument){
            switch(typeOfMainDocument) {
                case JSONDocument:
                    List<Document> JSONDocumentsFromDocumentStrings = documentStrings.stream().map(document -> new JSONDocument(document))
                            .collect(Collectors.toList());
                    List<DocumentWithSupportDocuments> DocumentsWithoutSupportDocuments = JSONDocumentsFromDocumentStrings.stream()
                                    .map(document -> new DocumentWithSupportDocuments(document, supportingDocumentMetadata.getDocumentIdPath())).collect(Collectors.toList());
                    extractedDocuments.addAll(DocumentsWithoutSupportDocuments);
                    break;
            }
        }
        else {
            switch(supportingDocumentMetadata.getDocumentType()) {
                case JSONDocument:
                    List<Document> JSONDocumentsFromDocumentStrings = documentStrings.stream().map(document -> new JSONDocument(document))
                            .collect(Collectors.toList());
                    updateDocumentsWithSupportDocuments(extractedDocuments, JSONDocumentsFromDocumentStrings, supportingDocumentMetadata);
            }
        }
        return extractedDocuments;
    }

    private static void updateDocumentsWithSupportDocuments(List<Document> incomingInputDocs, List<Document> incomingSupportDocs, SupportingDocumentsModel supportingDocumentsModel) throws DSLTransformException {
        for (Document supportDoc : incomingSupportDocs) {
            String supportMatchId = supportDoc.read(supportingDocumentsModel.getPathToIdInSupportingDocument());

            List<Document> documentMatches = incomingInputDocs.stream()
                    .filter(inputDoc -> {
                        try {
                            return supportMatchId.equals(inputDoc.read(supportingDocumentsModel.getPathToIdInMainDocument()));
                        } catch (DSLTransformException e) {
                            e.printStackTrace();
                            return false;
                        }
                    })
                    .collect(Collectors.toList());


            for(Document documentMatch : documentMatches){
                DocumentWithSupportDocuments documentWithSupportDocumentsMatch = (DocumentWithSupportDocuments) documentMatch;
                String outerMapKey = supportingDocumentsModel.getVariablePathKey();
                Map<String, Map<String, Document>> supportDocMap = documentWithSupportDocumentsMatch.getSupportingDocuments();
                Map<String, Document> innerSupportDocMap = supportDocMap.get(outerMapKey);
                if(innerSupportDocMap == null) {
                    innerSupportDocMap = new HashMap<>();
                }

                innerSupportDocMap.put(supportMatchId, supportDoc);
                supportDocMap.put(outerMapKey, innerSupportDocMap);

                documentWithSupportDocumentsMatch.supportingDocuments = supportDocMap;
            }
        }
    }

    @Override
    public <T> T read(String path) throws DSLTransformException {
        if (pathIsToSupportingDocument(path)) {
            Document supportingDocument = getSupportingDocument(path);
            return supportingDocument.read(sanitizeSupportDocPath(path));
        } else {
            return mainDocument.read(path);
        }
    }

    private String sanitizeSupportDocPath(String path){
        return path.replaceAll(SUPPORTING_DOC_OPEN_STRING+".*"+SUPPORTING_DOC_CLOSE_STRING,"");
    }

    //for if we ever need 1 to N relation between main doc and supporting docs, will need both path and id of supporting doc desired
    private Document getSpecificSupportingDocument(String path, String supportingDocId){
        String variablePathKey = getVariablePathKeyInPath(path);
        return this.supportingDocuments.get(variablePathKey).get(supportingDocId);
    }

    //currently returns the first document in the supporting doc map structure, so only path is necessary here
    public Document getSupportingDocument(String path) {
        String variablePathKey = getVariablePathKeyInPath(path);
        return this.supportingDocuments.get(variablePathKey).entrySet().stream().findFirst().get().getValue();
    }

    private String getVariablePathKeyInPath(String path) {
        return StringUtils.substringBetween(path, SUPPORTING_DOC_OPEN_STRING, SUPPORTING_DOC_CLOSE_STRING);
    }

    private boolean pathIsToSupportingDocument(String path) {
        return getVariablePathKeyInPath(path) != null;
    }


    @Override
    public String getDocumentID() {
        // return main document id, currently the JSONDocument main id is set to retrieve worker id
        // so need to grab it in this DocumentWithSupportDocuments rather than the underlying main document
        try {
            return this.mainDocument.read(documentIdPath);
        } catch (Exception e) {
            return null;
        }
    }

    public Map<String, Map<String, Document>> getSupportingDocuments() {
        return supportingDocuments;
    }
}
