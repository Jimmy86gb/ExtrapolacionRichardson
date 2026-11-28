package co.edu.udistrital.model;

import java.util.ArrayList;
import java.util.List;

public class RichardsonExtrapolation {

    public static final int MAX_ALLOWED_LEVELS = 15;

    public RichardsonResult compute(Function function, double x, 
            double initialH, int maxLevels, double tolerance) {
        if (initialH <= 0.0) {
            throw new IllegalArgumentException("El paso inicial h debe ser "
                    + "mayor que cero.");
        }
        if (maxLevels < 1 || maxLevels > MAX_ALLOWED_LEVELS) {
            throw new IllegalArgumentException("El numero de niveles debe "
                    + "estar entre 1 y " + MAX_ALLOWED_LEVELS + ".");
        }
        if (tolerance < 0.0) {
            throw new IllegalArgumentException("La tolerancia no puede "
                    + "ser negativa.");
        }

        double[][] table = new double[maxLevels][maxLevels];
        double[] stepSizes = new double[maxLevels];

        Double forwardDifference = safeForwardDifference(function, x, initialH);
        Double backwardDifference = 
                safeBackwardDifference(function, x, initialH);
        Double fivePointCenteredDifference = 
                safeFivePointCenteredDifference(function, x, initialH);

        int computedLevels = 0;
        double estimatedError = Double.NaN;
        double previousError = Double.POSITIVE_INFINITY;
        boolean convergedByTolerance = false;
        boolean roundingWarning = false;

        for (int i = 0; i < maxLevels; i++) {
            double hi = initialH / Math.pow(2.0, i);
            stepSizes[i] = hi;

            if (hi < 1e-12) {
                roundingWarning = true;
            }

            double fPlus = function.evaluate(x + hi);
            double fMinus = function.evaluate(x - hi);
            table[i][0] = (fPlus - fMinus) / (2.0 * hi);

            for (int j = 1; j <= i; j++) {
                double factor = Math.pow(4.0, j) - 1.0;
                table[i][j] = table[i][j - 1] + (table[i][j - 1] -
                        table[i - 1][j - 1]) / factor;
            }

            computedLevels = i + 1;

            if (i > 0) {
                estimatedError = Math.abs(table[i][i] - table[i - 1][i - 1]);
                if (estimatedError > previousError * 10.0 && 
                        previousError < 1e-9) {
                    roundingWarning = true;
                }
                previousError = estimatedError;

                if (tolerance > 0.0 && estimatedError <= tolerance) {
                    convergedByTolerance = true;
                    break;
                }
            }
        }

        int lastIndex = computedLevels - 1;
        double finalApproximation = table[lastIndex][lastIndex];
        double initialCenteredDifference = table[0][0];

        Double exactValue = null;
        Double exactAbsoluteError = null;
        Double relativePercentageError = null;

        if (function.hasExactDerivative()) {
            exactValue = function.evaluateExactDerivative(x);
            exactAbsoluteError = Math.abs(exactValue - finalApproximation);
            if (Math.abs(exactValue) > 1e-15) {
                relativePercentageError = 
                        (exactAbsoluteError / Math.abs(exactValue)) * 100.0;
            }
        }

        return new RichardsonResult(function, x, initialH, table, stepSizes, 
                computedLevels, finalApproximation, estimatedError, exactValue,
                exactAbsoluteError, relativePercentageError, forwardDifference, 
                backwardDifference, initialCenteredDifference, 
                fivePointCenteredDifference, convergedByTolerance, 
                roundingWarning
        );
    }

    public ErrorAnalysisReport analyzeTruncationVsRounding(Function function, 
            double x) {
        if (!function.hasExactDerivative()) {
            throw new IllegalArgumentException("El analisis requiere una "
                    + "funcion con derivada exacta registrada.");
        }

        double exactValue = function.evaluateExactDerivative(x);
        List<ErrorAnalysisReport.StepEntry> entries = new ArrayList<>();

        double optimalCenteredH = Double.NaN;
        double minCenteredError = Double.POSITIVE_INFINITY;

        for (int exp = 1; exp <= 14; exp++) {
            double h = Math.pow(10.0, -exp);

            Double forwardApprox = safeForwardDifference(function, x, h);
            Double centeredApprox = safeCenteredDifference(function, x, h);
            Double fivePointApprox = safeFivePointCenteredDifference(function,
                    x, h);

            Double forwardError = (forwardApprox != null) ? 
                    Math.abs(exactValue - forwardApprox) : null;
            Double centeredError = (centeredApprox != null) ? 
                    Math.abs(exactValue - centeredApprox) : null;
            Double fivePointError = (fivePointApprox != null) ? 
                    Math.abs(exactValue - fivePointApprox) : null;

            if (centeredError != null && centeredError < minCenteredError) {
                minCenteredError = centeredError;
                optimalCenteredH = h;
            }

            entries.add(new ErrorAnalysisReport.StepEntry(
                    h, forwardError, centeredApprox, centeredError, 
                    fivePointError
            ));
        }

        Double richardsonRefApprox = null;
        Double richardsonRefError = null;
        try {
            RichardsonResult ref = compute(function, x, 0.1, 4, 0.0);
            richardsonRefApprox = ref.getFinalApproximation();
            richardsonRefError = ref.getExactAbsoluteError();
        } catch (ArithmeticException ignored) {
        }

        return new ErrorAnalysisReport(
                function, x, exactValue, entries, optimalCenteredH,
                minCenteredError, richardsonRefApprox, richardsonRefError
        );
    }

    private Double safeForwardDifference(Function function, double x, 
            double h) {
        try {
            return (function.evaluate(x + h) - function.evaluate(x)) / h;
        } catch (ArithmeticException e) {
            return null;
        }
    }

    private Double safeBackwardDifference(Function function, double x, 
            double h) {
        try {
            return (function.evaluate(x) - function.evaluate(x - h)) / h;
        } catch (ArithmeticException e) {
            return null;
        }
    }

    private Double safeCenteredDifference(Function function, double x, 
            double h) {
        try {
            return (function.evaluate(x + h) - function.evaluate(x - h)) / 
                    (2.0 * h);
        } catch (ArithmeticException e) {
            return null;
        }
    }

    private Double safeFivePointCenteredDifference(Function function, double x,
            double h) {
        try {
            double term1 = -function.evaluate(x + 2.0 * h);
            double term2 = 8.0 * function.evaluate(x + h);
            double term3 = -8.0 * function.evaluate(x - h);
            double term4 = function.evaluate(x - 2.0 * h);
            return (term1 + term2 + term3 + term4) / (12.0 * h);
        } catch (ArithmeticException e) {
            return null;
        }
    }
}