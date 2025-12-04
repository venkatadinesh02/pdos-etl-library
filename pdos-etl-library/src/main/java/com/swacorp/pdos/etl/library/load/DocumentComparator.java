package com.swacorp.pdos.etl.library.load;

import com.swacorp.pdos.etl.library.enumerable.NullFormat;
import com.swacorp.pdos.etl.library.enumerable.SortingDirection;

import java.util.Comparator;
import java.util.Map;

class DocumentComparator implements Comparator<Map<String, String>> {

    private final String sortField;
    private final SortingDirection sortingDirection;
    private final NullFormat nullFormat;

    public DocumentComparator(final String sortField, SortingDirection sortingDirection, NullFormat nullFormat){

        this.sortField = sortField;
        this.sortingDirection = sortingDirection;
        this.nullFormat = nullFormat;
    }

    @Override
    public int compare(Map<String, String> o1, Map<String, String> o2) {

        final String o1Value = o1.get(sortField);
        final String o2Value = o2.get(sortField);

        final boolean o1HasField = o1.containsKey(sortField) && !o1Value.equals(nullFormat.getPlaceholder());
        final boolean o2HasField = o2.containsKey(sortField) && !o2Value.equals(nullFormat.getPlaceholder());

        int compareValue;

        //Objects with missing or null values get de-prioritized
        if(!o1HasField && o2HasField) {
            compareValue = 1;
        } else if (o1HasField && !o2HasField) {
            compareValue = -1;
        } else if(!o1HasField && !o2HasField) {
            compareValue = 0;
        } else {
            compareValue = compareValues(o1Value, o2Value);
        }

        if(sortingDirection == SortingDirection.DESCENDING) {
            compareValue *= -1;
        }

        return compareValue;
    }

    private static int compareValues(String s1, String s2){
        if (isNumber(s1) && isNumber(s2)){
            return Integer.parseInt(s1) - Integer.parseInt(s2);
        }
        return s1.compareTo(s2);
    }

    private static boolean isNumber(String s){
        return s.matches("[-+]?\\d*\\.?\\d+");
    }
}
