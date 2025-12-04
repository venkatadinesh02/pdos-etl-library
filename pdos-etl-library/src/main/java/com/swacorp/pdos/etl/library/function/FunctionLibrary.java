package com.swacorp.pdos.etl.library.function;

import java.util.EnumMap;
import java.util.Map;

public class FunctionLibrary {

    private static FunctionLibrary lib = null;

    public final static int UNLIMITED = -1;


    protected static final Map<FunctionName, Function> functionMap = new EnumMap<>(FunctionName.class);
    static {
            functionMap.put(FunctionName.CapitalizeFirstLetter, new CapitalizeFirstLetter());
            functionMap.put(FunctionName.JoinWithDelimiter, new JoinWithDelimiter());
            functionMap.put(FunctionName.GetLastCharacters, new GetLastCharacters());
            functionMap.put(FunctionName.GetFirstCharacters, new GetFirstCharacters());
            functionMap.put(FunctionName.FormatDate, new FormatDate());
            functionMap.put(FunctionName.GetCurrentDate, new GetCurrentDate());
            functionMap.put(FunctionName.GetNumberOfDocuments, new GetNumberOfDocuments());
            functionMap.put(FunctionName.IfMissingThenReplace, new IfMissingThenReplace());
            functionMap.put(FunctionName.ReplaceIfMatch, new ReplaceIfMatch());
            functionMap.put(FunctionName.IfMatchOrElse, new IfMatchOrElse());
            functionMap.put(FunctionName.LeadingZeros, new LeadingZeros());
            functionMap.put(FunctionName.FormatAsSSN, new FormatAsSSN());
            functionMap.put(FunctionName.FormatAsDashPhoneNumber, new FormatAsDashPhoneNumber());
            functionMap.put(FunctionName.RemoveLeadingWhiteSpace, new RemoveLeadingWhiteSpace());
            functionMap.put(FunctionName.FixedWidth, new FixedWidth());
            functionMap.put(FunctionName.RemoveNonDigitCharacters, new RemoveNonDigitCharacters());
            functionMap.put(FunctionName.RegexString, new RegexString());
            functionMap.put(FunctionName.ConvertRegionName, new ConvertRegionName());
            functionMap.put(FunctionName.GetSubString, new GetSubString());
            functionMap.put(FunctionName.Join, new Join());
            functionMap.put(FunctionName.GetBusinessProcessReason, new GetBusinessProcessReason());
            functionMap.put(FunctionName.GetMostRecentBPField, new GetMostRecentBPField());
            functionMap.put(FunctionName.GetFirstFieldFromArray, new GetFirstFieldFromArray());
            functionMap.put(FunctionName.ReplaceString, new ReplaceString());
            functionMap.put(FunctionName.LeftPad, new LeftPad());
            functionMap.put(FunctionName.RightPad, new RightPad());
            functionMap.put(FunctionName.GetCountOfAggregatedDocuments, new GetCountOfAggregatedDocuments());
            functionMap.put(FunctionName.TimeSince, new TimeSince());
            functionMap.put(FunctionName.INT5078_Shoebox_ProjectName, new INT5078_Shoebox_ProjectName());
            functionMap.put(FunctionName.INT5078_Shoebox_Status, new INT5078_Shoebox_Status());
            functionMap.put(FunctionName.RemoveGivenCharacters, new RemoveGivenCharacters());
            functionMap.put(FunctionName.ConvertHCMWorkerStatusCodeOrDescription, new ConvertHCMWorkerStatusCodeOrDescription());
            functionMap.put(FunctionName.INT5143_OQS_GetLatestPassportField, new INT5143_OQS_GetLatestPassportField());
            functionMap.put(FunctionName.ConvertISO2CountryCodeToISO3, new ConvertISO2CountryCodeToISO3());
            functionMap.put(FunctionName.ReplaceRegex, new ReplaceRegex());
            functionMap.put(FunctionName.GetElementFromArray, new GetElementFromArray());
            functionMap.put(FunctionName.GetFirstElementFromArrayContainingString, new GetFirstElementFromArrayContainingString());
            functionMap.put(FunctionName.GetFirstElementFromArray, new GetFirstElementFromArray());
            functionMap.put(FunctionName.GetBooleanFieldFromArray, new GetBooleanFieldFromArray());
            functionMap.put(FunctionName.Required, new Required());
            functionMap.put(FunctionName.IfNotRegexStringReturnEmptyString, new IfNotRegexStringReturnEmptyString());
    }

    public static FunctionLibrary getInstance() {
        if (lib == null) {
            lib = new FunctionLibrary();
        }
        return lib;
    }

    public Function getFunction(FunctionName name) {
        return functionMap.get(name);
    }

}
