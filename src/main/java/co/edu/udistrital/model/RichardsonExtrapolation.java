package co.edu.udistrital.model;

import java.util.ArrayList;
import java.util.List;

public class RichardsonExtrapolation {

    public static final int MAX_ALLOWED_LEVELS = 15;

    /*
    compute
    - - Recibe:
    -   * `function` (`Function`): función matemática `f(x)` a derivar numéricamente.
    -   * `x` (`double`): punto donde se aproxima `f'(x)`.
    -   * `initialH` (`double`): tamaño de paso inicial `h` (estrictamente positivo).
    -   * `maxLevels` (`int`): número máximo de filas/niveles `n` de la tabla de Richardson.
    -   * `tolerance` (`double`): criterio de parada anticipada (`0.0` para desactivarlo).
    - - Entrega / Devuelve: Un objeto `RichardsonResult` con la tabla triangular `D(i,j)`,
    -   los pasos `h_i`, la aproximación final, los errores estimado y exacto, la comparativa
    -   con otras fórmulas de derivación y las banderas de convergencia y redondeo.
    - - Flujo de datos:
    -   1. Valida que `initialH > 0`, `1 <= maxLevels <= MAX_ALLOWED_LEVELS` y `tolerance >= 0`.
    -   2. Inicializa la matriz `table`, el vector `stepSizes` y calcula las fórmulas de referencia
    -      (adelante `O(h)`, atrás `O(h)` y centrada de 5 puntos `O(h^4)`) con el paso `initialH`.
    -   3. Recorre cada nivel `i`: calcula `hi = initialH / 2^i`, llena la primera columna `table[i][0]`
    -      con diferencias centradas `O(h^2)` y aplica la recurrencia de Richardson para `j = 1..i`.
    -   4. A partir del segundo nivel (`i > 0`), calcula el error estimado entre diagonales consecutivas,
    -      detecta posible ruido por redondeo y detiene el ciclo si se cumple la tolerancia.
    -   5. Toma la esquina inferior derecha como aproximación final; si existe derivada analítica,
    -      calcula valor exacto, error absoluto y error relativo porcentual.
    -   6. Empaqueta y devuelve el `RichardsonResult`.
    */
    public RichardsonResult compute(Function function, double x,
            double initialH, int maxLevels, double tolerance) {
        // Paso 1: Validar parámetros de entrada del método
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

        // Paso 2: Reservar estructuras y calcular aproximaciones clásicas de comparación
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

        // Paso 3: Construir la tabla triangular de Richardson fila por fila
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

            // Paso 4: Estimar error diagonal, vigilar redondeo y verificar tolerancia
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

        // Paso 5: Extraer mejor aproximación y calcular errores frente al valor exacto si existe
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

        // Paso 6: Construir y retornar el objeto de resultado completo
        return new RichardsonResult(function, x, initialH, table, stepSizes,
                computedLevels, finalApproximation, estimatedError, exactValue,
                exactAbsoluteError, relativePercentageError, forwardDifference,
                backwardDifference, initialCenteredDifference,
                fivePointCenteredDifference, convergedByTolerance,
                roundingWarning
        );
    }

    /*
    analyzeTruncationVsRounding
    - - Recibe:
    -   * `function` (`Function`): función con derivada analítica registrada.
    -   * `x` (`double`): punto en el cual se evaluará el comportamiento del error.
    - - Entrega / Devuelve: Un `ErrorAnalysisReport` con los errores para pasos `h` desde
    -   `1e-1` hasta `1e-14`, el paso óptimo de la fórmula centrada `O(h^2)` y una referencia
    -   calculada con Richardson `D(4,4)` usando `h = 0.1`.
    - - Flujo de datos:
    -   1. Verifica que la función tenga derivada exacta y evalúa `exactValue = f'(x)`.
    -   2. Recorre potencias `10^-1` a `10^-14`, calcula aproximaciones y errores absolutos
    -      para adelante `O(h)`, centrada `O(h^2)` y 5 puntos `O(h^4)`, registrando cada fila.
    -   3. Identifica el paso `optimalCenteredH` donde se obtiene el menor error en centrada `O(h^2)`.
    -   4. Calcula una referencia de Richardson `D(4,4)` con `h = 0.1` para contraste.
    -   5. Devuelve el `ErrorAnalysisReport` con toda la información recopilada.
    */
    public ErrorAnalysisReport analyzeTruncationVsRounding(Function function,
            double x) {
        // Paso 1: Validar derivada exacta y obtener valor analítico de referencia
        if (!function.hasExactDerivative()) {
            throw new IllegalArgumentException("El analisis requiere una "
                    + "funcion con derivada exacta registrada.");
        }

        double exactValue = function.evaluateExactDerivative(x);
        List<ErrorAnalysisReport.StepEntry> entries = new ArrayList<>();

        double optimalCenteredH = Double.NaN;
        double minCenteredError = Double.POSITIVE_INFINITY;

        // Paso 2 y 3: Barrer h de 1e-1 a 1e-14, medir errores y detectar el h óptimo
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

        // Paso 4: Calcular punto de referencia usando Richardson D(4,4) con h = 0.1
        Double richardsonRefApprox = null;
        Double richardsonRefError = null;
        try {
            RichardsonResult ref = compute(function, x, 0.1, 4, 0.0);
            richardsonRefApprox = ref.getFinalApproximation();
            richardsonRefError = ref.getExactAbsoluteError();
        } catch (ArithmeticException ignored) {
        }

        // Paso 5: Retornar reporte completo del análisis de error
        return new ErrorAnalysisReport(
                function, x, exactValue, entries, optimalCenteredH,
                minCenteredError, richardsonRefApprox, richardsonRefError
        );
    }

