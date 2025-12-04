package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.document.JSONDocument;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class GetMostRecentBPFieldTest {
    private final GetMostRecentBPField function = new GetMostRecentBPField();
    private final Document document = makeDocumentWithArrayOfBusinessProcessData("\"test3\"", "\"\"", "\"reason3\"","\"name3\"");

    @Test
    public void givenBusinessProcessData_whenTransformFields_thenGetMostRecentText() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|testData[*].businessProcessEventData");
        Node<?> fieldName = Node.parse("`businessProcessReasonText`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(fieldName);
        //act
        String result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("test1");
    }

    @Test
    public void givenBusinessProcessDataWithNullDate_whenTransformFields_thenGetMostRecentText() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|testData[*].businessProcessEventData");
        Node<?> fieldName = Node.parse("`businessProcessReasonText`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(fieldName);
        //act
        String result = function.transformFields(list, makeDocumentWithArrayOfBusinessProcessData("\"test3\"", "null", "\"reason3\"","\"name3\""), new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("test1");
    }

    @Test
    public void givenBusinessProcessDataWithMissingField_whenTransformFields_thenGetNull() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|testData[*].businessProcessEventData");
        Node<?> fieldName = Node.parse("`test`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(fieldName);
        //act
        String result = function.transformFields(list, makeDocumentWithArrayOfBusinessProcessData("\"test3\"", "\"2020-10-26T12:00:00.000-07:00\"", "\"reason3\"","\"name3\""), new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenBusinessProcessDataWithNullReasonNotNullText_whenTransformFields_thenGetNullReason() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|testData[*].businessProcessEventData");
        Node<?> fieldName = Node.parse("`businessProcessReason`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(fieldName);

        //act
        String result = function.transformFields(list, makeDocumentWithArrayOfBusinessProcessData("\"test3\"", "\"2020-10-28T12:00:00.000-07:00\"", "\"reason3\"",null), new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo("reason3");
    }

    @Test
    public void givenBusinessProcessDataWithNullReasonNotNullText_whenTransformFields_thenGetNotNullText() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|testData[*].businessProcessEventData");
        Node<?> fieldName = Node.parse("`businessProcessName`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(fieldName);

        //act
        String result = function.transformFields(list, makeDocumentWithArrayOfBusinessProcessData("\"test3\"", "\"2020-10-28T12:00:00.000-07:00\"", "\"reason3\"",null), new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    private String makeBusinessProcessTransactionItem(String text, String date, String reason, String name) {
        return String.format("{\n\"transactionEntryMoment\": \"2020-10-26T15:27:03Z\",\n" +
                "\"transactionLogWID\": \"9ef41b932fd201676177ad2e0e058001\",\n" +
                "\"transactionEffectiveMoment\": \"2020-10-26T07:00:00Z\",\n" +
                "\"isRescindOrRescinded\": false,\n" +
                "\"isCorrectionOrCorrected\": false,\n" +
                "\"transactionLogType\": \"Dependent Event\",\n" +
                "\"businessProcessEventData\": {\n" +
                "\"status\": \"Successfully Completed\",\n" +
                "\"completedDateTime\": %s,\n" +
                "\"effectiveDate\": \"2020-10-20\",\n" +
                "\"actionEvent\": \"Hire: Daffy Duck (200018)\",\n" +
                "\"businessProcessReasonCategory\": \"Hire Employee > Hire Employee\",\n" +
                "\"businessProcessReasonCategoryText\": \"Hire Employee\",\n" +
                "\"businessProcessReasonText\": %s,\n" +
                "\"businessProcessReason\": %s,\n" +
                "\"businessProcessName\": %s\n" +
                "}}", date, text, reason, name);
    }

    private Document makeDocumentWithArrayOfBusinessProcessData(String text3, String date3, String reason, String name) {
        String document = String.format("{\n\"testData\": [%s,%s,%s]}",
                makeBusinessProcessTransactionItem("\"test2\"", "\"2020-10-26T03:00:00.000-07:00\"", "\"testReason2\"", "\"testName2\""),
                makeBusinessProcessTransactionItem("\"test1\"", "\"2020-10-26T07:00:00.000-07:00\"", "\"testReason1\"", "\"testName1\""),
                makeBusinessProcessTransactionItem(text3,date3, reason, name));
        return new JSONDocument(document);
    }
}
