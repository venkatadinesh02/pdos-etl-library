package com.swacorp.pdos.etl.library.model;

import com.swacorp.pdos.etl.library.enumerable.FileDelimiter;
import com.swacorp.pdos.etl.library.enumerable.FileType;
import com.swacorp.pdos.etl.library.enumerable.NullFormat;
import com.swacorp.pdos.etl.library.enumerable.SortingDirection;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.nio.charset.Charset;
import java.util.List;

@RequiredArgsConstructor
@Getter
public class TransformMetadata {
    private final String fileNameTemplate;
    private final FileType fileType;
    private final FileDelimiter fileDelimiter;
    private final String dateFormat;
    private final String timeZone;
    private final String nullDateFormat;
    private final NullFormat nullFormat;
    private final SortingDirection sortingDirection;
    private final String sortBy;
    private final String duplicateOn;
    private final List<List<String>> aggregateOn;
    private final Charset fileEncoding;
    private final String headerTemplate;
    private final String footerTemplate;
    private final EncryptionAttributes encryptionAttributes;
    private final Boolean generateEmptyFile;
    private final List<SupportingDocumentsModel> supportingDocumentsModels;
}
