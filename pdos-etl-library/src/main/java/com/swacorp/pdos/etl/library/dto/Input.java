package com.swacorp.pdos.etl.library.dto;

import com.swacorp.pdos.etl.library.model.FieldTransform;
import com.swacorp.pdos.etl.library.model.TransformMetadata;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
@Getter
public class Input {
    private final List<String> inputDocuments;
    private final List<FieldTransform> fieldTransformations;
    private final TransformMetadata metadata;
}
