package com.swacorp.pdos.etl.library.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class FieldTransform {
    private final String fieldName;
    private final String transformation;
}
