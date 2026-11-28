package co.edu.udistrital.view;

import co.edu.udistrital.model.ErrorAnalysisReport;
import co.edu.udistrital.model.Function;
import co.edu.udistrital.model.RichardsonExtrapolation;
import co.edu.udistrital.model.RichardsonResult;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleView {

    private final Scanner scanner;

    /*
    ConsoleView
    - - Flujo de datos:
    -   1. Crea un objeto `Scanner` conectado a la entrada estándar (`System.in`) para leer del teclado.
    */
    public ConsoleView() {
        // Paso 1: Inicializar lector de consola
        this.scanner = new Scanner(System.in);
    }

    /*
    showMainMenu
    - - Entrega / Devuelve: Un entero (`int`) entre `1` y `6` con la opción elegida por el usuario.
    - - Flujo de datos:
    -   1. Imprime el encabezado y las 6 opciones del menú principal.
    -   2. Captura y valida la selección usando `readIntInRange(..., 1, 6)`.
    */
    public int showMainMenu() {
        // Paso 1: Imprimir menú principal en consola
        System.out.println("\n=============================================================");
        System.out.println("     DERIVACION NUMERICA - EXTRAPOLACION DE RICHARDSON");
        System.out.println("=============================================================");
        System.out.println("1. Ejecutar con ejemplo precargado");
        System.out.println("2. Ingresar funcion personalizada");
        System.out.println("3. Comparativa directa: O(h), O(h^2), O(h^4) y Richardson");
        System.out.println("4. Analisis de error: truncamiento vs. redondeo (1e-1 a 1e-14)");
        System.out.println("5. Guia de sintaxis y formulas de los metodos");
        System.out.println("6. Salir");
        System.out.println("-------------------------------------------------------------");
        // Paso 2: Leer y retornar opción válida
        return readIntInRange("Seleccione una opcion: ", 1, 6);
    }

    /*
    selectExample
    - - Recibe:
    -   * `examples` (`List<Function>`): catálogo de funciones precargadas disponibles.
    - - Entrega / Devuelve: Un entero (`int`) en base cero correspondiente al índice de la función elegida.
    - - Flujo de datos:
    -   1. Lista cada ejemplo numerado desde `1` junto con su fórmula y sus valores sugeridos `x` y `h`.
    -   2. Lee un número dentro del rango válido y le resta `1` para convertirlo en índice de lista.
    */
    public int selectExample(List<Function> examples) {
        // Paso 1: Mostrar todos los ejemplos precargados
        System.out.println("\n--- Ejemplos precargados ---");
        for (int i = 0; i < examples.size(); i++) {
            Function f = examples.get(i);
            System.out.printf(Locale.US, "%d. %s | %s (sugerido: x=%.4f, h=%.4f)%n",
                    i + 1, f.getName(), f.getExpression(), f.getSuggestedX(), f.getSuggestedH());
        }
        // Paso 2: Leer elección del usuario y ajustar a índice base cero
        return readIntInRange("Elija un ejemplo: ", 1, examples.size()) - 1;
    }

    /*
    confirmSuggestedValues
    - - Recibe:
    -   * `suggestedX` (`double`): valor sugerido de `x`.
    -   * `suggestedH` (`double`): valor sugerido de `h`.
    - - Entrega / Devuelve: `true` si el usuario responde `"s"` o `"si"`, `false` en caso contrario.
    - - Flujo de datos:
    -   1. Muestra los valores sugeridos y lee la respuesta textual de consola.
    -   2. Normaliza la respuesta y devuelve si fue afirmativa.
    */
    public boolean confirmSuggestedValues(double suggestedX, double suggestedH) {
        // Paso 1: Consultar al usuario si desea usar x y h sugeridos
        System.out.printf(Locale.US, "Usar valores sugeridos (x = %.6f, h = %.6f)? [s/n]: ", suggestedX, suggestedH);
        String response = scanner.nextLine().trim().toLowerCase();
        // Paso 2: Retornar confirmación booleana
        return response.equals("s") || response.equals("si");
    }

    /*
    confirmSuggestedX
    - - Recibe:
    -   * `suggestedX` (`double`): punto `x` sugerido para el análisis de error.
    - - Entrega / Devuelve: `true` si el usuario confirma con `"s"` o `"si"`, `false` en caso contrario.
    - - Flujo de datos:
    -   1. Muestra el punto `x` sugerido y captura la respuesta del usuario.
    -   2. Devuelve si la respuesta fue afirmativa.
    */
    public boolean confirmSuggestedX(double suggestedX) {
        // Paso 1: Preguntar si desea usar el punto x sugerido
        System.out.printf(Locale.US, "Usar punto sugerido (x = %.6f)? [s/n]: ", suggestedX);
        String response = scanner.nextLine().trim().toLowerCase();
        // Paso 2: Retornar confirmación booleana
        return response.equals("s") || response.equals("si");
    }

    /*
    readExpression
    - - Entrega / Devuelve: Un `String` con la expresión matemática escrita por el usuario sin espacios externos.
    - - Flujo de datos:
    -   1. Muestra una indicación con ejemplos de sintaxis y devuelve la línea ingresada con `trim()`.
    */
    public String readExpression() {
        // Paso 1: Pedir y retornar expresión f(x)
        System.out.print("Ingrese f(x) (ej. e^x, sin(x)*x^2, ln(x+1)): ");
        return scanner.nextLine().trim();
    }

    /*
    readXValue
    - - Entrega / Devuelve: Un `double` con el punto `x` donde se evaluará la derivada.
    - - Flujo de datos:
    -   1. Delega la lectura y validación numérica a `readDouble`.
    */
    public double readXValue() {
        // Paso 1: Leer valor real de x
        return readDouble("Ingrese el punto x a derivar: ");
    }

    /*
    readStepSizeH
    - - Entrega / Devuelve: Un `double` estrictamente positivo correspondiente al paso inicial `h`.
    - - Flujo de datos:
    -   1. En un ciclo infinito, pide el número decimal con `readDouble`.
    -   2. Si `h > 0.0`, lo devuelve; de lo contrario, muestra error y vuelve a preguntar.
    */
    public double readStepSizeH() {
        // Paso 1 y 2: Repetir lectura hasta recibir un paso h positivo
        while (true) {
            double h = readDouble("Ingrese el paso inicial h (mayor a 0, ej. 0.5): ");
            if (h > 0.0) {
                return h;
            }
            showError("El paso h debe ser estrictamente positivo.");
        }
    }

    /*
    readLevels
    - - Entrega / Devuelve: Un `int` entre `1` y `RichardsonExtrapolation.MAX_ALLOWED_LEVELS`.
    - - Flujo de datos:
    -   1. Solicita y valida el número máximo de niveles `n` mediante `readIntInRange`.
    */
    public int readLevels() {
        // Paso 1: Leer cantidad de niveles dentro del rango permitido
        return readIntInRange(
                "Ingrese el numero maximo de niveles n (1 a " + RichardsonExtrapolation.MAX_ALLOWED_LEVELS + "): ",
                1,
                RichardsonExtrapolation.MAX_ALLOWED_LEVELS
        );
    }

    /*
    readTolerance
    - - Entrega / Devuelve: Un `double` mayor a `0` con la tolerancia deseada, o `0.0` si se desactiva.
    - - Flujo de datos:
    -   1. Pregunta al usuario si desea criterio de parada por tolerancia; si responde no, devuelve `0.0`.
    -   2. Si responde sí, repite la lectura hasta obtener un número estrictamente positivo y lo devuelve.
    */
    public double readTolerance() {
        // Paso 1: Confirmar si el usuario quiere fijar tolerancia
        System.out.print("Desea establecer tolerancia de parada? [s/n]: ");
        String response = scanner.nextLine().trim().toLowerCase();
        if (!response.equals("s") && !response.equals("si")) {
            return 0.0;
        }
        // Paso 2: Leer y validar tolerancia positiva
        while (true) {
            double tolerance = readDouble("Ingrese la tolerancia (ej. 1e-8 o 0.000001): ");
            if (tolerance > 0.0) {
                return tolerance;
            }
            showError("La tolerancia debe ser mayor que 0.");
        }
    }

    /*
    showResult
    - - Recibe:
    -   * `result` (`RichardsonResult`): estructura con la tabla triangular y métricas calculadas.
    - - Flujo de datos:
    -   1. Extrae niveles, matriz y pasos, e imprime el encabezado del resultado.
    -   2. Construye dinámicamente los encabezados de columna `D(i,j) O(h^2j)` según el número de niveles.
    -   3. Recorre la matriz imprimiendo cada fila triangular con su paso `h_i`.
    -   4. Muestra la mejor aproximación, el error estimado, el estado de convergencia, las métricas
    -      exactas (si existen) y la alerta de redondeo si está activa.
    */
    public void showResult(RichardsonResult result) {
        // Paso 1: Extraer datos del resultado e imprimir encabezado
        int n = result.getComputedLevels();
        double[][] table = result.getTable();
        double[] stepSizes = result.getStepSizes();

        System.out.println("\n=======================================================");
        System.out.println("RESULTADOS - " + result.getFunction().getExpression());
        System.out.printf(Locale.US, "Punto x = %.6f | Paso inicial h = %.6f | Niveles = %d%n",
                result.getX(), result.getInitialH(), n);
        System.out.println("=======================================================");

        // Paso 2: Imprimir cabecera de columnas de la tabla triangular
        System.out.printf("%-4s | %-12s", "i", "h_i");
        for (int j = 1; j <= n; j++) {
            System.out.printf(" | %-16s", String.format("D(i,%d) O(h^%d)", j, 2 * j));
        }
        System.out.println();

        int lineWidth = 19 + (n * 19);
        System.out.println("-".repeat(lineWidth));

        // Paso 3: Imprimir filas triangulares con paso h_i y valores D(i,j)
        for (int i = 0; i < n; i++) {
            System.out.printf(Locale.US, "%-4d | %-12.6e", i + 1, stepSizes[i]);
            for (int j = 0; j <= i; j++) {
                System.out.printf(Locale.US, " | %-16.10f", table[i][j]);
            }
            System.out.println();
        }
        System.out.println("-".repeat(lineWidth));

        // Paso 4: Imprimir resumen de aproximación, errores y advertencias
        System.out.printf(Locale.US, "Mejor aproximacion D(%d,%d) [O(h^%d)] : %.12f%n",
                n, n, 2 * n, result.getFinalApproximation());

        if (Double.isNaN(result.getEstimatedError())) {
            System.out.println("Error estimado |D(i,i)-D(i-1,i-1)|  : N/A (requiere al menos 2 niveles)");
        } else {
            System.out.printf(Locale.US, "Error estimado |D(%d,%d)-D(%d,%d)|    : %.6e%n",
                    n, n, n - 1, n - 1, result.getEstimatedError());
        }

        if (result.isConvergedByTolerance()) {
            System.out.println("Estado                              : Convergio por criterio de tolerancia.");
        } else {
            System.out.println("Estado                              : Completo el maximo de niveles solicitado.");
        }

        if (result.getExactValue() != null) {
            System.out.printf(Locale.US, "Valor analitico exacto f'(x)        : %.12f%n", result.getExactValue());
            System.out.printf(Locale.US, "Error absoluto real                 : %.6e%n", result.getExactAbsoluteError());
            if (result.getRelativePercentageError() != null) {
                System.out.printf(Locale.US, "Error relativo porcentual           : %.8f%%%n", result.getRelativePercentageError());
            }
        }

        if (result.isRoundingWarning()) {
            System.out.println("[!] Advertencia: h se volvio muy pequeno o el error aumento; puede existir ruido por redondeo en coma flotante.");
        }
    }

    /*
    showMethodComparison
    - - Recibe:
    -   * `result` (`RichardsonResult`): resultado que contiene tanto Richardson como los métodos clásicos.
    - - Flujo de datos:
    -   1. Imprime el encabezado de la tabla comparativa indicando función, `x` y `h`.
    -   2. Imprime cada fila mediante `printComparisonRow` (adelante, atrás, centrada, 5 puntos y Richardson).
    -   3. Si se conoce el valor exacto `f'(x)`, lo muestra al pie de la tabla.
    */
    public void showMethodComparison(RichardsonResult result) {
        // Paso 1: Imprimir cabecera de la tabla comparativa
        System.out.println("\n--- Comparativa de metodos de derivacion numerica (mismo h inicial) ---");
        System.out.printf(Locale.US, "Funcion: %s en x = %.6f (h = %.6f)%n",
                result.getFunction().getExpression(), result.getX(), result.getInitialH());
        System.out.println("----------------------------------------------------------------------------");
        System.out.printf("%-36s | %-18s | %-15s%n", "Metodo", "Aproximacion", "Error absoluto");
        System.out.println("----------------------------------------------------------------------------");

        // Paso 2: Imprimir filas de cada método de derivación numérica
        Double exact = result.getExactValue();

        printComparisonRow("Diferencia hacia adelante O(h)", result.getForwardDifference(), exact);
        printComparisonRow("Diferencia hacia atras O(h)", result.getBackwardDifference(), exact);
        printComparisonRow("Diferencia centrada O(h^2)", result.getInitialCenteredDifference(), exact);
        printComparisonRow("Diferencia centrada 5 pts O(h^4)", result.getFivePointCenteredDifference(), exact);

        String richardsonLabel = "Richardson D(" + result.getComputedLevels() + ","
                + result.getComputedLevels() + ") O(h^" + (2 * result.getComputedLevels()) + ")";
        printComparisonRow(richardsonLabel, result.getFinalApproximation(), exact);

        // Paso 3: Mostrar valor exacto de referencia si existe
        System.out.println("----------------------------------------------------------------------------");
        if (exact != null) {
            System.out.printf(Locale.US, "Valor exacto f'(x): %.12f%n", exact);
        }
    }

    /*
    showErrorAnalysis
    - - Recibe:
    -   * `report` (`ErrorAnalysisReport`): reporte de errores desde `h = 1e-1` hasta `1e-14`.
    - - Flujo de datos:
    -   1. Imprime el encabezado con la función, el punto `x`, el valor exacto y los títulos de columna.
    -   2. Recorre cada `StepEntry`, formatea sus columnas y resalta con un marcador el `h` óptimo de `O(h^2)`.
    -   3. Imprime el resumen del menor error en `O(h^2)`, la referencia de Richardson `D(4,4)` y la interpretación.
    */
    public void showErrorAnalysis(ErrorAnalysisReport report) {
        // Paso 1: Imprimir encabezado y columnas de la tabla de análisis
        System.out.println("\n=======================================================================================");
        System.out.println("ANALISIS DE ERROR: TRUNCAMIENTO VS. REDONDEO - " + report.getFunction().getExpression());
        System.out.printf(Locale.US, "Punto x = %.6f | Valor exacto f'(x) = %.12f%n",
                report.getX(), report.getExactValue());
        System.out.println("=======================================================================================");
        System.out.printf("%-10s | %-16s | %-14s | %-14s | %-14s%n",
                "Paso h", "Centrada O(h^2)", "Err. Adel. O(h)", "Err. Cent. O(h^2)", "Err. 5pts O(h^4)");
        System.out.println("---------------------------------------------------------------------------------------");

        // Paso 2: Recorrer cada paso h e imprimir aproximación y errores
        for (ErrorAnalysisReport.StepEntry entry : report.getEntries()) {
            boolean isOptimal = Double.compare(entry.getStepH(), report.getOptimalCenteredH()) == 0;
            String marker = isOptimal ? " <-- optimo O(h^2)" : "";

            System.out.printf(Locale.US, "%-10.0e | %-16s | %-14s | %-14s | %-14s%s%n",
                    entry.getStepH(),
                    formatFixed(entry.getCenteredApprox()),
                    formatScientific(entry.getForwardError()),
                    formatScientific(entry.getCenteredError()),
                    formatScientific(entry.getFivePointError()),
                    marker);
        }

        // Paso 3: Imprimir resumen comparativo e interpretación del fenómeno
        System.out.println("---------------------------------------------------------------------------------------");
        if (!Double.isNaN(report.getOptimalCenteredH())) {
            System.out.printf(Locale.US, "Menor error en centrada O(h^2)      : %.6e (alcanzado en h = %.0e)%n",
                    report.getMinCenteredError(), report.getOptimalCenteredH());
        }
        if (report.getRichardsonReferenceApprox() != null) {
            System.out.printf(Locale.US, "Referencia Richardson D(4,4) h=0.1  : %.12f (error = %.6e)%n",
                    report.getRichardsonReferenceApprox(), report.getRichardsonReferenceError());
        }
        System.out.println("\nInterpretacion:");
        System.out.println("- Al principio, reducir h disminuye el error de truncamiento.");
        System.out.println("- Despues del punto optimo, el error vuelve a crecer por perdida de precision en coma flotante.");
        System.out.println("- Richardson logra una precision igual o superior usando un h grande (0.1), evitando el redondeo.");
    }

    /*
    showGuide
    - - Flujo de datos:
    -   1. Imprime la referencia de operadores, constantes y funciones aceptadas por el parser.
    -   2. Imprime las fórmulas matemáticas aplicadas por cada método de derivación numérica.
    */
    public void showGuide() {
        // Paso 1: Mostrar reglas de sintaxis para funciones personalizadas
        System.out.println("\n--- Guia de sintaxis para funciones personalizadas ---");
        System.out.println("Variable   : x");
        System.out.println("Operadores : +  -  *  /  ^  y parentesis ( )");
        System.out.println("             Nota: use '*' explicito (ej. 2*x en lugar de 2x).");
        System.out.println("Constantes : pi, e");
        System.out.println("Funciones  : sin(), cos(), tan(), asin(), acos(), atan(),");
        System.out.println("             exp(), ln(), log(), sqrt(), abs()");
        System.out.println("Ejemplos   : e^x   |   sin(x^2) + 3*x   |   ln(x)/x");
        // Paso 2: Mostrar resumen de fórmulas implementadas
        System.out.println("\n--- Formulas aplicadas ---");
        System.out.println("Adelante O(h)    : [f(x + h) - f(x)] / h");
        System.out.println("Atras O(h)       : [f(x) - f(x - h)] / h");
        System.out.println("Centrada O(h^2)  : [f(x + h) - f(x - h)] / (2 * h)");
        System.out.println("Centrada O(h^4)  : [-f(x + 2h) + 8f(x + h) - 8f(x - h) + f(x - 2h)] / (12 * h)");
        System.out.println("Richardson Base  : D(i,1) = [f(x + h_i) - f(x - h_i)] / (2 * h_i),  con h_i = h / 2^(i-1)");
        System.out.println("Richardson Rec.  : D(i,j) = D(i,j-1) + [D(i,j-1) - D(i-1,j-1)] / (4^(j-1) - 1)");
    }

    /*
    showError
    - - Recibe:
    -   * `message` (`String`): descripción del error ocurrido.
    - - Flujo de datos:
    -   1. Imprime el mensaje en consola precedido de la etiqueta `[ERROR]`.
    */
    public void showError(String message) {
        // Paso 1: Mostrar mensaje de error formateado
        System.out.println("[ERROR] " + message);
    }

    /*
    showMessage
    - - Recibe:
    -   * `message` (`String`): texto informativo a desplegar.
    - - Flujo de datos:
    -   1. Imprime el texto directamente en la salida estándar.
    */
    public void showMessage(String message) {
        // Paso 1: Imprimir mensaje en consola
        System.out.println(message);
    }

    /*
    printComparisonRow
    - - Recibe:
    -   * `label` (`String`): nombre del método numérico.
    -   * `approximation` (`Double`): valor aproximado (o `null` si se salió de dominio).
    -   * `exact` (`Double`): derivada analítica exacta (o `null` si no se conoce).
    - - Flujo de datos:
    -   1. Si `approximation` es `null`, imprime la fila indicando `"Fuera de dominio"` y retorna.
    -   2. Calcula el texto de error absoluto si `exact` existe (o `"N/A"` si no).
    -   3. Imprime la fila alineada con `Locale.US`.
    */
    private void printComparisonRow(String label, Double approximation, Double exact) {
        // Paso 1: Manejar caso donde el método no pudo evaluarse en el dominio
        if (approximation == null) {
            System.out.printf("%-36s | %-18s | %-15s%n", label, "Fuera de dominio", "N/A");
            return;
        }
        // Paso 2: Formatear error absoluto si se dispone del valor exacto
        String errorText = (exact != null)
                ? String.format(Locale.US, "%.6e", Math.abs(exact - approximation))
                : "N/A";
        // Paso 3: Imprimir fila formateada
        System.out.printf(Locale.US, "%-36s | %-18.12f | %-15s%n", label, approximation, errorText);
    }

    /*
    formatFixed
    - - Recibe:
    -   * `value` (`Double`): número a formatear con 10 decimales fijos (o `null`).
    - - Entrega / Devuelve: Un `String` formateado con punto decimal o `"Fuera dominio"` si es `null`.
    - - Flujo de datos:
    -   1. Evalúa si `value` es `null` y devuelve la cadena correspondiente.
    */
    private String formatFixed(Double value) {
        // Paso 1: Formatear número con 10 decimales o indicar fuera de dominio
        return (value == null) ? "Fuera dominio" : String.format(Locale.US, "%.10f", value);
    }

    /*
    formatScientific
    - - Recibe:
    -   * `value` (`Double`): valor de error a formatear en notación científica (o `null`).
    - - Entrega / Devuelve: Un `String` en formato `%.6e` o `"N/A"` si es `null`.
    - - Flujo de datos:
    -   1. Evalúa si `value` es `null` y devuelve la cadena formateada.
    */
    private String formatScientific(Double value) {
        // Paso 1: Formatear en notación científica o devolver N/A
        return (value == null) ? "N/A" : String.format(Locale.US, "%.6e", value);
    }

    /*
    readIntInRange
    - - Recibe:
    -   * `prompt` (`String`): texto que solicita el dato al usuario.
    -   * `min` (`int`) y `max` (`int`): límites mínimo y máximo aceptados (inclusive).
    - - Entrega / Devuelve: Un entero (`int`) garantizado dentro del rango `[min, max]`.
    - - Flujo de datos:
    -   1. Muestra `prompt` y lee una línea desde el teclado.
    -   2. Intenta convertirla a entero con `Integer.parseInt` y comprueba que esté entre `min` y `max`.
    -   3. Si es válido lo devuelve; si falla el formato o el rango, muestra error y repite el ciclo.
    */
    private int readIntInRange(String prompt, int min, int max) {
        // Paso 1, 2 y 3: Repetir lectura hasta recibir un entero dentro de [min, max]
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                showError("Ingrese un numero entre " + min + " y " + max + ".");
            } catch (NumberFormatException e) {
                showError("Entrada invalida. Debe ingresar un numero entero.");
            }
        }
    }

    /*
    readDouble
    - - Recibe:
    -   * `prompt` (`String`): texto que solicita el valor decimal al usuario.
    - - Entrega / Devuelve: Un número decimal (`double`) válido ingresado por el usuario.
    - - Flujo de datos:
    -   1. Imprime `prompt`, lee la entrada y reemplaza comas decimales por puntos.
    -   2. Intenta convertirla con `Double.parseDouble` y la devuelve si tiene éxito.
    -   3. Si no es un número válido, muestra error y repite la solicitud.
    */
    private double readDouble(String prompt) {
        // Paso 1, 2 y 3: Repetir lectura hasta obtener un valor double válido
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                showError("Entrada invalida. Ingrese un numero valido (ej. 0.5 o 1e-6).");
            }
        }
    }
}