package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.TestUtils;
import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class TimeSinceTest {

    private List<Document> documentContexts;

    private List<Document> nullFieldDocuments = new ArrayList<>();

    private final FunctionLibrary functionLibrary = FunctionLibrary.getInstance();

    private final TimeSince function = new TimeSince();

    @BeforeEach
    public void setup() throws IOException {
        documentContexts = TestUtils.createInputDocuments();
        nullFieldDocuments.add(documentContexts.get(3));
    }

    @Test
    public void givenTimeSinceInYears_whenFieldTransformed_thenYearsCalculated() throws DSLParseException, DSLTransformException {
        // Assemble
        String dateString = "2010-03-29T12:00:00Z";
        ZonedDateTime date = ZonedDateTime.parse(dateString);
        ZonedDateTime now = ZonedDateTime.now();
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`^" + dateString + "`"));
        parameters.add(Node.parse("`YEARS`"));

        // Act
        String result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);

        // Assert
        Assertions.assertThat(result).isEqualTo(Long.toString(ChronoUnit.YEARS.between(date, now)));
    }

    @Test
    public void givenTimeSinceInMonths_whenFieldTransformed_thenYearsCalculated() throws DSLParseException, DSLTransformException {
        // Assemble
        String dateString = "2010-03-29T12:00:00Z";
        ZonedDateTime date = ZonedDateTime.parse(dateString);
        ZonedDateTime now = ZonedDateTime.now();
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`^" + dateString + "`"));
        parameters.add(Node.parse("`MONTHS`"));

        // Act
        String result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);

        // Assert
        Assertions.assertThat(result).isEqualTo(Long.toString(ChronoUnit.MONTHS.between(date, now)));
    }

    @Test
    public void givenTimeSinceInDays_whenFieldTransformed_thenYearsCalculated() throws DSLParseException, DSLTransformException {
        // Assemble
        String dateString = "2010-03-29T12:00:00Z";
        ZonedDateTime date = ZonedDateTime.parse(dateString);
        ZonedDateTime now = ZonedDateTime.now();
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`^" + dateString + "`"));
        parameters.add(Node.parse("`DAYS`"));

        // Act
        String result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);

        // Assert
        Assertions.assertThat(result).isEqualTo(Long.toString(ChronoUnit.DAYS.between(date, now)));
    }

    @Test
    public void givenTimeSinceInInvalidType_whenFieldTransformed_thenErrorThrown() throws DSLParseException, DSLTransformException {
        // Assemble
        String dateString = "2010-03-29T12:00:00Z";
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`^" + dateString + "`"));
        parameters.add(Node.parse("`SECONDS`"));

        // Act/Assert
        Assertions.assertThatThrownBy(() -> function.transformFields(parameters, documentContexts.get(0), functionLibrary)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    public void givenTimeSinceInMonthsFromDoc_whenFieldTransformed_thenYearsCalculated() throws DSLParseException, DSLTransformException {
        // Assemble
        ZonedDateTime date = function.getParameterField(Node.parse("^PPI.effectiveDate"), documentContexts.get(0), functionLibrary, ZonedDateTime.class);
        String dateString = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssX").withZone(ZoneId.of("UTC")));
        ZonedDateTime now = ZonedDateTime.now();
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`^" + dateString + "`"));
        parameters.add(Node.parse("`MONTHS`"));

        // Act
        String result = function.transformFields(parameters, documentContexts.get(0), functionLibrary);

        // Assert
        Assertions.assertThat(result).isEqualTo(Long.toString(ChronoUnit.MONTHS.between(date, now)));
    }

    @Test
    public void givenTimeSinceInYears_whenFieldMetadata_thenYearsCalculated() throws DSLParseException, DSLTransformException {
        // Assemble
        String dateString = "2010-03-29T12:00:00Z";
        ZonedDateTime date = ZonedDateTime.parse(dateString);
        ZonedDateTime now = ZonedDateTime.now();
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`^" + dateString + "`"));
        parameters.add(Node.parse("`YEARS`"));

        // Act
        String result = function.transformMetadata(parameters, documentContexts, functionLibrary);

        // Assert
        Assertions.assertThat(result).isEqualTo(Long.toString(ChronoUnit.YEARS.between(date, now)));
    }

    @Test
    public void givenTimeSinceBadString_whenFieldFields_thenErrorThrown() throws DSLParseException, DSLTransformException {
        // Assemble
        List<Node<?>> parameters = new ArrayList<>();
        parameters.add(Node.parse("`ThisisabadString`"));
        parameters.add(Node.parse("`YEARS`"));

        // Act/Assert
        Assertions.assertThatThrownBy(() -> function.transformFields(parameters, documentContexts.get(0), functionLibrary)).isInstanceOf(DSLTransformException.class);
    }
}
