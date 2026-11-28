package co.edu.udistrital.controller;

import co.edu.udistrital.model.ErrorAnalysisReport;
import co.edu.udistrital.model.ExpressionEvaluator;
import co.edu.udistrital.model.Function;
import co.edu.udistrital.model.FunctionRepository;
import co.edu.udistrital.model.RichardsonExtrapolation;
import co.edu.udistrital.model.RichardsonResult;
import co.edu.udistrital.view.ConsoleView;
import java.util.function.DoubleUnaryOperator;

public class RichardsonController {

    private final ConsoleView view;
    private final FunctionRepository repository;
    private final RichardsonExtrapolation engine;

    /*
    RichardsonController
    - - Recibe:
    -   * `view` (`ConsoleView`): componente encargado de la entrada y salida por consola.
    -   * `repository` (`FunctionRepository`): catálogo de funciones de ejemplo precargadas.
    -   * `engine` (`RichardsonExtrapolation`): motor que realiza los cálculos de derivación numérica.
    - - Flujo de datos:
    -   1. Asigna cada dependencia recibida a los atributos internos del controlador.
    */
    public RichardsonController(ConsoleView view, FunctionRepository repository,
                                RichardsonExtrapolation engine) {
        // Paso 1: Guardar referencias a la vista, el repositorio y el motor
        this.view = view;
        this.repository = repository;
        this.engine = engine;
    }

    /*
    start
    - - Flujo de datos:
    -   1. Inicializa la bandera `running` en `true` para mantener activo el menú principal.
    -   2. En cada iteración solicita una opción a `view.showMainMenu()`.
    -   3. Según el número elegido, redirige al flujo de ejemplo precargado, función
    -      personalizada, comparativa directa, análisis de error, guía o salida del programa.
    */
    public void start() {
        // Paso 1: Iniciar ciclo principal de ejecución
        boolean running = true;
        while (running) {
            // Paso 2: Mostrar menú y capturar la opción del usuario
            int option = view.showMainMenu();
            // Paso 3: Despachar la acción correspondiente a la opción seleccionada
            switch (option) {
                case 1:
                    runPreloadedExample(false);
                    break;
                case 2:
                    runCustomFunction();
                    break;
                case 3:
                    runPreloadedExample(true);
                    break;
                case 4:
                    runErrorAnalysis();
                    break;
                case 5:
                    view.showGuide();
                    break;
                case 6:
                    view.showMessage("Programa finalizado.");
                    running = false;
                    break;
                default:
                    view.showError("Opcion no reconocida.");
            }
        }
    }

    /*
    runPreloadedExample
    - - Recibe:
    -   * `comparisonOnly` (`boolean`): indica si solo se debe mostrar la tabla comparativa
    -     (`true`) o también la tabla completa de Richardson (`false`).
    - - Flujo de datos:
    -   1. Pide al usuario seleccionar un ejemplo y lo recupera desde `repository`.
    -   2. Pregunta si desea usar los valores sugeridos de `x` y `h`; de lo contrario, los lee por consola.
    -   3. Solicita la cantidad de niveles y, si no es solo comparativa, la tolerancia de parada.
    -   4. Ejecuta `engine.compute(...)`, muestra los resultados en la vista y captura errores de validación o dominio.
    */
    private void runPreloadedExample(boolean comparisonOnly) {
        // Paso 1: Seleccionar función precargada del repositorio
        int index = view.selectExample(repository.getExamples());
        Function function = repository.getByIndex(index);

        // Paso 2: Definir x y h (sugeridos o ingresados manualmente)
        double x;
        double h;
        if (view.confirmSuggestedValues(function.getSuggestedX(),
                function.getSuggestedH())) {
            x = function.getSuggestedX();
            h = function.getSuggestedH();
        } else {
            x = view.readXValue();
            h = view.readStepSizeH();
        }

        // Paso 3: Leer número de niveles y tolerancia opcional
        int levels = view.readLevels();
        double tolerance = comparisonOnly ? 0.0 : view.readTolerance();

        // Paso 4: Ejecutar el cálculo numérico y mostrar resultados o errores
        try {
            RichardsonResult result = engine.compute(function, x, h, levels,
                    tolerance);
            if (!comparisonOnly) {
                view.showResult(result);
            }
            view.showMethodComparison(result);
        } catch (IllegalArgumentException | ArithmeticException e) {
            view.showError(e.getMessage());
        }
    }

    /*
    runCustomFunction
    - - Flujo de datos:
    -   1. Solicita al usuario la expresión matemática en texto desde la vista.
    -   2. Compila la expresión mediante `ExpressionEvaluator.compile` y construye un objeto `Function`.
    -   3. Lee el punto `x`, el paso inicial `h`, los niveles y la tolerancia.
    -   4. Ejecuta `engine.compute(...)`, imprime la tabla de Richardson junto con la comparativa
    -      y maneja posibles errores de sintaxis o dominio.
    */
    private void runCustomFunction() {
        // Paso 1: Leer expresión matemática escrita por el usuario
        String expression = view.readExpression();
        try {
            // Paso 2: Compilar la expresión y encapsularla en una Function
            DoubleUnaryOperator operator =
                    ExpressionEvaluator.compile(expression);
            Function function = new Function("f(x) = " + expression, operator);

            // Paso 3: Solicitar parámetros numéricos para el método
            double x = view.readXValue();
            double h = view.readStepSizeH();
            int levels = view.readLevels();
            double tolerance = view.readTolerance();

            // Paso 4: Calcular la extrapolación y desplegar los resultados
            RichardsonResult result = engine.compute(function, x, h, levels,
                    tolerance);
            view.showResult(result);
            view.showMethodComparison(result);
        } catch (IllegalArgumentException | ArithmeticException e) {
            view.showError(e.getMessage());
        }
    }

    /*
    runErrorAnalysis
    - - Flujo de datos:
    -   1. Permite elegir una función precargada (con derivada analítica conocida) desde `repository`.
    -   2. Define el punto `x` a evaluar usando el valor sugerido o uno ingresado manualmente.
    -   3. Invoca `engine.analyzeTruncationVsRounding(function, x)` y envía el reporte a `view.showErrorAnalysis`.
    */
    private void runErrorAnalysis() {
        // Paso 1: Elegir ejemplo precargado del repositorio
        int index = view.selectExample(repository.getExamples());
        Function function = repository.getByIndex(index);

        // Paso 2: Obtener punto x (sugerido o ingresado por el usuario)
        double x = view.confirmSuggestedX(function.getSuggestedX())
                ? function.getSuggestedX()
                : view.readXValue();

        // Paso 3: Generar reporte de truncamiento vs. redondeo y mostrarlo
        try {
            ErrorAnalysisReport report =
                    engine.analyzeTruncationVsRounding(function, x);
            view.showErrorAnalysis(report);
        } catch (IllegalArgumentException | ArithmeticException e) {
            view.showError(e.getMessage());
        }
    }
}