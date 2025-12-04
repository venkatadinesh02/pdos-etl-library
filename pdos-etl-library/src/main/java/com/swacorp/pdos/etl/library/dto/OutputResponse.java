package com.swacorp.pdos.etl.library.dto;

import com.swacorp.pdos.etl.library.enumerable.ProcessResult;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class OutputResponse {
    private final String fileName;
    private final byte[] file;
    private final ProcessResult processResult;
}
