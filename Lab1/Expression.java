import java.util.Stack;
import java.util.Map;
import java.util.HashMap;


// ! Part 1

interface Expression { 
    String getRepresentation(); 
    void setRepresentation(String representation); 
} 
// ! ===============================================
interface LogicalExpressionSolver { 
    boolean evaluateExpression(Expression expression); 
} 
// ! ===============================================

class SimpleExpression implements Expression {
    private String representation;
    private Map<Character, Boolean> variableValues = new HashMap<>();

    @Override
    public String getRepresentation() {
        return this.representation;
    }

    @Override
    public void setRepresentation(String representation) {
        this.representation = representation;
    }

    public Map<Character, Boolean> getVariableValues() {
        return variableValues;
    }
    public void setVariableValues(Map<Character, Boolean> variableValues) {
        this.variableValues = variableValues;
    }
}
// ! ===============================================

class Solver implements LogicalExpressionSolver {
    @Override
    public boolean evaluateExpression(Expression expression) {
        String postfix = infixToPostfix(expression.getRepresentation());

        boolean result = evaluatePostfix(postfix, ((SimpleExpression)expression).getVariableValues());
        return result;
    }


    public String infixToPostfix(String expression) {
        Stack<Character> stack = new Stack<>(); // stack to hold operators
        String postfix = "";

        for (Character ch : expression.toCharArray()) {
            if(ch == '~') {
                while (!stack.isEmpty() && stack.peek() == '~') {
                    postfix += stack.pop();
                }
                stack.push(ch);
            }
            else if(ch == '^' || ch == 'v') {
                while (!stack.isEmpty() && (stack.peek() == '~' || stack.peek() == '^' || stack.peek() == 'v')) {
                    postfix += stack.pop();
                }
                stack.push(ch);
            } 
            else if(ch == '>') {
                while (!stack.isEmpty() && (stack.peek() == '~' || stack.peek() == '^' || stack.peek() == 'v' || stack.peek() == '>')) {
                    postfix += stack.pop();
                }
                stack.push(ch);
            } 
            else if(ch == '(') {
                stack.push(ch);
            } 
            else if(ch == ')') {
                while (!stack.isEmpty() && stack.peek() != '(') {
                    postfix += stack.pop();
                }
                stack.pop(); // remove '(' from stack
            }
            else {
                postfix += ch; // operand
            }
        }
        while (!stack.isEmpty()) {
            postfix += stack.pop();
        }
        return postfix;
    }


    public boolean evaluatePostfix(String postfix, Map<Character, Boolean> variableValues) {
        Stack<Boolean> operandStack = new Stack<>();
        for (char ch : postfix.toCharArray()) {
            if (Character.isLetter(ch) && ch != 'v') {
                operandStack.push(variableValues.get(ch));
            } else if (ch == '~') {
                boolean operand = operandStack.pop(); 
                operandStack.push(!operand);
            } else {
                boolean right = operandStack.pop();
                boolean left = operandStack.pop();
                switch (ch) {
                    case '^':
                        operandStack.push(left && right);
                        break;
                    case 'v':
                        operandStack.push(left || right);
                        break;
                    case '>':
                        operandStack.push(!left || right);
                        break;
                }
            }
        }
        return operandStack.pop();
    }
}

