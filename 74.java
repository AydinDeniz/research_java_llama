import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class MathExpressionEvaluator {
    private static final Logger logger = LogManager.getLogger(MathExpressionEvaluator.class);

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("js");

        Map<String, Object> variables = new HashMap<>();

        while (true) {
            System.out.print("Enter a mathematical expression (or 'exit' to quit): ");
            String expression = scanner.nextLine();

            if (expression.equalsIgnoreCase("exit")) {
                break;
            }

            try {
                Object result = engine.eval(expression, variables);
                logger.info("Computed {} = {} at {}", expression, result, System.currentTimeMillis());
                System.out.println("Result: " + result);
            } catch (ScriptException e) {
                logger.error("Error evaluating expression: {}", e.getMessage());
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Scanner;

public class VariableSubstitution {
    private static final Logger logger = LogManager.getLogger(VariableSubstitution.class);

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter a variable name: ");
        String variableName = scanner.nextLine();

        System.out.print("Enter a value for the variable: ");
        String value = scanner.nextLine();

        // Substitute variable in expression
        String expression = "2 * " + variableName + " + 3";
        String substitutedExpression = expression.replace(variableName, value);

        logger.info("Substituted expression: {}", substitutedExpression);
        System.out.println("Substituted expression: " + substitutedExpression);
    }
}