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

public class INT5078_Shoebox_StatusTest {

    private final INT5078_Shoebox_Status function = new INT5078_Shoebox_Status();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");

    @Test
    public void givenInflightDepartmentCode_whenFieldTransformed_thenStatusIsInactive() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> department = Node.parse("`In-Flight`");
        Node<?> personnelStatusCode = Node.parse("`A`");
        List<Node<?>> list = new ArrayList<>();
        list.add(department);
        list.add(personnelStatusCode);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());

        //assert
        Assertions.assertThat(result).isEqualTo("I");
    }

    @Test
    public void givenNonInflightDeptAndActive_whenFieldTransformed_thenStatusIsNotChanged() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> department = Node.parse("`Tech Ops`");
        Node<?> personnelStatusCode = Node.parse("`A`");
        List<Node<?>> list = new ArrayList<>();
        list.add(department);
        list.add(personnelStatusCode);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());

        //assert
        Assertions.assertThat(result).isEqualTo("A");
    }

    @Test
    public void givenNonInflightDeptAndInactive_whenFieldTransformed_thenStatusIsNotChanged() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> department = Node.parse("`Tech Ops`");
        Node<?> personnelStatusCode = Node.parse("`I`");
        List<Node<?>> list = new ArrayList<>();
        list.add(department);
        list.add(personnelStatusCode);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());

        //assert
        Assertions.assertThat(result).isEqualTo("I");
    }

    @Test
    public void givenNonInflightDeptAndInactiveAsL_whenFieldTransformed_thenStatusIsChangedtoI() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> department = Node.parse("`Tech Ops`");
        Node<?> personnelStatusCode = Node.parse("`L`");
        List<Node<?>> list = new ArrayList<>();
        list.add(department);
        list.add(personnelStatusCode);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());

        //assert
        Assertions.assertThat(result).isEqualTo("I");
    }
}
