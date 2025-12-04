package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class GetBusinessProcessReason  extends FunctionBase<String> {

    private static final Map<String, Scenario> BUSINESS_PROCESS_SCENARIO_MAP = new HashMap<>();
    static {
        BUSINESS_PROCESS_SCENARIO_MAP.put("Termination", Scenario.COMBINE_CATEGORY_AND_TEXT);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Add Retiree Status", Scenario.COMBINE_CATEGORY_AND_TEXT);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Edit Position", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Remove Retiree Status", Scenario.COMBINE_CATEGORY_AND_TEXT);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Request Leave of Absence", Scenario.TEXT);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Propose Compensation Hire", Scenario.TEXT);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Request Compensation Change", Scenario.COMBINE_CATEGORY_AND_TEXT);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Change Job", Scenario.COMBINE_CATEGORY_AND_TEXT_WITHOUT_DUPLICATES);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Hire", Scenario.TEXT);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Request Return Leave of Absence", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Dependent Event", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Disability Self-Identification", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Veteran Status Identification", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Union Membership Event", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Onboarding", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Move Worker (Supervisory)", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Service Dates Change", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Title Change", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Change Organization Assignments for Worker", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Move Workers (By Organization)", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Home Contact Change", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Work Contact Change", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Edit Government IDs", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Edit Licenses", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Edit Other IDs", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Passports and Visa Change", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Legal Name Change", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Preferred Name Change", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Personal Information Change", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Change Emergency Contacts", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Assign Pay Group", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Manage Certifications", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("Edit Worker Additional Data Event", Scenario.NULL);
        BUSINESS_PROCESS_SCENARIO_MAP.put("No Show", Scenario.TEXT);
    }

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String businessProcessName = getParameterFieldsStringConvertible(parameters.get(0), input, functionLibrary);
        String businessProcessCategory = getParameterFieldsStringConvertible(parameters.get(1), input, functionLibrary);
        String businessProcessReasonText = getParameterFieldsStringConvertible(parameters.get(2), input, functionLibrary);
        if (StringUtils.isBlank(businessProcessName)) {
            return null;
        } else {
            return getBusinessProcessReason(businessProcessName, businessProcessCategory, businessProcessReasonText);
        }
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        String businessProcessName = getParameterMetaDataStringConvertible(parameters.get(0), inputs, functionLibrary);
        String businessProcessCategory = getParameterMetaDataStringConvertible(parameters.get(1), inputs, functionLibrary);
        String businessProcessReasonText = getParameterMetaDataStringConvertible(parameters.get(2), inputs, functionLibrary);
        if (StringUtils.isBlank(businessProcessName)) {
            return null;
        } else {
            return getBusinessProcessReason(businessProcessName, businessProcessCategory, businessProcessReasonText);
        }
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot get business process reason due to error: %s";
    }

    private String getBusinessProcessReason(String name, String category, String text) throws DSLTransformException {
        if (!BUSINESS_PROCESS_SCENARIO_MAP.containsKey(name)) {
            throw new DSLTransformException("Unidentified business process name encountered when getting business process reason");
        }
        Scenario scenario = BUSINESS_PROCESS_SCENARIO_MAP.get(name);
        switch (scenario) {
            case COMBINE_CATEGORY_AND_TEXT_WITHOUT_DUPLICATES:
                if (Objects.equals(category, text)) {
                    return text;
                } else {
                    return getCombinedCategoryAndText(category, text);
                }
            case COMBINE_CATEGORY_AND_TEXT:
                return getCombinedCategoryAndText(category, text);
            case TEXT:
                return text;
            default:
                return null;
        }
    }

    private String getCombinedCategoryAndText(String category, String text) {
        if (StringUtils.isBlank(text) || StringUtils.isBlank(category)) {
            return null;
        } else {
            return String.join(" > ", category, text);
        }
    }

    enum Scenario {
        COMBINE_CATEGORY_AND_TEXT,
        COMBINE_CATEGORY_AND_TEXT_WITHOUT_DUPLICATES,
        TEXT,
        NULL
    }
}
