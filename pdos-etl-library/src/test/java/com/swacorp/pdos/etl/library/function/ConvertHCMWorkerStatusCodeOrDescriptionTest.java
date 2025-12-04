package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.document.JSONDocument;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** NOTE: As of 03/30/2022, we will be only converting status codes to descriptions and not descriptions to codes.
 *  Prior to these changes we had the ability to convert between status codes to descriptions and from descriptions to
 *      status codes. However, since we have 2 different status codes which map to the same description, it became
 *      apparent that the description to status code mapping could be problematic. Furthermore, after some investigation
 *      , it was found that the description to status code mapping wasn't even in use. Therefore, it was deprecated.
 */
class ConvertHCMWorkerStatusCodeOrDescriptionTest {
    private final Document document = new JSONDocument("{\"test\":\"test\",\"test2\":null}");
    private final List<Document> documents = new ArrayList<>(){
        {add(document);}
    };

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final ConvertHCMWorkerStatusCodeOrDescription function = new ConvertHCMWorkerStatusCodeOrDescription();


    private static Stream<Arguments> givenStatusCodeAndExpectedDescriptionProvider() {
        return Stream.of(
                // any given valid status code should be mapped to appropriate description
                Arguments.arguments("`A`", "Active"),
                Arguments.arguments("`L`", "Inactive"),
                Arguments.arguments("`I`", "Inactive"),
                Arguments.arguments("`R`", "Retired"),
                Arguments.arguments("`S`", "Separated"),
                Arguments.arguments("`T`", "Terminated"),
                Arguments.arguments("`P`", "Prehire"),
                Arguments.arguments("`C`", "Cancelled"),
                // different cases for input status code should be mapped to appropriate description
                Arguments.arguments("`a`", "Active"),
                Arguments.arguments("`l`", "Inactive")
        );
    }

    private static Stream<Arguments> invalidScenarioProvider() {
        return Stream.of(
                Arguments.arguments("`b`", "UnusedCode"),
                Arguments.arguments("`notacode`", "`notadescription`"),
                Arguments.arguments("", "Empty"),
                Arguments.arguments("`$test2`", "NullValue"),
                Arguments.arguments("`$notafield`", "MissingFieldValue")
        );
    }

    @ParameterizedTest
    @MethodSource("givenStatusCodeAndExpectedDescriptionProvider")
    public void givenValidStatusCode_whenTransformFields_thenConvertToDescription(String givenStatusCode, String expectedStatusDescription) throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> value = Node.parse(givenStatusCode);
        List<Node<?>> list = new ArrayList<>();
        list.add(value);

        // act
        String result = function.transformFields(list, document, functionLibrary);

        // assert
        Assertions.assertThat(result).isEqualTo(expectedStatusDescription);
    }

    @ParameterizedTest(name = "{index}: given{0}_whenTransformFields_thenReturnNull")
    @MethodSource("invalidScenarioProvider")
    public void givenInvalidScenario_whenTransformFields_thenReturnNull(String givenStatusCode, String expectedStatusDescription) throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> value = Node.parse(givenStatusCode);
        List<Node<?>> list = new ArrayList<>();
        list.add(value);

        // act
        String result = function.transformFields(list, document, functionLibrary);

        // assert
        Assertions.assertThat(result).isNotEqualTo(expectedStatusDescription);
        Assertions.assertThat(result).isNull();
    }

    @ParameterizedTest
    @MethodSource("givenStatusCodeAndExpectedDescriptionProvider")
    public void givenValidStatusCode_whenTransformMetadata_thenConvertToDescription(String givenStatusCode, String expectedStatusDescription) throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> value = Node.parse(givenStatusCode);
        List<Node<?>> list = new ArrayList<>();
        list.add(value);

        // act
        String result = function.transformMetadata(list, documents, functionLibrary);

        // assert
        Assertions.assertThat(result).isEqualTo(expectedStatusDescription);
    }

    @ParameterizedTest(name = "{index}: given{0}_whenTransformMetadata_thenReturnNull")
    @MethodSource("invalidScenarioProvider")
    public void givenInvalidScenario_whenTransformMetadata_thenReturnNull(String givenStatusCode, String expectedStatusDescription) throws DSLParseException, DSLTransformException {
        // assemble
        Node<?> value = Node.parse(givenStatusCode);
        List<Node<?>> list = new ArrayList<>();
        list.add(value);

        // act
        String result = function.transformMetadata(list, documents, functionLibrary);

        // assert
        Assertions.assertThat(result).isNotEqualTo(expectedStatusDescription);
        Assertions.assertThat(result).isNull();
    }
}