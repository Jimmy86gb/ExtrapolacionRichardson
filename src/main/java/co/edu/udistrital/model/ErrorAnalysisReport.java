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

        /*
        StepEntry
        - - Recibe:
        -   * `stepH` (`double`): tamaño de paso `h` evaluado en esta fila.
        -   * `forwardError` (`Double`): error absoluto de la diferencia hacia adelante `O(h)`.
        -   * `centeredApprox` (`Double`): valor aproximado por diferencia centrada `O(h^2)`.
        -   * `centeredError` (`Double`): error absoluto de la diferencia centrada `O(h^2)`.
        -   * `fivePointError` (`Double`): error absoluto de la fórmula centrada de 5 puntos `O(h^4)`.
        - - Flujo de datos:
        -   1. Asigna los valores medidos para este paso `h` a los atributos inmutables de la fila.
        */
        public StepEntry(double stepH, Double forwardError,
                Double centeredApprox, Double centeredError,
                Double fivePointError) {
            // Paso 1: Guardar métricas de error para el paso h actual
            this.stepH = stepH;
            this.forwardError = forwardError;
            this.centeredApprox = centeredApprox;
            this.centeredError = centeredError;
            this.fivePointError = fivePointError;
        }

        /*
        getStepH
        - - Entrega / Devuelve: Un `double` con el tamaño de paso `h` de esta entrada.
        - - Flujo de datos:
        -   1. Devuelve `stepH`.
        */
        public double getStepH() {
            // Paso 1: Retornar paso h
            return stepH;
        }

        /*
        getForwardError
        - - Entrega / Devuelve: Un `Double` con el error absoluto hacia adelante `O(h)` (o `null`).
        - - Flujo de datos:
        -   1. Devuelve `forwardError`.
        */
        public Double getForwardError() {
            // Paso 1: Retornar error de diferencia hacia adelante
            return forwardError;
        }

        /*
        getCenteredApprox
        - - Entrega / Devuelve: Un `Double` con la aproximación centrada `O(h^2)` (o `null`).
        - - Flujo de datos:
        -   1. Devuelve `centeredApprox`.
        */
        public Double getCenteredApprox() {
            // Paso 1: Retornar aproximación centrada
            return centeredApprox;
        }

        /*
        getCenteredError
        - - Entrega / Devuelve: Un `Double` con el error absoluto de la centrada `O(h^2)` (o `null`).
        - - Flujo de datos:
        -   1. Devuelve `centeredError`.
        */
        public Double getCenteredError() {
            // Paso 1: Retornar error de diferencia centrada
            return centeredError;
        }

        /*
        getFivePointError
        - - Entrega / Devuelve: Un `Double` con el error absoluto de la centrada de 5 puntos `O(h^4)` (o `null`).
        - - Flujo de datos:
        -   1. Devuelve `fivePointError`.
        */
        public Double getFivePointError() {
            // Paso 1: Retornar error de fórmula de 5 puntos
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

    /*
    ErrorAnalysisReport
    - - Recibe:
    -   * `function` (`Function`): función analizada.
    -   * `x` (`double`): punto de evaluación.
    -   * `exactValue` (`double`): valor analítico exacto `f'(x)`.
    -   * `entries` (`List<StepEntry>`): lista de mediciones de error desde `h = 1e-1` hasta `1e-14`.
    -   * `optimalCenteredH` (`double`): paso `h` que minimizó el error en `O(h^2)`.
    -   * `minCenteredError` (`double`): menor error absoluto alcanzado por `O(h^2)`.
    -   * `richardsonReferenceApprox` (`Double`): aproximación de contraste con Richardson `D(4,4)` (`h = 0.1`).
    -   * `richardsonReferenceError` (`Double`): error absoluto de la referencia de Richardson.
    - - Flujo de datos:
    -   1. Almacena los datos del reporte protegiendo `entries` como lista inmodificable.
    */
    public ErrorAnalysisReport(Function function, double x,
            double exactValue, List<StepEntry> entries, double optimalCenteredH,
            double minCenteredError, Double richardsonReferenceApprox,
            Double richardsonReferenceError) {
        // Paso 1: Asignar atributos del reporte y envolver la lista en modo solo lectura
        this.function = function;
        this.x = x;
        this.exactValue = exactValue;
        this.entries = Collections.unmodifiableList(entries);
        this.optimalCenteredH = optimalCenteredH;
        this.minCenteredError = minCenteredError;
        this.richardsonReferenceApprox = richardsonReferenceApprox;
        this.richardsonReferenceError = richardsonReferenceError;
    }

    /*
    getFunction
    - - Entrega / Devuelve: El objeto `Function` analizado.
    - - Flujo de datos:
    -   1. Devuelve `function`.
    */
    public Function getFunction() {
        // Paso 1: Retornar función analizada
        return function;
    }

    /*
    getX
    - - Entrega / Devuelve: Un `double` con el punto `x` evaluado.
    - - Flujo de datos:
    -   1. Devuelve `x`.
    */
    public double getX() {
        // Paso 1: Retornar punto x
        return x;
    }

    /*
    getExactValue
    - - Entrega / Devuelve: Un `double` con la derivada analítica exacta `f'(x)`.
    - - Flujo de datos:
    -   1. Devuelve `exactValue`.
    */
    public double getExactValue() {
        // Paso 1: Retornar valor exacto de f'(x)
        return exactValue;
    }

    /*
    getEntries
    - - Entrega / Devuelve: Una lista inmodificable (`List<StepEntry>`) con las filas del análisis.
    - - Flujo de datos:
    -   1. Devuelve `entries`.
    */
    public List<StepEntry> getEntries() {
        // Paso 1: Retornar lista de mediciones por paso h
        return entries;
    }

    /*
    getOptimalCenteredH
    - - Entrega / Devuelve: Un `double` con el paso `h` óptimo de la diferencia centrada `O(h^2)`.
    - - Flujo de datos:
    -   1. Devuelve `optimalCenteredH`.
    */
    public double getOptimalCenteredH() {
        // Paso 1: Retornar paso h óptimo
        return optimalCenteredH;
    }

    /*
    getMinCenteredError
    - - Entrega / Devuelve: Un `double` con el menor error logrado por la centrada `O(h^2)`.
    - - Flujo de datos:
    -   1. Devuelve `minCenteredError`.
    */
    public double getMinCenteredError() {
        // Paso 1: Retornar error mínimo de la fórmula centrada
        return minCenteredError;
    }

    /*
    getRichardsonReferenceApprox
    - - Entrega / Devuelve: Un `Double` con la aproximación de referencia de Richardson `D(4,4)` (o `null`).
    - - Flujo de datos:
    -   1. Devuelve `richardsonReferenceApprox`.
    */
    public Double getRichardsonReferenceApprox() {
        // Paso 1: Retornar aproximación de referencia de Richardson
        return richardsonReferenceApprox;
    }

    /*
    getRichardsonReferenceError
    - - Entrega / Devuelve: Un `Double` con el error absoluto de la referencia de Richardson (o `null`).
    - - Flujo de datos:
    -   1. Devuelve `richardsonReferenceError`.
    */
    public Double getRichardsonReferenceError() {
        // Paso 1: Retornar error absoluto de la referencia de Richardson
        return richardsonReferenceError;
    }
}