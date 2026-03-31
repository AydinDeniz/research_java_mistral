import net.sourceforge.jeval.EvaluationException;
import net.sourceforge.jeval.Evaluator;
import net.sourceforge.jeval.function.Function;
import net.sourceforge.jeval.function.FunctionConstants;
import net.sourceforge.jeval.function.FunctionHelper;
import net.sourceforge.jeval.function.FunctionResult;
import net.sourceforge.jeval.function.FunctionType;

import java.util.HashMap;
import java.util.Map;

public class ExpressionEvaluator {
    private Evaluator evaluator;

    public ExpressionEvaluator() {
        this.evaluator = new Evaluator();
        evaluator.getVariables().putAll(FunctionConstants.getStandardFunctions());
    }

    public void setVariable(String name, double value) {
        evaluator.getVariables().put(name, value);
    }

    public double evaluate(String expression) throws EvaluationException {
        return evaluator.evaluate(expression);
    }
}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoggerUtil {
    private static final Logger logger = LoggerFactory.getLogger(LoggerUtil.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void logComputation(String expression, double result) {
        String timestamp = LocalDateTime.now().format(formatter);
        logger.info("{} - Expression: {}, Result: {}", timestamp, expression, result);
    }
}
import net.sourceforge.jeval.EvaluationException;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ExpressionEvaluator evaluator = new ExpressionEvaluator();

        while (true) {
            System.out.println("Enter a mathematical expression (or 'exit' to quit):");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("exit")) {
                break;
            }

            try {
                double result = evaluator.evaluate(input);
                LoggerUtil.logComputation(input, result);
                System.out.println("Result: " + result);
            } catch (EvaluationException e) {
                System.out.println("Error evaluating expression: " + e.getMessage());
            }
        }

        scanner.close();
    }
}