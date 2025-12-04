package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.exception.DSLParseException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;

@SpringJUnitConfig()
public class NodeTest {

    private final String ORIGINAL_VARIABLE_PATH = "pathToValue";
    private final String STRING_VARIABLE_STATEMENT = "$" + ORIGINAL_VARIABLE_PATH;
    private final String NUMBER_VARIABLE_STATEMENT = "#" + ORIGINAL_VARIABLE_PATH;
    private final String BOOLEAN_VARIABLE_STATEMENT = "%" + ORIGINAL_VARIABLE_PATH;
    private final String DATE_VARIABLE_STATEMENT = "^" + ORIGINAL_VARIABLE_PATH;
    private final String COLLECTION_VARIABLE_STATEMENT = "|" + ORIGINAL_VARIABLE_PATH;
    private final String LITERAL_STATEMENT = "`pathToValue`";

    @Test
    public void givenAStringVariable_whenParsed_thenStringVariableReturned() throws DSLParseException {
        String transformation = STRING_VARIABLE_STATEMENT;
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(StringVariable.class);
    }

    @Test
    void givenAStringVariable_whenGettingVariablePaths_thenStringVariablePathReturned() throws DSLParseException {
        String transformation = STRING_VARIABLE_STATEMENT;
        List<String> variablePaths = Node.getVariablePaths(transformation);
        Assertions.assertThat(variablePaths)
                .isNotEmpty()
                .contains(ORIGINAL_VARIABLE_PATH);
    }

    @Test
    public void givenANumberVariable_whenParsed_thenNumberVariableReturned() throws DSLParseException {
        String transformation = NUMBER_VARIABLE_STATEMENT;
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(NumberVariable.class);
    }

    @Test
    void givenANumberVariable_whenGettingVariablePaths_thenNumberVariablePathReturned() throws DSLParseException {
        String transformation = NUMBER_VARIABLE_STATEMENT;
        List<String> variablePaths = Node.getVariablePaths(transformation);
        Assertions.assertThat(variablePaths)
                .isNotEmpty()
                .contains(ORIGINAL_VARIABLE_PATH);
    }

    @Test
    public void givenABooleanVariable_whenParsed_thenBooleanVariableReturned() throws DSLParseException {
        String transformation = BOOLEAN_VARIABLE_STATEMENT;
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(BooleanVariable.class);
    }

    @Test
    void givenABooleanVariable_whenGettingVariablePaths_thenBooleanVariablePathReturned() throws DSLParseException {
        String transformation = BOOLEAN_VARIABLE_STATEMENT;
        List<String> variablePaths = Node.getVariablePaths(transformation);
        Assertions.assertThat(variablePaths)
                .isNotEmpty()
                .contains(ORIGINAL_VARIABLE_PATH);
    }

    @Test
    public void givenADateVariable_whenParsed_thenDateVariableReturned() throws DSLParseException {
        String transformation = DATE_VARIABLE_STATEMENT;
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(DateVariable.class);
    }

    @Test
    void givenADateVariable_whenGettingVariablePaths_thenDateVariablePathReturned() throws DSLParseException {
        String transformation = DATE_VARIABLE_STATEMENT;
        List<String> variablePaths = Node.getVariablePaths(transformation);
        Assertions.assertThat(variablePaths)
                .isNotEmpty()
                .contains(ORIGINAL_VARIABLE_PATH);
    }

    @Test
    public void givenACollectionVariable_whenParsed_thenCollectionVariableReturned() throws DSLParseException {
        String transformation = COLLECTION_VARIABLE_STATEMENT;
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(CollectionVariable.class);
    }

    @Test
    void givenACollectionVariable_whenGettingVariablePaths_thenCollectionVariablePathReturned() throws DSLParseException {
        String transformation = COLLECTION_VARIABLE_STATEMENT;
        List<String> variablePaths = Node.getVariablePaths(transformation);
        Assertions.assertThat(variablePaths)
                .isNotEmpty()
                .contains(ORIGINAL_VARIABLE_PATH);
    }

    @Test
    public void givenALiteral_whenParsed_thenLiteralReturned() throws DSLParseException {
        String transformation = LITERAL_STATEMENT;
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(Literal.class);
    }

    @Test
    void givenALiteral_whenGettingVariablePaths_thenZeroVariablePathsReturned() throws DSLParseException {
        String transformation = LITERAL_STATEMENT;
        List<String> variablePaths = Node.getVariablePaths(transformation);
        Assertions.assertThat(variablePaths).isEmpty();
    }

    @Test
    public void givenABasicFunction_whenParsed_thenFunctionNodeReturned() throws DSLParseException {
        String transformation = "CapitalizeFirstLetter(`test`)";
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(FunctionNode.class);
    }

    @Test
    public void givenAFunctionInsideAFunction_whenParsed_thenFunctionNodeReturned() throws DSLParseException {
        String transformation = "JoinWithDelimiter(``,`test`,JoinWithDelimiter(` `,`test`, `test`))";
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(FunctionNode.class);
    }

