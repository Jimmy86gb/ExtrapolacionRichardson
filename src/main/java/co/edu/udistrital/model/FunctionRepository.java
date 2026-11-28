package co.edu.udistrital.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author Jimmy86gb
 */
public class FunctionRepository {

    private final List<Function> examples;

    /*
    FunctionRepository
    - - Flujo de datos:
    -   1. Inicializa la lista interna `examples`.
    -   2. Llama a `loadExamples()` para poblar el catálogo con las funciones predefinidas.
    */
    public FunctionRepository() {
        // Paso 1: Crear lista vacía de ejemplos
        this.examples = new ArrayList<>();
        // Paso 2: Cargar funciones precargadas
        loadExamples();
    }

    /*
    loadExamples
    - - Flujo de datos:
    -   1. Registra en `examples` seis funciones de prueba (exponencial, seno, logaritmo natural,
    -      polinomio de grado 4, coseno compuesto y oscilación amortiguada), cada una con su
    -      derivada exacta y sus valores sugeridos de `x` y `h`.
    */
    private void loadExamples() {
        // Paso 1: Añadir catálogo de funciones de ejemplo con sus derivadas exactas
        examples.add(new Function(
                "Exponencial natural (ejemplo del documento)",
                "f(x) = e^x",
                Math::exp,
                Math::exp,
                1.0,
                0.5
        ));
        examples.add(new Function(
                "Trigonometrica seno",
                "f(x) = sin(x)",
                Math::sin,
                Math::cos,
                Math.PI / 4.0,
                0.5
        ));
        examples.add(new Function(
                "Logaritmo natural",
                "f(x) = ln(x)",
                Math::log,
                x -> 1.0 / x,
                2.0,
                0.4
        ));
        examples.add(new Function(
                "Polinomio de cuarto grado",
                "f(x) = x^4 - 3*x^2 + 2*x - 5",
                x -> Math.pow(x, 4) - 3 * Math.pow(x, 2) + 2 * x - 5,
                x -> 4 * Math.pow(x, 3) - 6 * x + 2,
                1.5,
                0.5
        ));
        examples.add(new Function(
                "Coseno compuesto",
                "f(x) = cos(x^2)",
                x -> Math.cos(x * x),
                x -> -2.0 * x * Math.sin(x * x),
                1.0,
                0.25
        ));
        examples.add(new Function(
                "Oscilacion amortiguada",
                "f(x) = e^(-x) * sin(2*x)",
                x -> Math.exp(-x) * Math.sin(2.0 * x),
                x -> Math.exp(-x) * (2.0 * Math.cos(2.0 * x) -
                        Math.sin(2.0 * x)),
                0.5,
                0.4
        ));
    }

    /*
    getExamples
    - - Entrega / Devuelve: Una lista inmodificable (`List<Function>`) con todos los ejemplos precargados.
    - - Flujo de datos:
    -   1. Envuelve `examples` con `Collections.unmodifiableList` para evitar modificaciones externas y la devuelve.
    */
    public List<Function> getExamples() {
        // Paso 1: Retornar vista de solo lectura del catálogo de funciones
        return Collections.unmodifiableList(examples);
    }

    /*
    getByIndex
    - - Recibe:
    -   * `index` (`int`): posición en base cero de la función dentro de `examples`.
    - - Entrega / Devuelve: El objeto `Function` ubicado en la posición `index`.
    - - Flujo de datos:
    -   1. Valida que `index` esté dentro de `[0, examples.size() - 1]`; si no, lanza `IndexOutOfBoundsException`.
    -   2. Devuelve el elemento correspondiente de `examples`.
    */
    public Function getByIndex(int index) {
        // Paso 1: Validar límites del índice solicitado
        if (index < 0 || index >= examples.size()) {
            throw new IndexOutOfBoundsException("Indice de ejemplo fuera "
                    + "de rango.");
        }
        // Paso 2: Devolver la función en la posición indicada
        return examples.get(index);
    }
}