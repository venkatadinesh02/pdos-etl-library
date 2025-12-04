package com.swacorp.pdos.etl.library.dsl;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.enumerable.TypeKey;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.function.FunctionLibrary;
import com.swacorp.pdos.etl.library.function.FunctionName;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public abstract class Node<R> {
    public abstract R transformFields(Document input, FunctionLibrary functionLibrary) throws DSLTransformException;
    public abstract R transformMetadata(List<Document> inputs, FunctionLibrary functionLibrary) throws DSLTransformException;

    private static final Pattern isFunctionPattern = Pattern.compile("\\w+\\(");

    public static Node<?> parse(String functionDescription) throws DSLParseException {
        if (functionDescription.isEmpty()) {
            return new StringLiteral("");
        }
        TypeKey typeKey = TypeKey.findByKey(functionDescription.stripLeading().charAt(0));
        switch (typeKey) {
            case StringType:
                return new StringVariable(functionDescription);
            case NumberType:
                return new NumberVariable(functionDescription);
            case BooleanType:
                return new BooleanVariable(functionDescription);
            case DateType:
                return new DateVariable(functionDescription);
            case CollectionType:
                return new CollectionVariable(functionDescription);
            case Literal:
                return Literal.create(functionDescription.stripLeading().stripTrailing());
            default:
                return createFunction(functionDescription.stripLeading().stripTrailing());
        }
    }

    private static Node<?> createFunction(String functionDescription) throws DSLParseException {
        if (isFunctionPattern.matcher(functionDescription).find() && functionDescription.lastIndexOf(')') == functionDescription.length()-1) { //isFunction
            String parameterDetails = functionDescription.substring(functionDescription.indexOf('(')+1, functionDescription.lastIndexOf(')'));
            ParameterParser matcherForParameters = new ParameterParser(parameterDetails);
            List<Node<?>> parameters = new ArrayList<>();
            while (matcherForParameters.find()) {
                parameters.add(parse(matcherForParameters.group()));
            }
            String nameDescription = functionDescription.substring(0, functionDescription.indexOf('('));
            FunctionName name = null;
            try {
                name = FunctionName.valueOf(nameDescription);
            } catch (NullPointerException | IllegalArgumentException e) {
                throw new DSLParseException(String.join(" ","Function name was not found in Function Library:", nameDescription));
            }
            return new FunctionNode(parameters, name);
        }
        else {
            throw new DSLParseException(String.join(" ", "Transformation is not a variable, function, or literal:", functionDescription));
        }
    }

    /**
     * Provides the list of variable paths associated with the given PTL statement
     * @param functionDescription - PTL statement
     * @return List of variable paths
     * @throws DSLParseException when the given PTL statement is not valid
     */
    public static List<String> getVariablePaths(String functionDescription) throws DSLParseException {
        Node<?> node = parse(functionDescription);
        List<String> variablePaths = new ArrayList<>();
        return getVariablePaths(node, variablePaths);
    }

    private static List<String> getVariablePaths(Node<?> node, List<String> variablePaths) {
        if (node instanceof Variable) {
            variablePaths.add(((Variable<?>) node).getOriginalPathToValue());
        } else if (node instanceof FunctionNode){
            List<Node<?>> parameters = ((FunctionNode<?>) node).getParameters();
            for (Node<?> parameterNode : parameters) {
                variablePaths = getVariablePaths(parameterNode, variablePaths);
            }
        }
        // No variable paths to be returned for Literals
        return variablePaths;
    }
}
