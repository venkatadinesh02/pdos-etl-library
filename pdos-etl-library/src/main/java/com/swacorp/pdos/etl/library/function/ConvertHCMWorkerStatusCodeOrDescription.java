package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** NOTE: As of 03/30/2022, we will be only converting status codes to descriptions and not descriptions to codes.
 *  Prior to these changes we had the ability to convert between status codes to descriptions and from descriptions to
 *      status codes. However, since we have 2 different status codes which map to the same description, it became
 *      apparent that the description to status code mapping could be problematic. Furthermore, after some investigation
 *      , it was found that the description to status code mapping wasn't even in use. Therefore, it was deprecated.
 */
@Log4j2
public class ConvertHCMWorkerStatusCodeOrDescription extends FunctionBase<String> {

    private static final String DESCRIPTION_NOT_FOUND_LOG = "Could not find associated description for personnel status code %s on document: %s";
    private static final Map<String, String> PERSONNEL_STATUS_MAP = new HashMap<>();
    static {
        PERSONNEL_STATUS_MAP.put("A", "Active");
        PERSONNEL_STATUS_MAP.put("L", "Inactive");
        PERSONNEL_STATUS_MAP.put("I", "Inactive");
        PERSONNEL_STATUS_MAP.put("R", "Retired");
        PERSONNEL_STATUS_MAP.put("S", "Separated");
        PERSONNEL_STATUS_MAP.put("T", "Terminated");
        PERSONNEL_STATUS_MAP.put("P", "Prehire");
        PERSONNEL_STATUS_MAP.put("C", "Cancelled");
    }

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String personnelStatusCodeOrDescription = getParameterFieldsStringConvertible(parameters.get(0), input, functionLibrary);
        if (StringUtils.isBlank(personnelStatusCodeOrDescription)) {
            return null;
        }
        // NOTE: As of 03/30/2022, we will be only converting status codes to descriptions and not descriptions to codes.
        String description = getPersonnelStatusDescription(personnelStatusCodeOrDescription);
        if (description == null) {
            log.warn(String.format(DESCRIPTION_NOT_FOUND_LOG, personnelStatusCodeOrDescription, input));
        }
        return description;
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        String personnelStatusCodeOrDescription = getParameterMetaDataStringConvertible(parameters.get(0), inputs, functionLibrary);
        if (StringUtils.isBlank(personnelStatusCodeOrDescription)) {
            return null;
        }
        // NOTE: As of 03/30/2022, we will be only converting status codes to descriptions and not descriptions to codes.
        String description = getPersonnelStatusDescription(personnelStatusCodeOrDescription);
        if (description == null) {
            log.warn(String.format(DESCRIPTION_NOT_FOUND_LOG, personnelStatusCodeOrDescription, inputs.get(0)));
        }
        return description;
    }

    private String getPersonnelStatusDescription(String personnelStatusCode) {
        return PERSONNEL_STATUS_MAP.getOrDefault(personnelStatusCode.toUpperCase(), null);
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot get personnel status description due to error: %s";
    }
}
