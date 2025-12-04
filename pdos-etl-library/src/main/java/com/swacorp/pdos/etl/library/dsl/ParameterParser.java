package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.enumerable.TypeKey;
import com.swacorp.pdos.etl.library.exception.DSLParseException;

public class ParameterParser {
    private final String parameterString;
    private int currentIndex;
    private String nextFound;

    public ParameterParser(String parameterString) {
        this.parameterString = parameterString;
        currentIndex = 0;
    }

    public boolean find() throws DSLParseException {
        if (isEndOfParameterString()) {
            return false;
        }
        while (parameterString.charAt(currentIndex) == ',') {
            currentIndex++;
            if (isEndOfParameterString()) {
                return false;
            }
        }

        // determine type of parameter
        int startingSpot = currentIndex;
        boolean keyCharacterFound = false;
        char keyCharacter = ',';
        if (isVariable()) {
            keyCharacterFound = true;
            keyCharacter = '$';
        }
        while (!keyCharacterFound) {
            if (parameterString.charAt(currentIndex) == '`'
                    || parameterString.charAt(currentIndex) == '(') {
                keyCharacterFound = true;
                keyCharacter = parameterString.charAt(currentIndex);
            }
            currentIndex++;
            if (isEndOfParameterString()) {
                nextFound = parameterString.substring(startingSpot, currentIndex);
                return true;
            }
        }

        // parse next parameter based on parameter type
        switch (keyCharacter) {
            case '`': {
                if (!getLiteralParameter()) {
                    return false;
                }
                break;
            }
            case '$': {
                while (!isEndOfParameterString() && parameterString.charAt(currentIndex) != ',') {
                    currentIndex++;
                }
                nextFound = parameterString.substring(startingSpot, currentIndex);
                break;
            }
            case '(': {
                if (!searchForMatchingEndParenthesis()) {
                    return false;
                }
                nextFound = parameterString.substring(startingSpot, currentIndex);
                break;
            }
            default: {
                throw new DSLParseException("Could not parse the parameters of the function: " + parameterString);
            }
        }

        return true;
    }

    public String group() {
        return nextFound;
    }

    private boolean searchForMatchingEndParenthesis() {
        while (parameterString.charAt(currentIndex) != ')') {
            currentIndex++;
            if (parameterString.charAt(currentIndex - 1) == '(') {
                if (isEndOfParameterString()) {
                    return false;
                }
                if (!searchForMatchingEndParenthesis()) {
                    return false;
                }
            } else {
                if (isEndOfParameterString()) {
                    return false;
                }
            }
        }
        currentIndex++;
        return true;
    }

    // function searches for closing tick and ignores all other characters inside the tick
    // This is needed to avoid any commas or parentheses inside the ticks
    private boolean getLiteralParameter() {
        int startingSpot = currentIndex - 1;
        while (parameterString.charAt(currentIndex) != '`') {
            currentIndex++;
            if (isEndOfParameterString()) {
                return false;
            }
        }
        currentIndex++;
        nextFound = parameterString.substring(startingSpot, currentIndex);
        return true;
    }



    private boolean isVariable() {
        while (Character.isWhitespace(parameterString.charAt(currentIndex))) {
            currentIndex++;
            if (isEndOfParameterString()) {
                return false;
            }
        }
        TypeKey currentType = TypeKey.findByKey(parameterString.charAt(currentIndex));
        return currentType != TypeKey.Literal && currentType != TypeKey.Function;
    }

    private boolean isEndOfParameterString() {
        return currentIndex >= parameterString.length();
    }
}
