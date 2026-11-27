package co.edu.udistrital.model;

/**
 *
 * @author Jimmy86gb
 */
public class RichardsonResult {

    private final Function function;
    private final double x;
    private final double initialH;
    private final double[][] table;
    private final double[] stepSizes;
    private final int computedLevels;
    private final double finalApproximation;
    private final double estimatedError;
    private final Double exactValue;
    private final Double exactAbsoluteError;
    private final Double relativePercentageError;
    private final double forwardDifference;
    private final double initialCenteredDifference;
    private final boolean convergedByTolerance;
    private final boolean roundingWarning;

    public RichardsonResult(Function function, double x, double initialH, double[][] table,
                            double[] stepSizes, int computedLevels, double finalApproximation,
                            double estimatedError, Double exactValue, Double exactAbsoluteError,
                            Double relativePercentageError, double forwardDifference,
                            double initialCenteredDifference, boolean convergedByTolerance,
                            boolean roundingWarning) {
        this.function = function;
        this.x = x;
        this.initialH = initialH;
        this.table = table;
        this.stepSizes = stepSizes;
        this.computedLevels = computedLevels;
        this.finalApproximation = finalApproximation;
        this.estimatedError = estimatedError;
        this.exactValue = exactValue;
        this.exactAbsoluteError = exactAbsoluteError;
        this.relativePercentageError = relativePercentageError;
        this.forwardDifference = forwardDifference;
        this.initialCenteredDifference = initialCenteredDifference;
        this.convergedByTolerance = convergedByTolerance;
        this.roundingWarning = roundingWarning;
    }

    public Function getFunction() {
        return function;
    }

    public double getX() {
        return x;
    }

    public double getInitialH() {
        return initialH;
    }

    public double[][] getTable() {
        return table;
    }

    public double[] getStepSizes() {
        return stepSizes;
    }

    public int getComputedLevels() {
        return computedLevels;
    }

    public double getFinalApproximation() {
        return finalApproximation;
    }

    public double getEstimatedError() {
        return estimatedError;
    }

    public Double getExactValue() {
        return exactValue;
    }

    public Double getExactAbsoluteError() {
        return exactAbsoluteError;
    }

    public Double getRelativePercentageError() {
        return relativePercentageError;
    }

    public double getForwardDifference() {
        return forwardDifference;
    }

    public double getInitialCenteredDifference() {
        return initialCenteredDifference;
    }

    public boolean isConvergedByTolerance() {
        return convergedByTolerance;
    }

    public boolean isRoundingWarning() {
        return roundingWarning;
    }
}