import java.util.ArrayList;
import java.util.List;

/**
 * NewtonRaphsonCalculator
 * Core logic for the Newton-Raphson root-finding method.
 * Converted from calculate.html (MathCore web app).
 */
public class NewtonRaphsonCalculator {

    private static final double H = 0.0001; // Step size for numerical derivative

    // -------------------------------------------------------------------------
    // Data model for a single iteration
    // -------------------------------------------------------------------------
    public static class Iteration {
        public final int    n;
        public final double xn;
        public final double fx;
        public final double fpx;
        public final double xn1;
        public final double error;

        public Iteration(int n, double xn, double fx, double fpx, double xn1) {
            this.n     = n;
            this.xn    = xn;
            this.fx    = fx;
            this.fpx   = fpx;
            this.xn1   = xn1;
            this.error = Math.abs(xn1 - xn);
        }
    }

    // -------------------------------------------------------------------------
    // Data model for the full result set
    // -------------------------------------------------------------------------
    public static class Result {
        public final List<Iteration> iterations;
        public final double          finalRoot;
        public final int             totalIterations;

        public Result(List<Iteration> iterations) {
            this.iterations      = iterations;
            this.finalRoot       = iterations.get(iterations.size() - 1).xn1;
            this.totalIterations = iterations.size();
        }
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Run the Newton-Raphson method.
     *
     * @param funcStr      Mathematical expression string (e.g. "x^2 - 4")
     * @param x0           Initial guess
     * @param maxIter      Maximum number of iterations (1-50)
     * @return             Result containing all iteration data
     * @throws IllegalArgumentException if inputs are invalid
     * @throws ArithmeticException      if derivative is too close to zero
     */
    public static Result compute(String funcStr, double x0, int maxIter) {
        if (funcStr == null || funcStr.isBlank()) {
            throw new IllegalArgumentException("Function string must not be empty.");
        }
        if (maxIter < 1 || maxIter > 50) {
            throw new IllegalArgumentException("Iterations must be between 1 and 50.");
        }

        // Validate expression by evaluating at x=0
        evaluate(funcStr, 0.0);

        List<Iteration> iterations = new ArrayList<>();
        double xn = x0;

        for (int n = 0; n <= maxIter; n++) {
            double fx  = evaluate(funcStr, xn);
            double fpx = numericalDerivative(funcStr, xn);

            if (Math.abs(fpx) < 1e-10) {
                throw new ArithmeticException(
                    "Derivative is too close to zero at x=" + xn + ". Choose a different initial guess.");
            }

            double xn1 = xn - (fx / fpx);
            iterations.add(new Iteration(n, xn, fx, fpx, xn1));
            xn = xn1;
        }

        return new Result(iterations);
    }

    // -------------------------------------------------------------------------
    // Expression evaluator — mirrors evaluateExpression() in the JS
    // -------------------------------------------------------------------------

