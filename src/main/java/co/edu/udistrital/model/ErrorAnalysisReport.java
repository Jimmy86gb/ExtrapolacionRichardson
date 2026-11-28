package co.edu.udistrital.model;

import java.util.Collections;
import java.util.List;

/**
 *
 * @author Jimmy86gb
 */
public class ErrorAnalysisReport {

    public static class StepEntry {

        private final double stepH;
        private final Double forwardError;
        private final Double centeredApprox;
        private final Double centeredError;
        private final Double fivePointError;

        public StepEntry(double stepH, Double forwardError, 
                Double centeredApprox,Double centeredError, 
                Double fivePointError) {
            this.stepH = stepH;
            this.forwardError = forwardError;
            this.centeredApprox = centeredApprox;
            this.centeredError = centeredError;
            this.fivePointError = fivePointError;
        }

        public double getStepH() {
            return stepH;
        }

        public Double getForwardError() {
            return forwardError;
        }

        public Double getCenteredApprox() {
            return centeredApprox;
        }

        public Double getCenteredError() {
            return centeredError;
        }

        public Double getFivePointError() {
            return fivePointError;
        }
    }

    private final Function function;
    private final double x;
    private final double exactValue;
    private final List<StepEntry> entries;
    private final double optimalCenteredH;
    private final double minCenteredError;
    private final Double richardsonReferenceApprox;
    private final Double richardsonReferenceError;

    public ErrorAnalysisReport(Function function, double x, 
            double exactValue,List<StepEntry> entries, double optimalCenteredH, 
            double minCenteredError, Double richardsonReferenceApprox,
            Double richardsonReferenceError) {
        this.function = function;
        this.x = x;
        this.exactValue = exactValue;
        this.entries = Collections.unmodifiableList(entries);
        this.optimalCenteredH = optimalCenteredH;
        this.minCenteredError = minCenteredError;
        this.richardsonReferenceApprox = richardsonReferenceApprox;
        this.richardsonReferenceError = richardsonReferenceError;
    }

    public Function getFunction() {
        return function;
    }

    public double getX() {
        return x;
    }

    public double getExactValue() {
        return exactValue;
    }

    public List<StepEntry> getEntries() {
        return entries;
    }

    public double getOptimalCenteredH() {
        return optimalCenteredH;
    }

    public double getMinCenteredError() {
        return minCenteredError;
    }

    public Double getRichardsonReferenceApprox() {
        return richardsonReferenceApprox;
    }

    public Double getRichardsonReferenceError() {
        return richardsonReferenceError;
    }
}
