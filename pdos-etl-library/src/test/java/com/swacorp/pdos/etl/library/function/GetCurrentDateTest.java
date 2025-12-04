package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.TestUtils;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class GetCurrentDateTest {

    private List<Document> documentContexts;

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final GetCurrentDate function = new GetCurrentDate();

    //todo: this breaks if you run it when CST and UTC time are in different months
    @BeforeEach
    public void setup() throws IOException {
        documentContexts = TestUtils.createInputDocuments();
    }

    @Test
    public void givenGetCurrentDate_whenFieldTransformed_thenDateReturned() {
        List<Node<?>> parameters = new ArrayList<>();
        ZonedDateTime result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);
        Assertions.assertThat(result.getMonthValue()).isEqualTo(ZonedDateTime.now().getMonthValue());
    }

    @Test
    public void givenGetCurrentDate_whenMetaDataTransformed_thenDateReturned() {
        List<Node<?>> parameters = new ArrayList<>();
        ZonedDateTime result = function.transformMetadata(parameters, documentContexts, functionLibrary);
        Assertions.assertThat(result.getMonthValue()).isEqualTo(ZonedDateTime.now().getMonthValue());
    }
}
