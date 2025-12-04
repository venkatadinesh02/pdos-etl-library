package com.swacorp.pdos.etl.library.function;

import static com.swacorp.pdos.etl.library.function.FunctionLibrary.UNLIMITED;

public enum FunctionName {
    CapitalizeFirstLetter("CapitalizeFirstLetter", 1),
    JoinWithDelimiter("JoinWithDelimiter", UNLIMITED),
    GetLastCharacters("GetLastCharacters", 2),
    FormatDate("FormatDate", 4),
    GetCurrentDate("GetCurrentDate",0),
    GetNumberOfDocuments("GetNumberOfDocuments",0),
    IfMissingThenReplace("IfMissingThenReplace", 2),
    ReplaceIfMatch("ReplaceIfMatch", 3),
    IfMatchOrElse("IfMatchOrElse", 4),
    GetFirstCharacters("GetFirstCharacters", 2),
    LeadingZeros("LeadingZeros", 2),
    FormatAsSSN("FormatAsSSN", 1),
    FormatAsDashPhoneNumber("FormatAsDashPhoneNumber", 1),
    RemoveNonDigitCharacters("RemoveNonDigitCharacters", 1),
    RemoveLeadingWhiteSpace("RemoveLeadingWhiteSpace", 1),
    FixedWidth("FixedWidth", 2),
    RegexString("RegexString", 2),
    ConvertRegionName("ConvertRegionName", 1),
    GetSubString("GetSubString", 3),
    Join("Join", UNLIMITED),
    GetBusinessProcessReason("GetBusinessProcessReason", 3),
    GetMostRecentBPField("GetMostRecentBPField", 2),
    GetFirstFieldFromArray("GetFirstFieldFromArray", 2),
    ReplaceString("ReplaceString", 3),
    LeftPad("LeftPad", 3),
    RightPad("RightPad", 3),
    GetCountOfAggregatedDocuments("GetCountOfAggregatedDocuments", 0),
    TimeSince("TimeSince", 2),
    INT5078_Shoebox_ProjectName("INT5078_Shoebox_ProjectName", 4),
    INT5078_Shoebox_Status("INT5078_Shoebox_Status", 2),
    RemoveGivenCharacters("RemoveGivenCharacters", 2),
    ConvertHCMWorkerStatusCodeOrDescription("ConvertHCMWorkerStatusCodeOrDescription", 1),
    INT5143_OQS_GetLatestPassportField("INT5143_OQS_GetLatestPassportField", 2),
    ConvertISO2CountryCodeToISO3("ConvertISO2CountryCodeToISO3",1),
    ReplaceRegex("ReplaceRegex", 3),
    GetElementFromArray("GetElementFromArray", 2),
    GetFirstElementFromArrayContainingString("GetFirstElementFromArrayContainingString", 2),
    GetFirstElementFromArray("GetFirstElementFromArray", 1),
    GetBooleanFieldFromArray("GetBooleanFieldFromArray", 2),
    Required("Required", 1),
    IfNotRegexStringReturnEmptyString("IfNotRegexStringReturnEmptyString", 2);

    private String name = "";
    private int numberOfParameters = UNLIMITED;

    FunctionName(String syntax, int numberOfParameters) {
        if (!syntax.isEmpty()) {
            if (Character.isLetter(syntax.charAt(0))) {
                this.name = syntax;
                this.numberOfParameters = numberOfParameters;
            } else {
                throw new ExceptionInInitializerError("Function name can only start with a letter.");
            }
        } else {
            throw new ExceptionInInitializerError("Function name cannot be an empty string.");
        }
    }

    public boolean validNumberOfParameters(int parameters) {
        if (numberOfParameters == UNLIMITED) {
            return true;
        }
        else if (parameters == numberOfParameters) {
            return true;
        }
        else {
            return false;
        }
    }
}