package com.swacorp.pdos.etl.library.model;

import com.swacorp.pdos.etl.library.enumerable.EncryptionType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
@Getter
public class EncryptionAttributes {
    private final EncryptionType encryptionType;
    private final String pathToKey;
}