    /*
    safeForwardDifference
    - - Recibe:
    -   * `function` (`Function`): función a derivar.
    -   * `x` (`double`): punto de evaluación.
    -   * `h` (`double`): tamaño de paso.
    - - Entrega / Devuelve: Un `Double` con la aproximación por diferencia hacia adelante `O(h)`,
    -   o `null` si algún punto queda fuera del dominio.
    - - Flujo de datos:
    -   1. Evalúa `(f(x + h) - f(x)) / h` dentro de un bloque `try`.
    -   2. Si ocurre `ArithmeticException`, devuelve `null`.
    */
    private Double safeForwardDifference(Function function, double x,
            double h) {
        // Paso 1 y 2: Calcular diferencia hacia adelante o retornar null si sale de dominio
        try {
            return (function.evaluate(x + h) - function.evaluate(x)) / h;
        } catch (ArithmeticException e) {
            return null;
        }
    }

    /*
    safeBackwardDifference
    - - Recibe:
    -   * `function` (`Function`): función a derivar.
    -   * `x` (`double`): punto de evaluación.
    -   * `h` (`double`): tamaño de paso.
    - - Entrega / Devuelve: Un `Double` con la aproximación por diferencia hacia atrás `O(h)`,
    -   o `null` si algún punto queda fuera del dominio.
    - - Flujo de datos:
    -   1. Evalúa `(f(x) - f(x - h)) / h` dentro de un bloque `try`.
    -   2. Si ocurre `ArithmeticException`, devuelve `null`.
    */
    private Double safeBackwardDifference(Function function, double x,
            double h) {
        // Paso 1 y 2: Calcular diferencia hacia atrás o retornar null si sale de dominio
        try {
            return (function.evaluate(x) - function.evaluate(x - h)) / h;
        } catch (ArithmeticException e) {
            return null;
        }
    }

    /*
    safeCenteredDifference
    - - Recibe:
    -   * `function` (`Function`): función a derivar.
    -   * `x` (`double`): punto de evaluación.
    -   * `h` (`double`): tamaño de paso.
    - - Entrega / Devuelve: Un `Double` con la aproximación por diferencia centrada `O(h^2)`,
    -   o `null` si algún punto queda fuera del dominio.
    - - Flujo de datos:
    -   1. Evalúa `(f(x + h) - f(x - h)) / (2 * h)` dentro de un bloque `try`.
    -   2. Si ocurre `ArithmeticException`, devuelve `null`.
    */
    private Double safeCenteredDifference(Function function, double x,
            double h) {
        // Paso 1 y 2: Calcular diferencia centrada de 2 puntos o retornar null si falla
        try {
            return (function.evaluate(x + h) - function.evaluate(x - h)) /
                    (2.0 * h);
        } catch (ArithmeticException e) {
            return null;
        }
    }

    /*
    safeFivePointCenteredDifference
    - - Recibe:
    -   * `function` (`Function`): función a derivar.
    -   * `x` (`double`): punto de evaluación.
    -   * `h` (`double`): tamaño de paso.
    - - Entrega / Devuelve: Un `Double` con la aproximación centrada de 5 puntos `O(h^4)`,
    -   o `null` si alguno de los puntos `x +- h` o `x +- 2h` queda fuera del dominio.
    - - Flujo de datos:
    -   1. Calcula los cuatro términos ponderados `-f(x+2h) + 8f(x+h) - 8f(x-h) + f(x-2h)` y divide entre `12*h`.
    -   2. Si ocurre `ArithmeticException`, devuelve `null`.
    */
    private Double safeFivePointCenteredDifference(Function function, double x,
            double h) {
        // Paso 1 y 2: Aplicar fórmula centrada de 5 puntos O(h^4) o retornar null si falla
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