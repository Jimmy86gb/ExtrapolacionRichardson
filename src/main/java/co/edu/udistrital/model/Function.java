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

    /*
    Function
    - - Recibe:
    -   * `name` (`String`): nombre descriptivo de la función.
    -   * `expression` (`String`): representación textual de `f(x)`.
    -   * `function` (`DoubleUnaryOperator`): expresión ejecutable que evalúa `f(x)`.
    -   * `exactDerivative` (`DoubleUnaryOperator`): derivada analítica exacta (o `null` si no se conoce).
    -   * `suggestedX` (`double`): punto `x` recomendado para pruebas.
    -   * `suggestedH` (`double`): tamaño de paso `h` recomendado para pruebas.
    - - Flujo de datos:
    -   1. Inicializa todos los atributos inmutables de la función.
    */
    public Function(String name, String expression,
            DoubleUnaryOperator function, DoubleUnaryOperator exactDerivative,
            double suggestedX, double suggestedH) {
        // Paso 1: Asignar metadatos, operadores evaluables y valores sugeridos
        this.name = name;
        this.expression = expression;
        this.function = function;
        this.exactDerivative = exactDerivative;
        this.suggestedX = suggestedX;
        this.suggestedH = suggestedH;
    }

    /*
    Function (constructor simplificado)
    - - Recibe:
    -   * `expression` (`String`): expresión escrita por el usuario.
    -   * `function` (`DoubleUnaryOperator`): función compilada para evaluar `f(x)`.
    - - Flujo de datos:
    -   1. Delega al constructor principal usando nombre genérico, sin derivada exacta (`null`)
    -      y con valores sugeridos por defecto (`x = 1.0`, `h = 0.5`).
    */
    public Function(String expression, DoubleUnaryOperator function) {
        // Paso 1: Invocar constructor completo con valores predeterminados
        this("Funcion personalizada", expression, function, null, 1.0, 0.5);
    }

    /*
    evaluate
    - - Recibe:
    -   * `x` (`double`): punto del dominio donde se desea evaluar `f(x)`.
    - - Entrega / Devuelve: Un `double` con el resultado finito de evaluar `f(x)`.
    - - Flujo de datos:
    -   1. Evalúa `function.applyAsDouble(x)`.
    -   2. Verifica que el resultado sea finito (`!Double.isFinite`); si es `NaN` o infinito,
    -      lanza `ArithmeticException`.
    -   3. Devuelve el valor calculado.
    */
    public double evaluate(double x) {
        // Paso 1: Evaluar la función en el punto x
        double value = function.applyAsDouble(x);
        // Paso 2: Validar que el resultado sea un número real finito
        if (!Double.isFinite(value)) {
            throw new ArithmeticException("La funcion no esta definida o "
                    + "diverge en x = " + x);
        }
        // Paso 3: Retornar valor válido
        return value;
    }

    /*
    hasExactDerivative
    - - Entrega / Devuelve: Un `boolean` (`true` si existe derivada analítica registrada, `false` si es `null`).
    - - Flujo de datos:
    -   1. Comprueba si `exactDerivative` es distinto de `null` y devuelve el resultado.
    */
    public boolean hasExactDerivative() {
        // Paso 1: Verificar disponibilidad de la derivada analítica
        return exactDerivative != null;
    }

    /*
    evaluateExactDerivative
    - - Recibe:
    -   * `x` (`double`): punto en el cual se evaluará la derivada exacta `f'(x)`.
    - - Entrega / Devuelve: Un `double` con el valor analítico exacto de `f'(x)`.
    - - Flujo de datos:
    -   1. Verifica si `exactDerivative` es `null`; de serlo, lanza `UnsupportedOperationException`.
    -   2. Evalúa y devuelve `exactDerivative.applyAsDouble(x)`.
    */
    public double evaluateExactDerivative(double x) {
        // Paso 1: Comprobar que la derivada exacta exista
        if (exactDerivative == null) {
            throw new UnsupportedOperationException("Esta funcion no tiene "
                    + "derivada analitica registrada.");
        }
        // Paso 2: Evaluar y retornar f'(x)
        return exactDerivative.applyAsDouble(x);
    }

    /*
    getName
    - - Entrega / Devuelve: Un `String` con el nombre descriptivo de la función.
    - - Flujo de datos:
    -   1. Devuelve el atributo `name`.
    */
    public String getName() {
        // Paso 1: Retornar nombre de la función
        return name;
    }

    /*
    getExpression
    - - Entrega / Devuelve: Un `String` con la fórmula en texto de la función.
    - - Flujo de datos:
    -   1. Devuelve el atributo `expression`.
    */
    public String getExpression() {
        // Paso 1: Retornar expresión textual
        return expression;
    }

    /*
    getSuggestedX
    - - Entrega / Devuelve: Un `double` con el punto `x` sugerido para el ejemplo.
    - - Flujo de datos:
    -   1. Devuelve el atributo `suggestedX`.
    */
    public double getSuggestedX() {
        // Paso 1: Retornar valor sugerido de x
        return suggestedX;
    }

    /*
    getSuggestedH
    - - Entrega / Devuelve: Un `double` con el tamaño de paso `h` sugerido para el ejemplo.
    - - Flujo de datos:
    -   1. Devuelve el atributo `suggestedH`.
    */
    public double getSuggestedH() {
        // Paso 1: Retornar valor sugerido de h
        return suggestedH;
    }
}