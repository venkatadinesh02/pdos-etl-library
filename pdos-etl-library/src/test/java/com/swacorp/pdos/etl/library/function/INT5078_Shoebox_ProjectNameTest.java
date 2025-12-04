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

public class INT5078_Shoebox_ProjectNameTest {

    private final INT5078_Shoebox_ProjectName function = new INT5078_Shoebox_ProjectName();
    private final Document document = new JSONDocument("{\"test\":\"test\"}");

    @Test
    public void givenFacilitiesDeptCode_whenFieldTransformed_thenFacilityNameAndFacilitiesMXIsAppended() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> department = Node.parse("`Facilities`");
        Node<?> positionTitle = Node.parse("`Technician`");
        Node<?> facilityName = Node.parse("`LAS Facilities MX`");
        Node<?> jobCode = Node.parse("");
        List<Node<?>> list = new ArrayList<>();
        list.add(department);
        list.add(positionTitle);
        list.add(facilityName);
        list.add(jobCode);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());

        //assert
        Assertions.assertThat(result).isEqualTo("LAS Facilities MX Facilities MX");
    }

    @Test
    public void givenTechOpsDepartmentCode_whenFieldTransformed_thenMXIsAppended() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> department = Node.parse("`Technical Operations`");
        Node<?> positionTitle = Node.parse("`Technician`");
        Node<?> facilityName = Node.parse("`LAS`");
        Node<?> jobCode = Node.parse("``");
        List<Node<?>> list = new ArrayList<>();
        list.add(department);
        list.add(positionTitle);
        list.add(facilityName);
        list.add(jobCode);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());

        //assert
        Assertions.assertThat(result).isEqualTo("LAS MX");
    }

    @Test
    public void givenFlightOpsDeptAndSimPosition_whenFieldTransformed_thenSIMIsAppended() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> department = Node.parse("`Flight Ops`");
        Node<?> positionTitle = Node.parse("`Simulator Tech`");
        Node<?> facilityName = Node.parse("`HDQ`");
        Node<?> jobCode = Node.parse("``");
        List<Node<?>> list = new ArrayList<>();
        list.add(department);
        list.add(positionTitle);
        list.add(facilityName);
        list.add(jobCode);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());

        //assert
        Assertions.assertThat(result).isEqualTo("HDQ SIMs");
    }

    @Test
    public void givenInFlightDept_whenFieldTransformed_thenProjectIsInFlight() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> department = Node.parse("`In-Flight`");
        Node<?> positionTitle = Node.parse("`Technician`");
        Node<?> facilityName = Node.parse("`LAS Facilities MX`");
        Node<?> jobCode = Node.parse("``");
        List<Node<?>> list = new ArrayList<>();
        list.add(department);
        list.add(positionTitle);
        list.add(facilityName);
        list.add(jobCode);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());

        //assert
        Assertions.assertThat(result).isEqualTo("In-Flight");
    }

    @Test
    public void givenNoMatchingDept_whenFieldTransformed_thenProjectIsFacilityName() throws DSLParseException, DSLTransformException {
        //assemble
        Node<?> department = Node.parse("`Technical Operations`");
        Node<?> positionTitle = Node.parse("`Technician Ops`");
        Node<?> facilityName = Node.parse("`HDQ`");
        Node<?> jobCode = Node.parse("``");
        List<Node<?>> list = new ArrayList<>();
        list.add(department);
        list.add(positionTitle);
        list.add(facilityName);
        list.add(jobCode);

        //act
        String result = function.transformFields(list, document, new FunctionLibrary());

        //assert
        Assertions.assertThat(result).isEqualTo("HDQ");
    }
}
