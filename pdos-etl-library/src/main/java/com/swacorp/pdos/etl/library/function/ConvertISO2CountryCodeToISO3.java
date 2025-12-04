package com.swacorp.pdos.etl.library.function;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.dsl.Node;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;

@Log4j2
public class ConvertISO2CountryCodeToISO3 extends FunctionBase<String> {
    @Override
    protected String getErrorMessage() {
        return "Cannot convert ISO2 country code to ISO3 due to error: %s";
    }
    private String notFoundMessage() {
        return "Cannot find ISO3 country code: %s";
    }

    public static final String NOT_FOUND_SCENARIO = "N/A";

    @Override
    public String transformFields(List<Node<?>> parameters, Document input, FunctionLibrary functionLibrary) throws DSLTransformException {
        String iso2Country = getParameterField(parameters.get(0), input, functionLibrary, String.class);
        if (iso2Country == null || iso2Country.isEmpty()) {
            return handleNotFoundScenario(input);
        }
        try {
            String result = convertISO2CountryCodeToISO3(iso2Country);
            if(result == null){
                return handleNotFoundScenario(input);
            }
            return result;
        } catch (MissingResourceException e){
            return handleNotFoundScenario(input);
        } catch (Exception e) {
            return handleErrorScenario(input);
        }
    }

    @Override
    public String transformMetadata(List<Node<?>> parameters, List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException {
        String iso2Country = getParameterMetaDataStringConvertible(parameters.get(0), inputs, functionLibrary);
        if (iso2Country == null || iso2Country.isEmpty()) {
            return handleNotFoundScenario(inputs.get(0));
        }
        try {
            String result = convertISO2CountryCodeToISO3(iso2Country);
            if(result == null){
                return handleNotFoundScenario(inputs.get(0));
            }
            return result;
        } catch (MissingResourceException e) {
            return handleNotFoundScenario(inputs.get(0));
        } catch (Exception e) {
            return handleErrorScenario(inputs.get(0));
        }
    }

    private String convertISO2CountryCodeToISO3(String input) {
        return new Locale("", input).getISO3Country();
    }

    private String handleNotFoundScenario(Document input) {
        log.warn(String.format(notFoundMessage(), input.getDocumentID()));
        return NOT_FOUND_SCENARIO;
    }

    private String handleErrorScenario(Document input) {
        log.warn(String.format(getErrorMessage(), input.getDocumentID()));
        return NOT_FOUND_SCENARIO;
    }
}
