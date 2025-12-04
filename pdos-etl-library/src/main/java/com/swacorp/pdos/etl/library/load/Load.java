package com.swacorp.pdos.etl.library.load;

import com.swacorp.pdos.etl.library.dto.OutputResponse;
import com.swacorp.pdos.etl.library.dto.TransformToLoadDto;
import com.swacorp.pdos.etl.library.exception.LoadFileTypeException;
import com.swacorp.pdos.etl.library.model.TransformMetadata;

import java.io.FileNotFoundException;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;

public interface Load {
    OutputResponse load(TransformToLoadDto transformToLoadDto) throws FileNotFoundException, UnsupportedEncodingException, LoadFileTypeException;

    List<Map<String, String>> sort(List<Map<String, String>> transformedDocuments, TransformMetadata transformMetadata);
}
