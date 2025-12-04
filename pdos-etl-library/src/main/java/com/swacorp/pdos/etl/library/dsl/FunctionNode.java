package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.function.Function;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;
import com.swacorp.pdos.etl.library.function.FunctionName;
import lombok.Getter;

import java.util.List;

class FunctionNode<R> extends Node<R> {
    @Getter
    private List<Node<?>> parameters;
    private FunctionName name;

    FunctionNode(List<Node<?>> parameters, FunctionName name) throws DSLParseException {
        if (name.validNumberOfParameters(parameters.size())) {
            this.parameters = parameters;
            this.name = name;
        }
        else {
            throw new DSLParseException(String.join(" ","Function has the wrong number of parameters:", name.name()));
        }
    }

    @Override
    public R transformFields(Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        Function<R> function = functionLibrary.getFunction(this.name);
        return function.transformFields(parameters, input, functionLibrary);
    }

    @Override
    public R transformMetadata(List<Document> input, FunctionLibrary functionLibrary) throws DSLTransformException {
        Function<R> function = functionLibrary.getFunction(this.name);
        return function.transformMetadata(parameters, input, functionLibrary);
    }
}
