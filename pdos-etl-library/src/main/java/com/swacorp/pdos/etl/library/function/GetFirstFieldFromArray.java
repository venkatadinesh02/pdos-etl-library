package com.swacorp.pdos.etl.library.function;

import java.util.List;
import java.util.Map;

public class GetFirstFieldFromArray extends GetFieldFromArray {

    @Override
    protected String getErrorMessage() {
        return "Cannot get first field from array due to error: %s";
    }

    @Override
    protected String getFieldFromArray(List<Map<String, String>> array, String fieldToSortOn, String directionToSort, String fieldToRetrieve) {
        if (array.isEmpty()) {
            return null;
        } else {
            return array.get(0).get(fieldToRetrieve);
        }
    }
}
