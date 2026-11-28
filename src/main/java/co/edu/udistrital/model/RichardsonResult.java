package co.edu.udistrital.model;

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
    private final Double forwardDifference;
    private final Double backwardDifference;
    private final double initialCenteredDifference;
    private final Double fivePointCenteredDifference;
    private final boolean convergedByTolerance;
    private final boolean roundingWarning;

    public RichardsonResult(Function function, double x, double initialH, 
            double[][] table, double[] stepSizes, int computedLevels, 
            double finalApproximation, double estimatedError, Double exactValue,
            Double exactAbsoluteError, Double relativePercentageError, 
            Double forwardDifference, Double backwardDifference, 
            double initialCenteredDifference, 
            Double fivePointCenteredDifference, boolean convergedByTolerance,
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
        this.backwardDifference = backwardDifference;
        this.initialCenteredDifference = initialCenteredDifference;
        this.fivePointCenteredDifference = fivePointCenteredDifference;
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

    public Double getForwardDifference() {
        return forwardDifference;
    }

    public Double getBackwardDifference() {
        return backwardDifference;
    }

    public double getInitialCenteredDifference() {
        return initialCenteredDifference;
    }

    public Double getFivePointCenteredDifference() {
        return fivePointCenteredDifference;
    }

    public boolean isConvergedByTolerance() {
        return convergedByTolerance;
    }

    public boolean isRoundingWarning() {
        return roundingWarning;
    }
}