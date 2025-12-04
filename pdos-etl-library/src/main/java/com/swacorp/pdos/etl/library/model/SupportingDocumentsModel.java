package com.swacorp.pdos.etl.library.model;

import com.swacorp.pdos.etl.library.enumerable.DocumentType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class SupportingDocumentsModel {
    private final String location;
    private final String variablePathKey;
    private final String pathToIdInSupportingDocument;
    private final String pathToIdInMainDocument;
    private final String documentIdPath;
    private final DocumentType documentType;
    private final boolean discardUnpaired;
}
