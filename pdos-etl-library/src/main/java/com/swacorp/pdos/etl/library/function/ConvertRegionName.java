package com.swacorp.pdos.etl.library.function;

import com.google.common.collect.HashBiMap;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import lombok.extern.log4j.Log4j2;

import java.util.AbstractMap;
import java.util.List;
import java.util.Map;

@Log4j2
public class ConvertRegionName extends FunctionBase<String> {
    @Override
    protected String getErrorMessage() {
        return "Cannot convert provided region due to error: %s";
    }
    private String notFoundMessage() {
        return "Cannot find region code on employee: %s";
    }

    private static final int REGION_CODE_LENGTH = 3;
    public static final String NOT_FOUND_SCENARIO = "N/A";

    private static final HashBiMap<String, String> REGION_MAP = HashBiMap.create(Map.<String, String>ofEntries(
            new AbstractMap.SimpleEntry<>("Alabama", "AL"),
            new AbstractMap.SimpleEntry<>("Alaska", "AK"),
            new AbstractMap.SimpleEntry<>("Arizona", "AZ"),
            new AbstractMap.SimpleEntry<>("Arkansas", "AR"),
            new AbstractMap.SimpleEntry<>("California", "CA"),
            new AbstractMap.SimpleEntry<>("Colorado", "CO"),
            new AbstractMap.SimpleEntry<>("Connecticut", "CT"),
            new AbstractMap.SimpleEntry<>("Delaware", "DE"),
            new AbstractMap.SimpleEntry<>("District of Columbia", "DC"),
            new AbstractMap.SimpleEntry<>("Florida", "FL"),
            new AbstractMap.SimpleEntry<>("Georgia", "GA"),
            new AbstractMap.SimpleEntry<>("Hawaii", "HI"),
            new AbstractMap.SimpleEntry<>("Idaho", "ID"),
            new AbstractMap.SimpleEntry<>("Illinois", "IL"),
            new AbstractMap.SimpleEntry<>("Indiana", "IN"),
            new AbstractMap.SimpleEntry<>("Iowa", "IA"),
            new AbstractMap.SimpleEntry<>("Kansas", "KA"),
            new AbstractMap.SimpleEntry<>("Kentucky", "KY"),
            new AbstractMap.SimpleEntry<>("Louisiana", "LA"),
            new AbstractMap.SimpleEntry<>("Maine", "ME"),
            new AbstractMap.SimpleEntry<>("Maryland", "MD"),
            new AbstractMap.SimpleEntry<>("Massachusetts", "MA"),
            new AbstractMap.SimpleEntry<>("Michigan", "MI"),
            new AbstractMap.SimpleEntry<>("Minnesota", "MN"),
            new AbstractMap.SimpleEntry<>("Mississippi", "MS"),
            new AbstractMap.SimpleEntry<>("Missouri", "MO"),
            new AbstractMap.SimpleEntry<>("Montana", "MT"),
            new AbstractMap.SimpleEntry<>("Nebraska", "NE"),
            new AbstractMap.SimpleEntry<>("Nevada", "NV"),
            new AbstractMap.SimpleEntry<>("New Hampshire", "NH"),
            new AbstractMap.SimpleEntry<>("New Jersey", "NJ"),
            new AbstractMap.SimpleEntry<>("New Mexico", "NM"),
            new AbstractMap.SimpleEntry<>("New York", "NY"),
            new AbstractMap.SimpleEntry<>("North Carolina", "NC"),
            new AbstractMap.SimpleEntry<>("North Dakota", "ND"),
            new AbstractMap.SimpleEntry<>("Ohio", "OH"),
            new AbstractMap.SimpleEntry<>("Oklahoma", "OK"),
            new AbstractMap.SimpleEntry<>("Oregon", "OR"),
            new AbstractMap.SimpleEntry<>("Pennsylvania", "PA"),
            new AbstractMap.SimpleEntry<>("Rhode Island", "RI"),
            new AbstractMap.SimpleEntry<>("South Carolina", "SC"),
            new AbstractMap.SimpleEntry<>("South Dakota", "SD"),
            new AbstractMap.SimpleEntry<>("Tennessee", "TN"),
            new AbstractMap.SimpleEntry<>("Texas", "TX"),
            new AbstractMap.SimpleEntry<>("Utah", "UT"),
            new AbstractMap.SimpleEntry<>("Vermont", "VT"),
            new AbstractMap.SimpleEntry<>("Virginia", "VA"),
            new AbstractMap.SimpleEntry<>("Washington", "WA"),
            new AbstractMap.SimpleEntry<>("West Virginia", "WV"),
            new AbstractMap.SimpleEntry<>("Wisconsin", "WI"),
            new AbstractMap.SimpleEntry<>("Wyoming", "WY"),
            new AbstractMap.SimpleEntry<>("American Samoa", "AS"),
            new AbstractMap.SimpleEntry<>("Guam", "GU"),
            new AbstractMap.SimpleEntry<>("Northern Mariana Islands", "MP"),
            new AbstractMap.SimpleEntry<>("Puerto Rico", "PR"),
            new AbstractMap.SimpleEntry<>("US Virgin Islands", "VI")
    ));

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String param1 = getParameterFieldsStringConvertible(parameters.get(0), input, functionLibrary);
        if (param1 == null) {
            return handleNotFoundScenario(input);
        }
        String result;
        if (param1.length() > REGION_CODE_LENGTH) {
            result = REGION_MAP.get(param1);
        } else {
            result = REGION_MAP.inverse().get(param1);
        }
//        PPLSVC-2752 temporary fix for not found region codes
//        if (result == null) {
//            throw new DSLTransformException("Could not convert region: " + param1);
//        } else {
//            return result;
//        }
        if(result == null){
            return handleNotFoundScenario(input);
        }
        return result;
// end temporary fix
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        String param1 = getParameterMetaDataStringConvertible(parameters.get(0), inputs, functionLibrary);
        if (param1 == null) {
            return handleNotFoundScenario(inputs.get(0));
        }
        String result;
        if (param1.length() > REGION_CODE_LENGTH) {
            result = REGION_MAP.get(param1);
        } else {
            result = REGION_MAP.inverse().get(param1);
        }
//        PPLSVC-2752 temporary fix for not found region codes
//        if (result == null) {
//            throw new DSLTransformException("Could not convert region: " + param1);
//        } else {
//            return result;
//        }
        if(result == null){
            return handleNotFoundScenario(inputs.get(0));
        }
        return result;
// end temporary fix
    }

    private String handleNotFoundScenario(Document input) {
        log.warn(String.format(notFoundMessage(), input.getDocumentID()));
        return NOT_FOUND_SCENARIO;
    }
}
