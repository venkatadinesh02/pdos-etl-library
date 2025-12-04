package com.swacorp.pdos.etl.library.load;

import com.swacorp.pdos.etl.library.dto.OutputResponse;
import com.swacorp.pdos.etl.library.dto.TransformToLoadDto;
import com.swacorp.pdos.etl.library.enumerable.FileType;
import com.swacorp.pdos.etl.library.enumerable.SortingDirection;
import com.swacorp.pdos.etl.library.enumerable.TypeKey;
import com.swacorp.pdos.etl.library.exception.LoadFileTypeException;
import com.swacorp.pdos.etl.library.model.TransformMetadata;
import org.apache.commons.lang3.StringUtils;

import java.io.FileNotFoundException;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;

import static com.swacorp.pdos.etl.library.extract.Extractor.SORT_BY_FIELD_NAME;

public class Loader implements Load{

    private DelimitedLoader delimitedLoader;

    @Override
    public OutputResponse load(TransformToLoadDto transformToLoadDto) throws FileNotFoundException, UnsupportedEncodingException, LoadFileTypeException {
        sort(transformToLoadDto.getTransformedDocuments(), transformToLoadDto.getTransformMetadata());
        FileType fileType = transformToLoadDto.getTransformMetadata().getFileType();
        switch(fileType){
            case CSV:
            case FIXED_WIDTH:
                delimitedLoader = delimitedLoader ==null?new DelimitedLoader(): delimitedLoader;
                return delimitedLoader.loadToFileFormatAndEncrypt(transformToLoadDto);
        }
        throw new LoadFileTypeException(String.format("FileType [%s] is not recognized for %s", fileType, transformToLoadDto.getFileName()));
    }

    @Override
    public List<Map<String, String>> sort(List<Map<String, String>> transformedDocuments,
                                          TransformMetadata transformMetadata) {


        final String sortBy = getFieldNameOfFieldToSortBy(transformMetadata.getSortBy());

        var sortingDirection = transformMetadata.getSortingDirection();

        if (StringUtils.isBlank(sortBy)) {
            //Don't sort
            return transformedDocuments;
        }

        if (sortingDirection == null) {
            sortingDirection = SortingDirection.ASCENDING;
        }

        transformedDocuments.sort(new DocumentComparator(sortBy, sortingDirection, transformMetadata.getNullFormat()));

        if (!isLiteralStatement(transformMetadata.getSortBy())) {
            for (Map<String, String> transformedDocument : transformedDocuments) {
                transformedDocument.remove(sortBy);
            }
        }
        return transformedDocuments;
    }

    private static String getFieldNameOfFieldToSortBy(String sortByMetadata) {
        if (StringUtils.isBlank(sortByMetadata)) {
            return sortByMetadata;
        }
        if (isLiteralStatement(sortByMetadata)) {
            return sortByMetadata.substring(1, sortByMetadata.length()-1);
        }
        else {
            return SORT_BY_FIELD_NAME;
        }
    }

    private static boolean isLiteralStatement(String statement) {
        return TypeKey.findByKey(statement.charAt(0)) == TypeKey.Literal;
    }
}

