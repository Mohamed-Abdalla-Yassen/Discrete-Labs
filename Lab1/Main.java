import java.util.Scanner;
import java.util.regex.*;
import java.util.Map;
import java.util.HashMap;
public class Main {
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter a logical expression: ");
        String input = scanner.nextLine();
        System.out.println();
        input = input.replaceAll("\\s+", ""); //! remove spaces

        // ! check input validity here
        String pattern = "(~\\^|~v|~>|v\\^|v>|>\\^|>v|\\^v|\\^>)";
        if (Pattern.compile(pattern).matcher(input).find()) {
            System.out.print("Wrong expression");
            System.exit(0);
        }

        // ! get the boolean values for variables
        Map<Character, Boolean> variableValues = new HashMap<>();
        for (char ch : input.toCharArray()) {
            if (Character.isLetter(ch) && ch != 'v') {
                System.out.print("Enter value for " + ch + " (true/false): ");
                boolean value = scanner.nextBoolean();
                variableValues.put(ch, value);
            }
        }

        // ! create expression and solver
        Expression expression = new SimpleExpression();
        expression.setRepresentation(input);
        ((SimpleExpression)expression).setVariableValues(variableValues);

        LogicalExpressionSolver solver = new Solver();
        boolean result = solver.evaluateExpression(expression);

        System.out.println("The result of the expression is: " + result);
        scanner.close();
    }
}