    /**
     * Evaluate a simple math expression in x.
     * Supports: +, -, *, /, ^ (power), sqrt(), sin(), cos(), tan(),
     *           log(), abs(), exp(), pi, e, and implicit multiplication (2x, x2, etc.)
     */
    public static double evaluate(String expression, double x) {
        try {
            String expr = expression.trim().toLowerCase();

            // Replace constants
            expr = expr.replace("pi", String.valueOf(Math.PI));
            expr = expr.replace("\\be\\b", String.valueOf(Math.E)); // standalone e

            // Replace mathematical functions (order matters – longer names first)
            expr = expr.replace("sqrt", "§sqrt§");
            expr = expr.replace("sin",  "§sin§");
            expr = expr.replace("cos",  "§cos§");
            expr = expr.replace("tan",  "§tan§");
            expr = expr.replace("log",  "§log§");
            expr = expr.replace("abs",  "§abs§");
            expr = expr.replace("exp",  "§exp§");

            // Implicit multiplication: 2x → 2*x,  )x → )*x,  x2 → x*2,  x( → x*(
            expr = expr.replaceAll("(\\d)\\s*x\\b", "$1*x");
            expr = expr.replaceAll("\\)(\\s*)x\\b", ")*x");
            expr = expr.replaceAll("\\bx(\\s*)(\\d)", "x*$2");
            expr = expr.replaceAll("\\bx(\\s*)\\(", "x*(");

            // Substitute x value
            expr = expr.replaceAll("\\bx\\b", "(" + x + ")");

            // Restore function names
            expr = expr.replace("§sqrt§", "sqrt");
            expr = expr.replace("§sin§",  "sin");
            expr = expr.replace("§cos§",  "cos");
            expr = expr.replace("§tan§",  "tan");
            expr = expr.replace("§log§",  "log");
            expr = expr.replace("§abs§",  "abs");
            expr = expr.replace("§exp§",  "exp");

            // Replace ^ with pow notation and evaluate
            return parseExpression(expr);

        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid expression: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Recursive descent parser (handles +, -, *, /, ^, unary -, functions)
    // -------------------------------------------------------------------------

    private static int pos;
    private static String src;

    private static synchronized double parseExpression(String expr) {
        src = expr.replaceAll("\\s+", "");
        pos = 0;
        double result = parseAddSub();
        if (pos < src.length()) {
            throw new IllegalArgumentException("Unexpected character: " + src.charAt(pos));
        }
        return result;
    }

    private static double parseAddSub() {
        double left = parseMulDiv();
        while (pos < src.length() && (src.charAt(pos) == '+' || src.charAt(pos) == '-')) {
            char op = src.charAt(pos++);
            double right = parseMulDiv();
            left = (op == '+') ? left + right : left - right;
        }
        return left;
    }

    private static double parseMulDiv() {
        double left = parsePow();
        while (pos < src.length() && (src.charAt(pos) == '*' || src.charAt(pos) == '/')) {
            char op = src.charAt(pos++);
            double right = parsePow();
            if (op == '/' && right == 0) throw new ArithmeticException("Division by zero");
            left = (op == '*') ? left * right : left / right;
        }
        return left;
    }

    private static double parsePow() {
        double base = parseUnary();
        if (pos < src.length() && src.charAt(pos) == '^') {
            pos++;
            double exp = parseUnary(); // right-associative
            base = Math.pow(base, exp);
        }
        return base;
    }

    private static double parseUnary() {
        if (pos < src.length() && src.charAt(pos) == '-') {
            pos++;
            return -parsePrimary();
        }
        if (pos < src.length() && src.charAt(pos) == '+') {
            pos++;
        }
        return parsePrimary();
    }

    private static double parsePrimary() {
        // Parenthesised sub-expression
        if (pos < src.length() && src.charAt(pos) == '(') {
            pos++; // consume '('
            double val = parseAddSub();
            if (pos < src.length() && src.charAt(pos) == ')') pos++;
            return val;
        }

        // Named functions
        String[] funcs = {"sqrt", "sin", "cos", "tan", "log", "abs", "exp"};
        for (String fn : funcs) {
            if (src.startsWith(fn, pos)) {
                pos += fn.length();
                if (pos < src.length() && src.charAt(pos) == '(') {
                    pos++;
                    double arg = parseAddSub();
                    if (pos < src.length() && src.charAt(pos) == ')') pos++;
                    return applyFunction(fn, arg);
                }
            }
        }

        // Number (including the already-substituted x value and pi/e)
        int start = pos;
        if (pos < src.length() && src.charAt(pos) == '-') pos++; // negative literal
        while (pos < src.length() && (Character.isDigit(src.charAt(pos)) || src.charAt(pos) == '.')) pos++;
        // scientific notation
        if (pos < src.length() && (src.charAt(pos) == 'e' || src.charAt(pos) == 'E')) {
            pos++;
            if (pos < src.length() && (src.charAt(pos) == '+' || src.charAt(pos) == '-')) pos++;
            while (pos < src.length() && Character.isDigit(src.charAt(pos))) pos++;
        }
        if (start == pos) throw new IllegalArgumentException("Unexpected token at: " + src.substring(pos));
        return Double.parseDouble(src.substring(start, pos));
    }

    private static double applyFunction(String fn, double arg) {
        return switch (fn) {
            case "sqrt" -> Math.sqrt(arg);
            case "sin"  -> Math.sin(arg);
            case "cos"  -> Math.cos(arg);
            case "tan"  -> Math.tan(arg);
            case "log"  -> Math.log(arg);
            case "abs"  -> Math.abs(arg);
            case "exp"  -> Math.exp(arg);
            default     -> throw new IllegalArgumentException("Unknown function: " + fn);
        };
    }

    // -------------------------------------------------------------------------
    // Numerical derivative — central difference (mirrors JS numericalDerivative)
    // -------------------------------------------------------------------------

    public static double numericalDerivative(String funcStr, double x) {
        double fxPlusH  = evaluate(funcStr, x + H);
        double fxMinusH = evaluate(funcStr, x - H);
        return (fxPlusH - fxMinusH) / (2 * H);
    }
}
