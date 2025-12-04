package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class INT5143_OQS_GetLatestPassportField extends FunctionBase<String> {

    private static final String EXPIRATION_DATE = "expirationDate";
    private final DateTimeFormatter fromFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter toFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        List<Map<String, String>> identificationDataCollection = getParameterField(parameters.get(0), input, functionLibrary, List.class);
        String identificationDataField = getParameterFieldsStringConvertible(parameters.get(1), input, functionLibrary);

        if (identificationDataCollection == null || identificationDataCollection.isEmpty()) {
            return "";
        }

        Map<String, String> selectedIdentificationData = identificationDataCollection.get(0);

        for (Map<String, String> currIdentificationData : identificationDataCollection) {
            LocalDate currLatest = LocalDate.parse(selectedIdentificationData.get(EXPIRATION_DATE), fromFormatter.withZone(ZoneId.systemDefault()));
            LocalDate expDate = LocalDate.parse(currIdentificationData.get(EXPIRATION_DATE), fromFormatter.withZone(ZoneId.systemDefault()));

            if (expDate.isAfter(currLatest)) {
                selectedIdentificationData = currIdentificationData;
            }
        }

        if (identificationDataField.equals(EXPIRATION_DATE)) {
            // If the value to be returned is a date, it needs to be in the expected format, yyyyMMdd
            return toFormatter.format(fromFormatter.parse(selectedIdentificationData.get(identificationDataField)));
        }
        else {
            return selectedIdentificationData.get(identificationDataField);
        }
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        List<Map<String, String>> array = getParameterMetaData(parameters.get(0), inputs, functionLibrary, List.class);
        if (array == null || array.isEmpty()) {
            return "";
        }

        String identificationDataField = getParameterMetaDataStringConvertible(parameters.get(1), inputs, functionLibrary);
        Map<String, String> selectedObj = array.get(0);

        for (Map<String, String> currMap : array) {
            ZonedDateTime currLatest = ZonedDateTime.parse(selectedObj.get(EXPIRATION_DATE));
            ZonedDateTime expDate = ZonedDateTime.parse(currMap.get(EXPIRATION_DATE));

            if (expDate.isAfter(currLatest)) {
                selectedObj = currMap;
            }
        }

        if (identificationDataField.equals(EXPIRATION_DATE)) {
            // If the value to be returned is a date, it needs to be in the expected format, yyyyMMdd
            return toFormatter.format(fromFormatter.parse(selectedObj.get(identificationDataField)));
        }
        else {
            return selectedObj.get(identificationDataField);
        }
    }

    @Override
    protected String getErrorMessage() {
        return "Could not get passport data from given parameter: %s";
    }
}
