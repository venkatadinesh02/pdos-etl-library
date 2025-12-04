package com.swacorp.pdos.etl.library.function;

import com.jayway.jsonpath.PathNotFoundException;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

class CapitalizeFirstLetter implements Function<String> {

    CapitalizeFirstLetter() {}

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        try{
            Object transformedField = parameters.get(0).transformFields(input, functionLibrary);
            return capitalizeFirstLetter(transformedField);
        } catch(PathNotFoundException | ClassCastException e){
            throw new DSLTransformException(String.format("Cannot capitalize due to error: %s", e));
        }
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        try{
            Object transformedField = parameters.get(0).transformMetadata(inputs, functionLibrary);
            return capitalizeFirstLetter(transformedField);
        } catch(PathNotFoundException | ClassCastException e){
            throw new DSLTransformException(String.format("Cannot capitalize due to error: %s", e));
        }
    }

    private String capitalizeFirstLetter(Object transformedField) throws PathNotFoundException, ClassCastException{
        if(Objects.nonNull(transformedField) && !StringUtils.isBlank(transformedField.toString())){
            String field = transformedField.toString();
            Character capitalizedFirstCharacter = Character.toUpperCase(field.charAt(0));
            return capitalizedFirstCharacter + field.substring(1);
        }
        return null;
    }
}
