package com.swacorp.pdos.etl.library.dto;

import com.swacorp.pdos.etl.library.model.TransformMetadata;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Getter
public class TransformToLoadDto {
    private final List<Map<String, String>> transformedDocuments;
    private final String header;
    private final String footer;
    private final String fileName;
    private final TransformMetadata transformMetadata;
}
