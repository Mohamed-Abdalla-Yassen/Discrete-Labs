package com.example.InferenceRules.Service;

import org.springframework.stereotype.Service;

import java.util.*;


//! Interfaces
interface InferenceRule {
    boolean matches(Expression exp1, Expression exp2);
    Expression apply(Expression exp1, Expression exp2);
}

interface InferenceEngine {
    void addRule(InferenceRule rule);
    void addExpression(Expression exp);
    Expression applyRules();
}

interface Expression {
    String getRepresentation();
    void setRepresentation(String s);
}

// Expression Implementation
class SimpleExpression implements Expression {
    private String representation = "";
    @Override
    public String getRepresentation() { return representation; }
    @Override
    public void setRepresentation(String s) { this.representation = s; }
}

//! Utilities
class LogicUtils {
    // Normalize: remove surrounding spaces and compress internal whitespace around operators.
    public static String normalize(String s) {
        if (s == null) return "";
        s = s.trim();
        // remove spaces around operators for easier parsing
        s = s.replaceAll("\\s*>\\s*", ">");
        s = s.replaceAll("\\s*v\\s*", "v");
        s = s.replaceAll("\\s*~\\s*", "~");
        return s;
    }

    public static boolean isImplication(String s) {
        return s.contains(">");
    }

    public static boolean isDisjunction(String s) {
        return s.contains("v");
    }

    // Return antecedent (left) or consequent (right) of implication, or "" if not implication.
    public static String antecedent(String impl) {
        String[] parts = impl.split(">", 2);
        return parts.length == 2 ? parts[0].trim() : "";
    }
    public static String consequent(String impl) {
        String[] parts = impl.split(">", 2);
        return parts.length == 2 ? parts[1].trim() : "";
    }

    // For disjunction "A v B" return left and right
    public static String leftDisj(String disj) {
        String[] parts = disj.split("v", 2);
        return parts.length == 2 ? parts[0].trim() : "";
    }
    public static String rightDisj(String disj) {
        String[] parts = disj.split("v", 2);
        return parts.length == 2 ? parts[1].trim() : "";
    }

    public static boolean isNegation(String lit) {
        return lit.startsWith("~");
    }

    public static String baseLiteral(String lit) {
        // returns literal without leading ~ (single ~ assumed)
        if (lit.startsWith("~")) return lit.substring(1);
        return lit;
    }

    public static boolean isSingleLiteral(String s) {
        // single variable like p or ~p (longer names allowed too)
        String norm = normalize(s);
        if (norm.length() == 0) return false;
        // must not contain operators > or v
        return !norm.contains(">") && !norm.contains("v");
    }

    public static String simplifyDoubleNegation(String s) {
        // reduce occurrences of "~~" repeatedly
        String res = s;
        while (res.contains("~~")) {
            res = res.replace("~~", "");
        }
        return res;
    }
}

//! Inference Rules

class ModusPonens implements InferenceRule {
    @Override
    public boolean matches(Expression exp1, Expression exp2) {
        String e1 = LogicUtils.normalize(exp1.getRepresentation());
        String e2 = LogicUtils.normalize(exp2.getRepresentation());

        // pattern: (P > Q) and P  -> Q
        if (LogicUtils.isImplication(e1) && LogicUtils.isSingleLiteral(e2)) {
            String ant = LogicUtils.antecedent(e1);
            return ant.equals(e2);
        }
        // vice versa
        if (LogicUtils.isImplication(e2) && LogicUtils.isSingleLiteral(e1)) {
            String ant = LogicUtils.antecedent(e2);
            return ant.equals(e1);
        }
        return false;
    }

    @Override
    public Expression apply(Expression exp1, Expression exp2) {
        if (!matches(exp1, exp2)) return null;
        String e1 = LogicUtils.normalize(exp1.getRepresentation());
        String e2 = LogicUtils.normalize(exp2.getRepresentation());
        String consequent;
        if (LogicUtils.isImplication(e1) && LogicUtils.isSingleLiteral(e2)) {
            consequent = LogicUtils.consequent(e1);
        } else {
            consequent = LogicUtils.consequent(e2);
        }
        consequent = LogicUtils.simplifyDoubleNegation(consequent);
        Expression res = new SimpleExpression();
        res.setRepresentation(consequent);
        return res;
    }
}

class ModusTollens implements InferenceRule {
    @Override
    public boolean matches(Expression exp1, Expression exp2) {
        String e1 = LogicUtils.normalize(exp1.getRepresentation());
        String e2 = LogicUtils.normalize(exp2.getRepresentation());

        // check both orders
        if (LogicUtils.isImplication(e1) && LogicUtils.isSingleLiteral(e2)) {
            String cons = LogicUtils.consequent(e1);
            // standard: p>q and ~q
            if (LogicUtils.isNegation(e2) && LogicUtils.baseLiteral(e2).equals(LogicUtils.baseLiteral(cons))) return true;
            // extended: p>~q and q
            if (LogicUtils.isNegation(cons) && e2.equals(LogicUtils.baseLiteral(cons))) return true;
        }
        if (LogicUtils.isImplication(e2) && LogicUtils.isSingleLiteral(e1)) {
            String cons = LogicUtils.consequent(e2);
            if (LogicUtils.isNegation(e1) && LogicUtils.baseLiteral(e1).equals(LogicUtils.baseLiteral(cons))) return true;
            if (LogicUtils.isNegation(cons) && e1.equals(LogicUtils.baseLiteral(cons))) return true;
        }
        return false;
    }

