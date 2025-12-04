package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

class GetCurrentDate extends FunctionBase<ZonedDateTime> {

    @Override
    public ZonedDateTime transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) {
        return ZonedDateTime.now(ZoneId.of("UTC"));
    }

    @Override
    public ZonedDateTime transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) {
        return ZonedDateTime.now(ZoneId.of("UTC"));
    }

    @Override
    protected String getErrorMessage() {
        return "Cannot get current date due to error: %s";
    }
}