    @Test
    public void givenAFunctionWithACommaParameter_whenParsed_thenFunctionNodeReturned() throws DSLParseException {
        String transformation = "JoinWithDelimiter(`, `, `First Name`, `Last Name`, `Job`)";
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(FunctionNode.class);
    }

    @Test
    public void givenAFunctionWithNestedFunctions_whenParsed_thenFunctionNodeReturned() throws DSLParseException {
        String transformation = "GetFirstCharacters(`#2`,ReplaceIfMatch(ReplaceIfMatch($positions[0].positionTimeTypes[0].value, `FT`, `Full_time`), `PT`, `Part_time`))";
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(FunctionNode.class);
    }

    @Test
    public void givenAFunctionWithADateAndNoTime_whenParsed_thenFunctionNodeReturned() throws DSLParseException {
        String transformation = "FormatDate(`YYYYMMddHHmmss`, `America/Chicago`,``,`^1951-03-29`)";
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(FunctionNode.class);
    }

    @Test
    public void givenAFunctionWithOpenParen_whenParsed_thenFunctionNodeReturned() throws DSLParseException {
        String transformation = "JoinWithDelimiter(``,`TEST_INT5032b_TWU555Masterdata_DateTimeStamp(`, FormatDate(`YYYYMMddHHmmss`, `America/Chicago`,``,GetCurrentDate()), `).csv`)";
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(FunctionNode.class);
    }

    @Test
    public void givenALiteralWithACommaInsideAFunction_whenParsed_thenFunctionNodeReturned() throws DSLParseException {
        String transformation = "JoinWithDelimiter(``,`test`,JoinWithDelimiter(`,`,`test`,`test`))";
        Node<?> node = Node.parse(transformation);
        Assertions.assertThat(node).isInstanceOf(FunctionNode.class);
    }

    @Test
    public void givenANonexistentFunction_whenParsed_thenDSLExceptionThrown() {
        String transformation = "ExampleFunction(`test,test`,CapitalizeFirstLetter(`test,test`))";
        Assertions.assertThatThrownBy(() -> Node.parse(transformation)).isInstanceOf(DSLParseException.class);
    }

    @Test
    public void givenAFunctionWithImproperNumberParameters_whenParsed_thenDSLExceptionThrown() {
        String transformation = "CapitalizeFirstLetter()";
        Assertions.assertThatThrownBy(() -> Node.parse(transformation)).isInstanceOf(DSLParseException.class);
    }

    @Test
    public void givenAFunctionMissingParenthesis_whenParsed_thenDSLExceptionThrown() {
        String transformation = "CapitalizeFirstLetter`first`)";
        Assertions.assertThatThrownBy(() -> Node.parse(transformation)).isInstanceOf(DSLParseException.class);
    }

    @Test
    public void givenAFunctionMissingLastParenthesis_whenParsed_thenDSLExceptionThrown() {
        String transformation = "CapitalizeFirstLetter(`first`";
        Assertions.assertThatThrownBy(() -> Node.parse(transformation)).isInstanceOf(DSLParseException.class);
    }

    @Test
    void givenAFunctionWithNestedFunctions_whenGettingVariablePaths_thenVariablePathsReturned() throws DSLParseException {
        String transformation = "GetFirstCharacters(`#2`,ReplaceIfMatch(ReplaceIfMatch($positions[0].positionTimeTypes[0].value, `FT`, `Full_time`), `PT`, `Part_time`))";
        List<String> variablePaths = Node.getVariablePaths(transformation);
        Assertions.assertThat(variablePaths)
                .isNotEmpty()
                .contains("positions[0].positionTimeTypes[0].value");
    }

    @Test
    void givenAFunctionWithMultipleVariables_whenGettingVariablePaths_thenVariablePathsReturned() throws DSLParseException {
        String transformation = "FormatAsDashPhoneNumber(Join($personalInformation.phoneData[?(@.phoneType == 'HOME' && @.isPrimary == true)].phoneAreaCode,$personalInformation.phoneData[?(@.phoneType == 'HOME' && @.isPrimary == true)].phoneNumber))";
        List<String> variablePaths = Node.getVariablePaths(transformation);
        Assertions.assertThat(variablePaths)
                .isNotEmpty()
                .contains("personalInformation.phoneData[?(@.phoneType == 'HOME' && @.isPrimary == true)].phoneAreaCode")
                .contains("personalInformation.phoneData[?(@.phoneType == 'HOME' && @.isPrimary == true)].phoneNumber");
    }

    @Test
    void givenAFunctionWithOnlyLiterals_whenGettingVariablePaths_thenEmptyVariablePathsReturned() throws DSLParseException {
        String transformation = "FormatDate(`YYYYMMddHHmmss`, `America/Chicago`,``,`^1951-03-29`)";
        List<String> variablePaths = Node.getVariablePaths(transformation);
        Assertions.assertThat(variablePaths).isEmpty();
    }
}
