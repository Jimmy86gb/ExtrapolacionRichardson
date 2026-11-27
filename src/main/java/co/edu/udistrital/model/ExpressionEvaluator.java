package co.edu.udistrital.model;

import java.util.function.DoubleUnaryOperator;

/**
 *
 * @author Jimmy86gb
 */
public class ExpressionEvaluator {

    public static DoubleUnaryOperator compile(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            throw new IllegalArgumentException("La expresion no puede estar "
                    + "vacia.");
        }
        String cleaned = expression.replace(" ", "").toLowerCase();
        new Parser(cleaned, 1.0, true).parse();
        return x -> new Parser(cleaned, x, false).parse();
    }

    private static class Parser {

        private final String text;
        private final double xValue;
        private final boolean validationMode;
        private int pos = -1;
        private int ch;

        Parser(String text, double xValue, boolean validationMode) {
            this.text = text;
            this.xValue = xValue;
            this.validationMode = validationMode;
        }

        private void nextChar() {
            ch = (++pos < text.length()) ? text.charAt(pos) : -1;
        }

        private boolean consume(int expected) {
            if (ch == expected) {
                nextChar();
                return true;
            }
            return false;
        }

        double parse() {
            nextChar();
            double result = parseExpression();
            if (pos < text.length()) {
                throw new IllegalArgumentException("Caracter inesperado: '" + 
                        (char) ch + "' en la posicion " + pos);
            }
            return result;
        }

        private double parseExpression() {
            double x = parseTerm();
            while (true) {
                if (consume('+')) {
                    x += parseTerm();
                } else if (consume('-')) {
                    x -= parseTerm();
                } else {
                    return x;
                }
            }
        }

        private double parseTerm() {
            double x = parseFactor();
            while (true) {
                if (consume('*')) {
                    x *= parseFactor();
                } else if (consume('/')) {
                    double divisor = parseFactor();
                    if (validationMode) {
                        x = 1.0;
                    } else {
                        if (divisor == 0.0) {
                            throw new ArithmeticException("Division por cero "
                                    + "al evaluar la expresion.");
                        }
                        x /= divisor;
                    }
                } else {
                    return x;
                }
            }
        }

        private double parseFactor() {
            if (consume('+')) {
                return parseFactor();
            }
            if (consume('-')) {
                return -parseFactor();
            }
            return parsePower();
        }

        private double parsePower() {
            double base = parsePrimary();
            if (consume('^')) {
                double exponent = parseFactor();
                return validationMode ? 1.0 : Math.pow(base, exponent);
            }
            return base;
        }

        private double parsePrimary() {
            double x;
            int startPos = this.pos;

            if (consume('(')) {
                x = parseExpression();
                if (!consume(')')) {
                    throw new IllegalArgumentException("Falta cerrar un "
                            + "parentesis ')'.");
                }
            } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                while ((ch >= '0' && ch <= '9') || ch == '.') {
                    nextChar();
                }
                String numberStr = text.substring(startPos, this.pos);
                try {
                    x = Double.parseDouble(numberStr);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Numero mal formado: " 
                            + numberStr);
                }
            } else if (ch >= 'a' && ch <= 'z') {
                while (ch >= 'a' && ch <= 'z') {
                    nextChar();
                }
                String identifier = text.substring(startPos, this.pos);
                if (identifier.equals("x")) {
                    x = xValue;
                } else if (identifier.equals("pi")) {
                    x = Math.PI;
                } else if (identifier.equals("e")) {
                    x = Math.E;
                } else {
                    if (!consume('(')) {
                        throw new IllegalArgumentException("Funcion o "
                                + "identificador desconocido: '" + identifier + 
                                "'");
                    }
                    double arg = parseExpression();
                    if (!consume(')')) {
                        throw new IllegalArgumentException("Falta cerrar "
                                + "parentesis en la funcion " + identifier);
                    }
                    x = applyFunction(identifier, arg);
                }
            } else {
                throw new IllegalArgumentException("Expresion invalida cerca "
                        + "de la posicion " + pos);
            }

            return x;
        }

        private double applyFunction(String name, double arg) {
            if (validationMode) {
                switch (name) {
                    case "sin":
                    case "cos":
                    case "tan":
                    case "asin":
                    case "acos":
                    case "atan":
                    case "exp":
                    case "ln":
                    case "log":
                    case "sqrt":
                    case "abs":
                        return 1.0;
                    default:
                        throw new IllegalArgumentException("Funcion matematica "
                                + "no soportada: " + name);
                }
            }
            switch (name) {
                case "sin":
                    return Math.sin(arg);
                case "cos":
                    return Math.cos(arg);
                case "tan":
                    return Math.tan(arg);
                case "asin":
                    return Math.asin(arg);
                case "acos":
                    return Math.acos(arg);
                case "atan":
                    return Math.atan(arg);
                case "exp":
                    return Math.exp(arg);
                case "ln":
                    return Math.log(arg);
                case "log":
                    return Math.log10(arg);
                case "sqrt":
                    return Math.sqrt(arg);
                case "abs":
                    return Math.abs(arg);
                default:
                    throw new IllegalArgumentException("Funcion matematica no "
                            + "soportada: " + name);
            }
        }
    }
}