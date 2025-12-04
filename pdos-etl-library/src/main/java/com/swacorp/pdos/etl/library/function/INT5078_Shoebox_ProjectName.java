package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import java.util.Arrays;
import java.util.List;

public class INT5078_Shoebox_ProjectName extends FunctionBase<String> {
    private static final String FACILITIES = "Facilities";
    private static final String TECH_OPS = "Technical Operations";
    private static final String FLIGHT_OPS = "Flight Ops";
    private static final String SIM_TECH = "Simulator Tech";
    private static final String HDQ = "HDQ";
    private static final String IN_FLIGHT = "In-Flight";
    private static final String GO_ASSURANCE = "GO Assurance";

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String projectName;
        String department = getParameterField(parameters.get(0), input, functionLibrary, String.class);
        String positionTitle = getParameterField(parameters.get(1), input, functionLibrary, String.class);
        String facilityName = getParameterField(parameters.get(2), input, functionLibrary, String.class);
        String jobCode = getParameterField(parameters.get(3), input, functionLibrary, String.class);

        if (isJobCode(jobCode)) {
            projectName = GO_ASSURANCE;
        }

        else {
            // Rule 1
            if (FACILITIES.equals(department)) {
                projectName = facilityName + " " + FACILITIES + " MX";
            }

            // Rule 2
            else if (TECH_OPS.equals(department) && isInFacility(facilityName)) {
                projectName = facilityName + " MX";
            }

            // Rule 3
            else if (FLIGHT_OPS.equals(department) && SIM_TECH.equals(positionTitle) && HDQ.equals(facilityName)) {
                projectName = facilityName + " SIMs";
            }

            //Rule 6
            else if (isJobCode(jobCode)) {
                projectName = GO_ASSURANCE;
            }

            // Rule 4
            else {
                projectName = facilityName;
            }
        }
        // Rule 5
        if (IN_FLIGHT.equals(department)) {
            projectName = IN_FLIGHT;
        }

        return projectName;
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        throw new DSLTransformException("Cannot get Shoebox Project Name for a field. Only for a header, footer, or title.");
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot get Shoebox Project Name due to error: %s";
    }

    static public boolean isInFacility(String facility) {
         List<String> facilities = Arrays.asList("ATL", "BNA", "BWI", "DEN", "FLL", "HOU", "IND", "LAS", "LAX", "MCI", "MCO",
                "MDW", "MIA", "MKE", "OAK", "PHL", "PHX", "SAN", "SJC", "SLC", "SMF", "STL", "TPA");
        return facilities.contains(facility);
    }

    static public boolean isJobCode(String jobCode) {
        List<String> jobCodes = Arrays.asList("114E", "165D", "232B", "768C", "934D");
        return jobCodes.contains(jobCode);
    }
}