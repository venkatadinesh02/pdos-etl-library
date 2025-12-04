package com.swacorp.pdos.etl.library.dsl;

import com.jayway.jsonpath.JsonPathException;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;

import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

class CollectionVariable extends Variable<Collection<?>> {

    CollectionVariable(String pathToValue) {
        super(pathToValue);
    }

    @Override
    public Collection<?> transformFields(Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        //returns list of strings if path to value is an array of options
        List<Object> array = new ArrayList<>();
        try {
            array = input.read(pathToValue);
            if (array == null || array.size() == 0) {
                return null;
            } else {
                return getIntegerArray(array);
            }
        } catch(NumberFormatException integerException) {
            try {
                return getDoubleArray(array);
            } catch (NumberFormatException doubleException) {
                try {
                    return getBooleanArray(array);
                } catch (DSLParseException booleanException) {
                    try {
                        return getDateArray(array);
                    } catch (DateTimeParseException dateException) {
                        return array;
                    }
                }
            }
        } catch (JsonPathException e) {
            return null;
        }
    }

    private List<Integer> getIntegerArray(List<Object> array) {
        List<Integer> integerArray = new ArrayList<>();
        for (Object field : array) {
            if (field != null) {
                integerArray.add(Integer.parseInt(field.toString()));
            } else {
                integerArray.add(null);
            }
        }
        return integerArray;
    }

    private List<Double> getDoubleArray(List<Object> array) {
        List<Double> doubleArray = new ArrayList<>();
        for (Object field: array) {
            if (field != null) {
                doubleArray.add(Double.parseDouble(field.toString()));
            } else {
                doubleArray.add(null);
            }
        }
        return doubleArray;
    }

    private List<Boolean> getBooleanArray(List<Object> array) throws DSLParseException {
        if (array.get(0).toString().equalsIgnoreCase("true") || array.get(0).toString().equalsIgnoreCase("false")) {
            List<Boolean> booleanArray = new ArrayList<>();
            for (Object field: array) {
                if (field != null) {
                    booleanArray.add(Boolean.parseBoolean(field.toString()));
                } else {
                    booleanArray.add(null);
                }
            }
            return booleanArray;
        } else {
            throw new DSLParseException("Failed to parse text to boolean");
        }
    }

    private List<ZonedDateTime> getDateArray(List<Object> array) {
        List<ZonedDateTime> dateArray = new ArrayList<>();
        for (Object field: array) {
            if (field != null) {
                dateArray.add(ZonedDateTime.parse(field.toString(), DateLiteral.DATE_TIME_FORMATTER));
            } else {
                dateArray.add(null);
            }
        }
        return dateArray;
    }

}