    @Override
    public Expression apply(Expression exp1, Expression exp2) {
        if (!matches(exp1, exp2)) return null;
        String e1 = LogicUtils.normalize(exp1.getRepresentation());
        String e2 = LogicUtils.normalize(exp2.getRepresentation());
        String antecedent;
        if (LogicUtils.isImplication(e1)) antecedent = LogicUtils.antecedent(e1);
        else antecedent = LogicUtils.antecedent(e2);

        String result = "~" + antecedent;
        result = LogicUtils.simplifyDoubleNegation(result);
        Expression res = new SimpleExpression();
        res.setRepresentation(result);
        return res;
    }
}

class HypotheticalSyllogism implements InferenceRule {
    @Override
    public boolean matches(Expression exp1, Expression exp2) {
        String e1 = LogicUtils.normalize(exp1.getRepresentation());
        String e2 = LogicUtils.normalize(exp2.getRepresentation());
        if (!LogicUtils.isImplication(e1) || !LogicUtils.isImplication(e2)) return false;
        // need consequent of one equal antecedent of the other
        return LogicUtils.consequent(e1).equals(LogicUtils.antecedent(e2))
                || LogicUtils.consequent(e2).equals(LogicUtils.antecedent(e1));
    }

    @Override
    public Expression apply(Expression exp1, Expression exp2) {
        if (!matches(exp1, exp2)) return null;
        String e1 = LogicUtils.normalize(exp1.getRepresentation());
        String e2 = LogicUtils.normalize(exp2.getRepresentation());
        String left, right;
        if (LogicUtils.consequent(e1).equals(LogicUtils.antecedent(e2))) {
            left = LogicUtils.antecedent(e1);
            right = LogicUtils.consequent(e2);
        } else {
            left = LogicUtils.antecedent(e2);
            right = LogicUtils.consequent(e1);
        }
        String result = left + " > " + right;
        result = LogicUtils.simplifyDoubleNegation(result);
        Expression res = new SimpleExpression();
        res.setRepresentation(result);
        return res;
    }
}

class DisjunctiveSyllogism implements InferenceRule {
    @Override
    public boolean matches(Expression exp1, Expression exp2) {
        String e1 = LogicUtils.normalize(exp1.getRepresentation());
        String e2 = LogicUtils.normalize(exp2.getRepresentation());

        // pattern: (P v Q) and ~P  => Q
        if (LogicUtils.isDisjunction(e1) && LogicUtils.isSingleLiteral(e2)) {
            String l = LogicUtils.leftDisj(e1);
            String r = LogicUtils.rightDisj(e1);
            if (LogicUtils.isNegation(e2) && LogicUtils.baseLiteral(e2).equals(LogicUtils.baseLiteral(l))) return true;
            else if (LogicUtils.isNegation(e2) && LogicUtils.baseLiteral(e2).equals(LogicUtils.baseLiteral(r))) return true;
            else if (LogicUtils.isNegation(l) && LogicUtils.baseLiteral(e2).equals(LogicUtils.baseLiteral(l))) return true;
            else if (LogicUtils.isNegation(r) && LogicUtils.baseLiteral(e2).equals(LogicUtils.baseLiteral(r))) return true;
        }
        if (LogicUtils.isDisjunction(e2) && LogicUtils.isSingleLiteral(e1)) {
            String l = LogicUtils.leftDisj(e2);
            String r = LogicUtils.rightDisj(e2);
            if (LogicUtils.isNegation(e1) && LogicUtils.baseLiteral(e1).equals(LogicUtils.baseLiteral(l))) return true;
            else if (LogicUtils.isNegation(e1) && LogicUtils.baseLiteral(e1).equals(LogicUtils.baseLiteral(r))) return true;
            else if (LogicUtils.isNegation(l) && LogicUtils.baseLiteral(e1).equals(LogicUtils.baseLiteral(l))) return true;
            else if (LogicUtils.isNegation(r) && LogicUtils.baseLiteral(e1).equals(LogicUtils.baseLiteral(r))) return true;
        }
        return false;
    }

