package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;

/***
 * Function that removes any and all matches to a given regex string of characters from another string
 * Parameter 1: Regex string of characters to remove (e.g., "[^ a-zA-Z]")
 * Parameter 2: String to apply character removal
 */
public class RemoveGivenCharacters extends RemoveStringCharacters {

    @Override
    protected String getErrorMessage() {
        return "Cannot remove given characters to due to error:%s";
    }

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String param1 = getParameterFieldsStringConvertible(parameters.get(0), input, functionLibrary);
        String param2 = getParameterFieldsStringConvertible(parameters.get(1), input, functionLibrary);
        if (param1 == null) {
            throw new DSLTransformException("First parameter for RemoveGivenCharacters function cannot be null");
        }
        if (param2 == null) {
            return null;
        } else {
            return removeStringCharacters(param1, param2);
        }
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        String param1 = getParameterMetaDataStringConvertible(parameters.get(0), inputs, functionLibrary);
        String param2 = getParameterMetaDataStringConvertible(parameters.get(1), inputs, functionLibrary);
        if (param1 == null) {
            throw new DSLTransformException("First parameter for RemoveGivenCharacters function cannot be null");
        }
        if (param2 == null) {
            return null;
        } else {
            return removeStringCharacters(param1, param2);
        }
    }

    @Override
    protected String removeStringCharacters(String str) {
        throw new IllegalStateException("RemoveGivenCharacters function should provide regex string parameter to be removed");
    }

    protected String removeStringCharacters(String regexStringToRemove, String str) {
        return str.replaceAll(regexStringToRemove, "");
    }
}