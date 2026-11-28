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

    public ConsoleView() {
        this.scanner = new Scanner(System.in);
    }

    public int showMainMenu() {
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
        return readIntInRange("Seleccione una opcion: ", 1, 6);
    }

    public int selectExample(List<Function> examples) {
        System.out.println("\n--- Ejemplos precargados ---");
        for (int i = 0; i < examples.size(); i++) {
            Function f = examples.get(i);
            System.out.printf(Locale.US, "%d. %s | %s (sugerido: x=%.4f, h=%.4f)%n",
                    i + 1, f.getName(), f.getExpression(), f.getSuggestedX(), f.getSuggestedH());
        }
        return readIntInRange("Elija un ejemplo: ", 1, examples.size()) - 1;
    }

    public boolean confirmSuggestedValues(double suggestedX, double suggestedH) {
        System.out.printf(Locale.US, "Usar valores sugeridos (x = %.6f, h = %.6f)? [s/n]: ", suggestedX, suggestedH);
        String response = scanner.nextLine().trim().toLowerCase();
        return response.equals("s") || response.equals("si");
    }

    public boolean confirmSuggestedX(double suggestedX) {
        System.out.printf(Locale.US, "Usar punto sugerido (x = %.6f)? [s/n]: ", suggestedX);
        String response = scanner.nextLine().trim().toLowerCase();
        return response.equals("s") || response.equals("si");
    }

    public String readExpression() {
        System.out.print("Ingrese f(x) (ej. e^x, sin(x)*x^2, ln(x+1)): ");
        return scanner.nextLine().trim();
    }

    public double readXValue() {
        return readDouble("Ingrese el punto x a derivar: ");
    }

    public double readStepSizeH() {
        while (true) {
            double h = readDouble("Ingrese el paso inicial h (mayor a 0, ej. 0.5): ");
            if (h > 0.0) {
                return h;
            }
            showError("El paso h debe ser estrictamente positivo.");
        }
    }

    public int readLevels() {
        return readIntInRange(
                "Ingrese el numero maximo de niveles n (1 a " + RichardsonExtrapolation.MAX_ALLOWED_LEVELS + "): ",
                1,
                RichardsonExtrapolation.MAX_ALLOWED_LEVELS
        );
    }

    public double readTolerance() {
        System.out.print("Desea establecer tolerancia de parada? [s/n]: ");
        String response = scanner.nextLine().trim().toLowerCase();
        if (!response.equals("s") && !response.equals("si")) {
            return 0.0;
        }
        while (true) {
            double tolerance = readDouble("Ingrese la tolerancia (ej. 1e-8 o 0.000001): ");
            if (tolerance > 0.0) {
                return tolerance;
            }
            showError("La tolerancia debe ser mayor que 0.");
        }
    }

    public void showResult(RichardsonResult result) {
        int n = result.getComputedLevels();
        double[][] table = result.getTable();
        double[] stepSizes = result.getStepSizes();

        System.out.println("\n=======================================================");
        System.out.println("RESULTADOS - " + result.getFunction().getExpression());
        System.out.printf(Locale.US, "Punto x = %.6f | Paso inicial h = %.6f | Niveles = %d%n",
                result.getX(), result.getInitialH(), n);
        System.out.println("=======================================================");

        System.out.printf("%-4s | %-12s", "i", "h_i");
        for (int j = 1; j <= n; j++) {
            System.out.printf(" | %-16s", String.format("D(i,%d) O(h^%d)", j, 2 * j));
        }
        System.out.println();

        int lineWidth = 19 + (n * 19);
        System.out.println("-".repeat(lineWidth));

        for (int i = 0; i < n; i++) {
            System.out.printf(Locale.US, "%-4d | %-12.6e", i + 1, stepSizes[i]);
            for (int j = 0; j <= i; j++) {
                System.out.printf(Locale.US, " | %-16.10f", table[i][j]);
            }
            System.out.println();
        }
        System.out.println("-".repeat(lineWidth));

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

    public void showMethodComparison(RichardsonResult result) {
        System.out.println("\n--- Comparativa de metodos de derivacion numerica (mismo h inicial) ---");
        System.out.printf(Locale.US, "Funcion: %s en x = %.6f (h = %.6f)%n",
                result.getFunction().getExpression(), result.getX(), result.getInitialH());
        System.out.println("----------------------------------------------------------------------------");
        System.out.printf("%-36s | %-18s | %-15s%n", "Metodo", "Aproximacion", "Error absoluto");
        System.out.println("----------------------------------------------------------------------------");

        Double exact = result.getExactValue();

        printComparisonRow("Diferencia hacia adelante O(h)", result.getForwardDifference(), exact);
        printComparisonRow("Diferencia hacia atras O(h)", result.getBackwardDifference(), exact);
        printComparisonRow("Diferencia centrada O(h^2)", result.getInitialCenteredDifference(), exact);
        printComparisonRow("Diferencia centrada 5 pts O(h^4)", result.getFivePointCenteredDifference(), exact);

        String richardsonLabel = "Richardson D(" + result.getComputedLevels() + ","
                + result.getComputedLevels() + ") O(h^" + (2 * result.getComputedLevels()) + ")";
        printComparisonRow(richardsonLabel, result.getFinalApproximation(), exact);

        System.out.println("----------------------------------------------------------------------------");
        if (exact != null) {
            System.out.printf(Locale.US, "Valor exacto f'(x): %.12f%n", exact);
        }
    }

    public void showErrorAnalysis(ErrorAnalysisReport report) {
        System.out.println("\n=======================================================================================");
        System.out.println("ANALISIS DE ERROR: TRUNCAMIENTO VS. REDONDEO - " + report.getFunction().getExpression());
        System.out.printf(Locale.US, "Punto x = %.6f | Valor exacto f'(x) = %.12f%n",
                report.getX(), report.getExactValue());
        System.out.println("=======================================================================================");
        System.out.printf("%-10s | %-16s | %-14s | %-14s | %-14s%n",
                "Paso h", "Centrada O(h^2)", "Err. Adel. O(h)", "Err. Cent. O(h^2)", "Err. 5pts O(h^4)");
        System.out.println("---------------------------------------------------------------------------------------");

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

    public void showGuide() {
        System.out.println("\n--- Guia de sintaxis para funciones personalizadas ---");
        System.out.println("Variable   : x");
        System.out.println("Operadores : +  -  *  /  ^  y parentesis ( )");
        System.out.println("             Nota: use '*' explicito (ej. 2*x en lugar de 2x).");
        System.out.println("Constantes : pi, e");
        System.out.println("Funciones  : sin(), cos(), tan(), asin(), acos(), atan(),");
        System.out.println("             exp(), ln(), log(), sqrt(), abs()");
        System.out.println("Ejemplos   : e^x   |   sin(x^2) + 3*x   |   ln(x)/x");
        System.out.println("\n--- Formulas aplicadas ---");
        System.out.println("Adelante O(h)    : [f(x + h) - f(x)] / h");
        System.out.println("Atras O(h)       : [f(x) - f(x - h)] / h");
        System.out.println("Centrada O(h^2)  : [f(x + h) - f(x - h)] / (2 * h)");
        System.out.println("Centrada O(h^4)  : [-f(x + 2h) + 8f(x + h) - 8f(x - h) + f(x - 2h)] / (12 * h)");
        System.out.println("Richardson Base  : D(i,1) = [f(x + h_i) - f(x - h_i)] / (2 * h_i),  con h_i = h / 2^(i-1)");
        System.out.println("Richardson Rec.  : D(i,j) = D(i,j-1) + [D(i,j-1) - D(i-1,j-1)] / (4^(j-1) - 1)");
    }

    public void showError(String message) {
        System.out.println("[ERROR] " + message);
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    private void printComparisonRow(String label, Double approximation, Double exact) {
        if (approximation == null) {
            System.out.printf("%-36s | %-18s | %-15s%n", label, "Fuera de dominio", "N/A");
            return;
        }
        String errorText = (exact != null)
                ? String.format(Locale.US, "%.6e", Math.abs(exact - approximation))
                : "N/A";
        System.out.printf(Locale.US, "%-36s | %-18.12f | %-15s%n", label, approximation, errorText);
    }

    private String formatFixed(Double value) {
        return (value == null) ? "Fuera dominio" : String.format(Locale.US, "%.10f", value);
    }

    private String formatScientific(Double value) {
        return (value == null) ? "N/A" : String.format(Locale.US, "%.6e", value);
    }

    private int readIntInRange(String prompt, int min, int max) {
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

    private double readDouble(String prompt) {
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