    @Override
    public Expression apply(Expression exp1, Expression exp2) {
        if (!matches(exp1, exp2)) return null;
        String e1 = LogicUtils.normalize(exp1.getRepresentation());
        String e2 = LogicUtils.normalize(exp2.getRepresentation());
        String result = "";
        if (LogicUtils.isDisjunction(e1) && LogicUtils.isSingleLiteral(e2)) {
            String l = LogicUtils.leftDisj(e1), r = LogicUtils.rightDisj(e1);
            if(LogicUtils.isNegation(e2)) {
                if (LogicUtils.baseLiteral(e2).equals(LogicUtils.baseLiteral(l))) result = r;
                else result = l;
            } else {
                if (LogicUtils.isNegation(l) && LogicUtils.baseLiteral(e2).equals(LogicUtils.baseLiteral(l))) result = r;
                else if (LogicUtils.isNegation(r) && LogicUtils.baseLiteral(e2).equals(LogicUtils.baseLiteral(r))) result = l;
            }
        } else if (LogicUtils.isDisjunction(e2) && LogicUtils.isSingleLiteral(e1)) {
            String l = LogicUtils.leftDisj(e2), r = LogicUtils.rightDisj(e2);
            if(LogicUtils.isNegation(e1)) {
                if (LogicUtils.baseLiteral(e1).equals(LogicUtils.baseLiteral(l))) result = r;
                else result = l;
            } else {
                if (LogicUtils.isNegation(l) && LogicUtils.baseLiteral(e1).equals(LogicUtils.baseLiteral(l))) result = r;
                else if (LogicUtils.isNegation(r) && LogicUtils.baseLiteral(e1).equals(LogicUtils.baseLiteral(r))) result = l;
            }
        }
        result = LogicUtils.simplifyDoubleNegation(result);
        Expression res = new SimpleExpression();
        res.setRepresentation(result);
        return res;
    }
}

class Resolution implements InferenceRule {
    @Override
    public boolean matches(Expression exp1, Expression exp2) {
        String e1 = LogicUtils.normalize(exp1.getRepresentation());
        String e2 = LogicUtils.normalize(exp2.getRepresentation());
        if (!LogicUtils.isDisjunction(e1) || !LogicUtils.isDisjunction(e2)) return false;
        String a = LogicUtils.leftDisj(e1), b = LogicUtils.rightDisj(e1);
        String c = LogicUtils.leftDisj(e2), d = LogicUtils.rightDisj(e2);

        // check complementary pairs among a,b and c,d
        return complementary(a,c) || complementary(a,d) || complementary(b,c) || complementary(b,d);
    }

    @Override
    public Expression apply(Expression exp1, Expression exp2) {
        if (!matches(exp1, exp2)) return null;
        String e1 = LogicUtils.normalize(exp1.getRepresentation());
        String e2 = LogicUtils.normalize(exp2.getRepresentation());
        String a = LogicUtils.leftDisj(e1), b = LogicUtils.rightDisj(e1);
        String c = LogicUtils.leftDisj(e2), d = LogicUtils.rightDisj(e2);

        String left = "", right = "";

        if (complementary(a, c)) { left = b; right = d; }
        else if (complementary(a, d)) { left = b; right = c; }
        else if (complementary(b, c)) { left = a; right = d; }
        else if (complementary(b, d)) { left = a; right = c; }

        String result = left + " v " + right;
        result = LogicUtils.simplifyDoubleNegation(result);
        Expression res = new SimpleExpression();
        res.setRepresentation(result);
        return res;
    }

    private boolean complementary(String x, String y) {
        x = x.trim(); y = y.trim();
        return x.equals("~" + y) || y.equals("~" + x);
    }
}

//! Inference Engine
class SimpleInferenceEngine implements InferenceEngine {
    private final List<InferenceRule> rules = new ArrayList<>();
    private final List<Expression> expressions = new ArrayList<>();

    @Override
    public void addRule(InferenceRule rule) { rules.add(rule); }

    @Override
    public void addExpression(Expression exp) { expressions.add(exp); }

    @Override
    public Expression applyRules() {
        if (expressions.size() < 2) {
            System.out.println("Need two expressions to apply rules.");
            return null;
        }

        Expression e1 = expressions.get(0);
        Expression e2 = expressions.get(1);

        // try each rule for both orders (e1,e2) and (e2,e1)
        for (InferenceRule rule : rules) {
            if (rule.matches(e1, e2)) {
                Expression result = rule.apply(e1, e2);
                if (result != null) {
                    System.out.println("Applied Rule: " + rule.getClass().getSimpleName());
                    System.out.println("Result: " + result.getRepresentation());
                    return result;
                }
            }
            if (rule.matches(e2, e1)) {
                Expression result = rule.apply(e2, e1);
                if (result != null) {
                    System.out.println("Applied Rule: " + rule.getClass().getSimpleName());
                    System.out.println("Result: " + result.getRepresentation());
                    return result;
                }
            }
        }

//        System.out.println("No rule matched.");
        return null;
    }
}

//! MAIN
@Service
public class LogicInference {
    public String solve(String exp1 , String exp2) {
        SimpleInferenceEngine engine = new SimpleInferenceEngine();

        // Add all rules in an order that makes sense
        engine.addRule(new ModusPonens());
        engine.addRule(new ModusTollens());
        engine.addRule(new HypotheticalSyllogism());
        engine.addRule(new DisjunctiveSyllogism());
        engine.addRule(new Resolution());

        Expression e1 = new SimpleExpression(); e1.setRepresentation(exp1);
        Expression e2 = new SimpleExpression(); e2.setRepresentation(exp2);

        engine.addExpression(e1);
        engine.addExpression(e2);

        Expression exp = engine.applyRules();
        if (exp == null) return "No rule matched.";
        else return exp.getRepresentation();
    }
}
