package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.apache.commons.lang3.StringUtils;


import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import static com.swacorp.pdos.etl.library.dsl.DateVariable.getDateFromString;

public class GetMostRecentBPField extends GetFieldFromArray {

    private static final String COMPLETED_DATE_TIME_FIELD = "completedDateTime";

    @Override
    protected String getErrorMessage() {
        return "Cannot get most recent BP field due to error: %s";
    }

    @Override
    protected String getFieldFromArray(List<Map<String, String>> array, String fieldToSortOn, String directionToSort, String fieldToRetrieve) {
        return array.stream().filter(item ->  !StringUtils.isBlank(item.get(COMPLETED_DATE_TIME_FIELD)))
                .sorted(Comparator.comparing(item -> {
                    String date = ((HashMap<String, String>) item).get(COMPLETED_DATE_TIME_FIELD);
                    try {
                        return getDateFromString(date);
                    } catch (DSLTransformException e) {
                        throw new RuntimeException("Issue parsing date from a string", e);
                    }
                }).reversed())
                .map(item -> item.get(fieldToRetrieve))
                .map(Optional::ofNullable)
                .findFirst()
                .orElse(null)
                .map(Object::toString)
                .orElse(null);
    }
}