package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;

class GetNumberOfDocuments extends FunctionBase<Integer> {

    @Override
    public Integer transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        throw new DSLTransformException("Cannot get number of documents for a field. Only for a header, footer, or title.");
    }

    @Override
    public Integer transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) {
        return inputs.size();
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot get count of documents due to error: %s";
    }
}
