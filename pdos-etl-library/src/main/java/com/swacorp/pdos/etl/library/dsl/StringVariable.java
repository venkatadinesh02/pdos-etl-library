package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;

class StringVariable extends Variable<String> {

    StringVariable(String pathToValue) {
        super(pathToValue);
    }

    @Override
    public String transformFields(Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        return getVariableString(input);
    }
}
