package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.document.JSONDocument;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.swacorp.pdos.etl.library.TestUtils.buildStringFromFile;

public class INT5143_OQS_GetLatestPassportFieldTest {
    private final INT5143_OQS_GetLatestPassportField function = new INT5143_OQS_GetLatestPassportField();

    private static List<Node<?>> parameterList = new ArrayList<>();

    public INT5143_OQS_GetLatestPassportFieldTest() throws IOException {
    }

    @BeforeEach
    public void setup() throws IOException, DSLParseException {
        Node<?> parameter = Node.parse("|identificationData[?(@.identification == 'Passport')]");
        parameterList.add(parameter);
    }

    @Test
    public void givenOrderedCollectionOfTransportationData_whenFieldTransformed_thenPassportIdIsReturned() throws DSLTransformException, IOException, DSLParseException
    {
        testExpectedFieldValue("`id`", "311382960", "ordered_identification_data.json");
    }

    @Test
    public void givenUnorderedCollection_whenFieldTransform_thenLatestPassportIdIsReturned() throws IOException, DSLTransformException, DSLParseException {
        testExpectedFieldValue("`id`", "311382960", "unordered_identification_data.json");
    }

    @Test
    public void givenOrderedCollectionOfTransportationData_whenFieldTransformed_thenPassportCountryIsReturned() throws DSLTransformException, IOException, DSLParseException {
        testExpectedFieldValue("`country`", "US", "ordered_identification_data.json");
    }

    @Test
    public void givenUnorderedCollection_whenFieldTransform_thenLatestPassportCountryIsReturned() throws IOException, DSLTransformException, DSLParseException {
        testExpectedFieldValue("`country`", "US", "unordered_identification_data.json");
    }

    @Test
    public void givenOrderedCollectionOfTransportationData_whenFieldTransformed_thenPassportIdTypeIsReturned() throws DSLTransformException, IOException, DSLParseException {
        testExpectedFieldValue("`idtype`", "Regular", "ordered_identification_data.json");
    }

    @Test
    public void givenUnorderedCollection_whenFieldTransform_thenLatestPassportIdTypeIsReturned() throws IOException, DSLTransformException, DSLParseException {
        testExpectedFieldValue("`idtype`", "Regular", "unordered_identification_data.json");
    }

    @Test
    public void givenOrderedCollectionOfTransportationData_whenFieldTransformed_thenPassportExpirationDateIsReturned() throws DSLTransformException, IOException, DSLParseException {
        testExpectedFieldValue("`expirationDate`", "20181222", "ordered_identification_data.json");
    }

    @Test
    public void givenUnorderedCollection_whenFieldTransform_thenLatestPassportExpirationDateIsReturned() throws IOException, DSLTransformException, DSLParseException {
        testExpectedFieldValue("`expirationDate`", "20181222", "unordered_identification_data.json");
    }

    @Test
    public void givenOrderedCollectionOfTransportationData_whenFieldTransformed_thenPassportIdentificationIsReturned() throws DSLTransformException, IOException, DSLParseException {
        testExpectedFieldValue("`identification`", "Passport", "ordered_identification_data.json");
    }

    @Test
    public void givenUnorderedCollection_whenFieldTransform_thenLatestPassportIdentificationIsReturned() throws IOException, DSLTransformException, DSLParseException {
        testExpectedFieldValue("`identification`", "Passport", "unordered_identification_data.json");
    }

    @Test
    public void givenAnEmptyCollection_whenFieldTransform_thenEmptyStringIsReturned() throws IOException, DSLTransformException, DSLParseException {
        testExpectedFieldValue("`identification`", "", "no_passport_identification_data.json");
    }

    @Test
    public void givenAValidCollection_whenFieldTransformWithNonExistentField_thenNullReturned() throws IOException, DSLTransformException, DSLParseException
    {
        testExpectedFieldValue("`favoriteFood`", null, "unordered_identification_data.json");
    }

    @Test
    public void givenSingleIdentificationData_whenFieldTransform_thenEachFieldIsReturned() throws DSLTransformException, IOException, DSLParseException {
        testExpectedFieldValue("`country`", "US", "single_identification_data.json");
        setup();
        testExpectedFieldValue("`idtype`", "Regular", "single_identification_data.json");
        setup();
        testExpectedFieldValue("`identification`", "Passport", "single_identification_data.json");
        setup();
        testExpectedFieldValue("`id`", "311382960", "single_identification_data.json");
        setup();
        testExpectedFieldValue("`expirationDate`", "20181222", "single_identification_data.json");
    }

    private void testExpectedFieldValue(String fieldName, String expectedValue, String fileName) throws DSLTransformException, IOException, DSLParseException {
        //assemble
        Document employee = new JSONDocument(buildStringFromFile(fileName));
        Node<?> fieldToGet = Node.parse(fieldName);
        parameterList.add(fieldToGet);

        //act
        String result = function.transformFields(parameterList, employee, new FunctionLibrary());

        //assert
        Assertions.assertThat(result).isEqualTo(expectedValue);

        //cleanup
        parameterList.clear();
    }


    @Test
    public void givenInvalidData_whenFieldTransformed_thenDSLExceptionThrown() throws IOException
    {
        //assemble
        Document employee = new JSONDocument(buildStringFromFile("invalid_identification_data.json"));

        // act/assert
        Assertions.assertThatThrownBy(() -> function.transformFields(parameterList, employee, new FunctionLibrary()));
    }
}
