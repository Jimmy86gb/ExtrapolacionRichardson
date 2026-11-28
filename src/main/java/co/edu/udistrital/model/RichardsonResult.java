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

    /*
    RichardsonResult
    - - Recibe:
    -   * `function` (`Function`): función evaluada.
    -   * `x` (`double`) e `initialH` (`double`): punto de derivación y paso inicial.
    -   * `table` (`double[][]`) y `stepSizes` (`double[]`): matriz triangular `D(i,j)` y pasos `h_i`.
    -   * `computedLevels` (`int`): cantidad efectiva de niveles calculados.
    -   * `finalApproximation` (`double`) y `estimatedError` (`double`): resultado final y error diagonal.
    -   * `exactValue`, `exactAbsoluteError` y `relativePercentageError` (`Double`): métricas analíticas (o `null`).
    -   * `forwardDifference`, `backwardDifference`, `initialCenteredDifference`, `fivePointCenteredDifference`:
    -     aproximaciones de los métodos clásicos para comparación.
    -   * `convergedByTolerance` y `roundingWarning` (`boolean`): banderas de parada y advertencia numérica.
    - - Flujo de datos:
    -   1. Almacena todos los resultados calculados en los atributos inmutables de la clase.
    */
    public RichardsonResult(Function function, double x, double initialH,
            double[][] table, double[] stepSizes, int computedLevels,
            double finalApproximation, double estimatedError, Double exactValue,
            Double exactAbsoluteError, Double relativePercentageError,
            Double forwardDifference, Double backwardDifference,
            double initialCenteredDifference,
            Double fivePointCenteredDifference, boolean convergedByTolerance,
            boolean roundingWarning) {
        // Paso 1: Asignar todos los datos y métricas generadas por el motor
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

    /*
    getFunction
    - - Entrega / Devuelve: El objeto `Function` sobre el cual se realizó el cálculo.
    - - Flujo de datos:
    -   1. Devuelve `function`.
    */
    public Function getFunction() {
        // Paso 1: Retornar función evaluada
        return function;
    }

    /*
    getX
    - - Entrega / Devuelve: Un `double` con el punto `x` donde se calculó la derivada.
    - - Flujo de datos:
    -   1. Devuelve `x`.
    */
    public double getX() {
        // Paso 1: Retornar punto x
        return x;
    }

    /*
    getInitialH
    - - Entrega / Devuelve: Un `double` con el tamaño de paso inicial `h`.
    - - Flujo de datos:
    -   1. Devuelve `initialH`.
    */
    public double getInitialH() {
        // Paso 1: Retornar paso inicial h
        return initialH;
    }

    /*
    getTable
    - - Entrega / Devuelve: La matriz `double[][]` con los valores de la tabla triangular `D(i,j)`.
    - - Flujo de datos:
    -   1. Devuelve `table`.
    */
    public double[][] getTable() {
        // Paso 1: Retornar matriz de extrapolación
        return table;
    }

    /*
    getStepSizes
    - - Entrega / Devuelve: Un arreglo `double[]` con los pasos `h_i` de cada fila.
    - - Flujo de datos:
    -   1. Devuelve `stepSizes`.
    */
    public double[] getStepSizes() {
        // Paso 1: Retornar vector de pasos h_i
        return stepSizes;
    }

    /*
    getComputedLevels
    - - Entrega / Devuelve: Un `int` con la cantidad de niveles calculados antes de terminar.
    - - Flujo de datos:
    -   1. Devuelve `computedLevels`.
    */
    public int getComputedLevels() {
        // Paso 1: Retornar número de niveles calculados
        return computedLevels;
    }

    /*
    getFinalApproximation
    - - Entrega / Devuelve: Un `double` con el último elemento diagonal `D(n,n)`.
    - - Flujo de datos:
    -   1. Devuelve `finalApproximation`.
    */
    public double getFinalApproximation() {
        // Paso 1: Retornar mejor aproximación obtenida
        return finalApproximation;
    }

    /*
    getEstimatedError
    - - Entrega / Devuelve: Un `double` con `|D(n,n) - D(n-1,n-1)|` (o `NaN` si solo hubo 1 nivel).
    - - Flujo de datos:
    -   1. Devuelve `estimatedError`.
    */
    public double getEstimatedError() {
        // Paso 1: Retornar error estimado entre diagonales
        return estimatedError;
    }

    /*
    getExactValue
    - - Entrega / Devuelve: Un `Double` con el valor analítico `f'(x)`, o `null` si no existe.
    - - Flujo de datos:
    -   1. Devuelve `exactValue`.
    */
    public Double getExactValue() {
        // Paso 1: Retornar valor exacto
        return exactValue;
    }

    /*
    getExactAbsoluteError
    - - Entrega / Devuelve: Un `Double` con `|f'(x) - D(n,n)|`, o `null` si no hay derivada exacta.
    - - Flujo de datos:
    -   1. Devuelve `exactAbsoluteError`.
    */
    public Double getExactAbsoluteError() {
        // Paso 1: Retornar error absoluto real
        return exactAbsoluteError;
    }

    /*
    getRelativePercentageError
    - - Entrega / Devuelve: Un `Double` con el error relativo porcentual, o `null` si no aplica.
    - - Flujo de datos:
    -   1. Devuelve `relativePercentageError`.
    */
    public Double getRelativePercentageError() {
        // Paso 1: Retornar error relativo porcentual
        return relativePercentageError;
    }

    /*
    getForwardDifference
    - - Entrega / Devuelve: Un `Double` con la diferencia hacia adelante `O(h)` para `initialH` (o `null`).
    - - Flujo de datos:
    -   1. Devuelve `forwardDifference`.
    */
    public Double getForwardDifference() {
        // Paso 1: Retornar aproximación hacia adelante
        return forwardDifference;
    }

    /*
    getBackwardDifference
    - - Entrega / Devuelve: Un `Double` con la diferencia hacia atrás `O(h)` para `initialH` (o `null`).
    - - Flujo de datos:
    -   1. Devuelve `backwardDifference`.
    */
    public Double getBackwardDifference() {
        // Paso 1: Retornar aproximación hacia atrás
        return backwardDifference;
    }

    /*
    getInitialCenteredDifference
    - - Entrega / Devuelve: Un `double` con `D(1,1)`, la diferencia centrada inicial `O(h^2)`.
    - - Flujo de datos:
    -   1. Devuelve `initialCenteredDifference`.
    */
    public double getInitialCenteredDifference() {
        // Paso 1: Retornar diferencia centrada inicial
        return initialCenteredDifference;
    }

    /*
    getFivePointCenteredDifference
    - - Entrega / Devuelve: Un `Double` con la diferencia centrada de 5 puntos `O(h^4)` (o `null`).
    - - Flujo de datos:
    -   1. Devuelve `fivePointCenteredDifference`.
    */
    public Double getFivePointCenteredDifference() {
        // Paso 1: Retornar aproximación centrada de 5 puntos
        return fivePointCenteredDifference;
    }

    /*
    isConvergedByTolerance
    - - Entrega / Devuelve: Un `boolean` que indica si el método se detuvo al cumplir la tolerancia.
    - - Flujo de datos:
    -   1. Devuelve `convergedByTolerance`.
    */
    public boolean isConvergedByTolerance() {
        // Paso 1: Retornar indicador de convergencia por tolerancia
        return convergedByTolerance;
    }

    /*
    isRoundingWarning
    - - Entrega / Devuelve: Un `boolean` que indica si se detectó posible error por redondeo en coma flotante.
    - - Flujo de datos:
    -   1. Devuelve `roundingWarning`.
    */
    public boolean isRoundingWarning() {
        // Paso 1: Retornar indicador de advertencia por redondeo
        return roundingWarning;
    }
}