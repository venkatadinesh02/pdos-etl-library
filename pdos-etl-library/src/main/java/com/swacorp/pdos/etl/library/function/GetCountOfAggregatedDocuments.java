package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.AggregatedDocument;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.util.List;

public class GetCountOfAggregatedDocuments extends FunctionBase<Integer>{
    @Override
    public Integer transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        if (input instanceof AggregatedDocument) {
            AggregatedDocument aggregatedDocument = (AggregatedDocument) input;
            return aggregatedDocument.getCountOfDocumentsAggregated();
        } else {
            throw new DSLTransformException("Cannot get count of aggregated document without the aggregateOn transformMetadata attribute.");
        }
    }

    @Override
    public Integer transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        throw new DSLTransformException("Cannot get count of aggregated documents for a metadata attribute like header, footer, or filename.");
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot get count of aggregated documents due to error: %s";
    }
}
