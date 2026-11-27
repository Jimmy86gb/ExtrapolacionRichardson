/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.udistrital.model;

/**
 *
 * @author Jimmy86gb
 */
public class RichardsonExtrapolation {

    public static final int MAX_ALLOWED_LEVELS = 15;

    public RichardsonResult compute(Function function, double x, double initialH,
                                    int maxLevels, double tolerance) {
        if (initialH <= 0.0) {
            throw new IllegalArgumentException("El paso inicial h debe ser mayor que cero.");
        }
        if (maxLevels < 1 || maxLevels > MAX_ALLOWED_LEVELS) {
            throw new IllegalArgumentException("El numero de niveles debe estar entre 1 y " + MAX_ALLOWED_LEVELS + ".");
        }
        if (tolerance < 0.0) {
            throw new IllegalArgumentException("La tolerancia no puede ser negativa.");
        }

        double[][] table = new double[maxLevels][maxLevels];
        double[] stepSizes = new double[maxLevels];

        double forwardDifference = (function.evaluate(x + initialH) - function.evaluate(x)) / initialH;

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
                table[i][j] = table[i][j - 1] + (table[i][j - 1] - table[i - 1][j - 1]) / factor;
            }

            computedLevels = i + 1;

            if (i > 0) {
                estimatedError = Math.abs(table[i][i] - table[i - 1][i - 1]);
                if (estimatedError > previousError * 10.0 && previousError < 1e-9) {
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
                relativePercentageError = (exactAbsoluteError / Math.abs(exactValue)) * 100.0;
            }
        }

        return new RichardsonResult(
                function, x, initialH, table, stepSizes, computedLevels,
                finalApproximation, estimatedError, exactValue,
                exactAbsoluteError, relativePercentageError,
                forwardDifference, initialCenteredDifference,
                convergedByTolerance, roundingWarning
        );
    }
}
