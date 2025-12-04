package com.swacorp.pdos.etl.library.dto;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.model.TransformMetadata;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Getter
public class ExtractToTransformDto {
    private final Map<String, Node<?>> parsedFieldTransformations;
    private final TransformMetadata metadata;
    private final Node<?> header;
    private final Node<?> footer;
    private final Node<?> fileName;
    private final List<Document> inputDocuments;
}
