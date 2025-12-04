package com.swacorp.pdos.etl.library.document;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;

public class JSONDocument implements Document {

    private final DocumentContext documentContext;
    private static final String DOCUMENT_ID_PATH = "$.worker.personnelNumber";

    public JSONDocument(String json) {
        this.documentContext = JsonPath.parse(json);
    }
    @Override
    public <T> T read(String path) {
        return documentContext.read(path);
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
