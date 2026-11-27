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

    public FunctionRepository() {
        this.examples = new ArrayList<>();
        loadExamples();
    }

    private void loadExamples() {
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

    public List<Function> getExamples() {
        return Collections.unmodifiableList(examples);
    }

    public Function getByIndex(int index) {
        if (index < 0 || index >= examples.size()) {
            throw new IndexOutOfBoundsException("Indice de ejemplo fuera "
                    + "de rango.");
        }
        return examples.get(index);
    }
}
