package com.swacorp.pdos.etl.library.load;

import com.swacorp.pdos.etl.library.dto.OutputResponse;
import com.swacorp.pdos.etl.library.dto.TransformToLoadDto;

import java.io.FileNotFoundException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

abstract class AbstractFileLoader {

    abstract OutputResponse loadToFileFormatAndEncrypt(TransformToLoadDto transformToLoadDto) throws FileNotFoundException, UnsupportedEncodingException;

    List<List<String>> extractTransformedDocumentFields(List<Map<String, String>> transformedDocuments) {
        List<List<String>> transformedDocumentFields = new ArrayList<>();
        for (Map<String, String> transformedDocument : transformedDocuments) {
            List<String> fields = new ArrayList<>();
            TreeMap<String, String> orderedEmployee = new TreeMap<>(transformedDocument);
            for (Map.Entry<String, String> field : orderedEmployee.entrySet()) {
                fields.add(field.getValue());
            }
            transformedDocumentFields.add(fields);
        }
        return transformedDocumentFields;
    }
}
