package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;

public class INT5078_Shoebox_Status extends FunctionBase<String>{
    private static final String IN_FLIGHT = "In-Flight";

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String department = getParameterField(parameters.get(0), input, functionLibrary, String.class);
        String personnelStatusCode = getParameterField(parameters.get(1), input, functionLibrary, String.class);

        if (IN_FLIGHT.equals(department) || personnelStatusCode.equals("L")) {
            personnelStatusCode = "I";
        }

        return personnelStatusCode;
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        throw new DSLTransformException("Cannot get Shoebox Status for a field. Only for a header, footer, or title.");
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot get Shoebox Status Code due to error: %s";
    }
}
