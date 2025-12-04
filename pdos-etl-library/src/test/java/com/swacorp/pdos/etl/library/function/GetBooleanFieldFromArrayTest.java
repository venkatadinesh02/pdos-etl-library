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

public class GetBooleanFieldFromArrayTest {
    private final GetBooleanFieldFromArray function = new GetBooleanFieldFromArray();
    private final Document document_multiple_phone_data = new JSONDocument("{\n" +
            "  \"personalInformation\": {\n" +
            "    \"phoneData\": [\n" +
            "      {\n" +
            "        \"formattedPhoneNumber\": \"+1 (469) 2587234\",\n" +
            "        \"phoneAreaCode\": \"469\",\n" +
            "        \"phoneType\": \"HOME\",\n" +
            "        \"phoneNumber\": \"2587979\",\n" +
            "        \"isPrimary\": true,\n" +
            "        \"internationalPhoneCode\": \"1\",\n" +
            "        \"phoneExtension\": \"unknown\",\n" +
            "        \"phoneDeviceType\": \"Landline\",\n" +
            "        \"phoneIsPublic\": false\n" +
            "      },\n" +
            "      {\n" +
            "        \"formattedPhoneNumber\": \"+1 (469) 2580000\",\n" +
            "        \"phoneAreaCode\": \"469\",\n" +
            "        \"phoneType\": \"HOME\",\n" +
            "        \"phoneNumber\": \"2587979\",\n" +
            "        \"isPrimary\": false,\n" +
            "        \"internationalPhoneCode\": \"1\",\n" +
            "        \"phoneExtension\": \"unknown\",\n" +
            "        \"phoneDeviceType\": \"Mobile\",\n" +
            "        \"phoneIsPublic\": true\n" +
            "      },\n" +
            "      {\n" +
            "        \"formattedPhoneNumber\": \"+1 (469) 2587978\",\n" +
            "        \"phoneAreaCode\": \"469\",\n" +
            "        \"phoneType\": \"HOME\",\n" +
            "        \"phoneNumber\": \"2587979\",\n" +
            "        \"isPrimary\": false,\n" +
            "        \"internationalPhoneCode\": \"1\",\n" +
            "        \"phoneExtension\": \"unknown\",\n" +
            "        \"phoneDeviceType\": \"Mobile\",\n" +
            "        \"phoneIsPublic\": false\n" +
            "      }\n" +
            "    ]\n" +
            "  }\n" +
            "}");

    @Test
    public void givenTestDataArray_whenTransformFields_thenGetFirstBooleanValueThatMatchesFilter() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|personalInformation.phoneData[?(@.phoneDeviceType=='Mobile')]");
        Node<?> elementName = Node.parse("`phoneIsPublic`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(elementName);
        //act
        Boolean result = function.transformFields(list, document_multiple_phone_data, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isEqualTo(true);
    }

    @Test
    public void givenTestDataArrayWithMissingField_whenTransformFields_thenReturnNullAsDefault() throws DSLParseException, DSLTransformException {
        //assemble
        Document document = new JSONDocument("{\n" +
                "  \"personalInformation\": {\n" +
                "    \"phoneData\": [\n" +
                "      {\n" +
                "        \"formattedPhoneNumber\": \"+1 (469) 2587978\",\n" +
                "        \"phoneAreaCode\": \"469\",\n" +
                "        \"phoneType\": \"HOME\",\n" +
                "        \"phoneNumber\": \"2587979\",\n" +
                "        \"isPrimary\": false,\n" +
                "        \"internationalPhoneCode\": \"1\",\n" +
                "        \"phoneExtension\": \"unknown\",\n" +
                "        \"phoneDeviceType\": \"Mobile\",\n" +
//                "        \"phoneIsPublic\": false\n" +
                "      }\n" +
                "    ]\n" +
                "  }\n" +
                "}");
        Node<?> array = Node.parse("|personalInformation.phoneData[?(@.phoneDeviceType=='Mobile')]");
        Node<?> elementName = Node.parse("`phoneIsPublic`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(elementName);
        //act
        Boolean result = function.transformFields(list, document, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void givenTestDataArrayWithTwoElementsInArrayThatDoNotMatchTheFilter_whenTransformFields_thenReturnDefaultValue() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> array = Node.parse("|personalInformation.phoneData[?(@.phoneDeviceType=='OTHER')]");
        Node<?> elementName = Node.parse("`phoneIsPublic`");
        List<Node<?>> list = new ArrayList<>();
        list.add(array);
        list.add(elementName);
        //act
        Boolean result = function.transformFields(list, document_multiple_phone_data, new FunctionLibrary());
        //assert
        Assertions.assertThat(result).isNull();
    }

}
