package co.edu.udistrital.model;

import java.util.function.DoubleUnaryOperator;

/**
 *
 * @author Jimmy86gb
 */
public class Function {

    private final String name;
    private final String expression;
    private final DoubleUnaryOperator function;
    private final DoubleUnaryOperator exactDerivative;
    private final double suggestedX;
    private final double suggestedH;

    public Function(String name, String expression, 
            DoubleUnaryOperator function, DoubleUnaryOperator exactDerivative, 
            double suggestedX, double suggestedH) {
        this.name = name;
        this.expression = expression;
        this.function = function;
        this.exactDerivative = exactDerivative;
        this.suggestedX = suggestedX;
        this.suggestedH = suggestedH;
    }

    public Function(String expression, DoubleUnaryOperator function) {
        this("Funcion personalizada", expression, function, null, 1.0, 0.5);
    }

    public double evaluate(double x) {
        double value = function.applyAsDouble(x);
        if (!Double.isFinite(value)) {
            throw new ArithmeticException("La funcion no esta definida o "
                    + "diverge en x = " + x);
        }
        return value;
    }

    public boolean hasExactDerivative() {
        return exactDerivative != null;
    }

    public double evaluateExactDerivative(double x) {
        if (exactDerivative == null) {
            throw new UnsupportedOperationException("Esta funcion no tiene "
                    + "derivada analitica registrada.");
        }
        return exactDerivative.applyAsDouble(x);
    }

    public String getName() {
        return name;
    }

    public String getExpression() {
        return expression;
    }

    public double getSuggestedX() {
        return suggestedX;
    }

    public double getSuggestedH() {
        return suggestedH;
    }
}
