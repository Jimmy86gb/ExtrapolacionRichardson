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

    public RichardsonController(ConsoleView view, FunctionRepository repository,
                                RichardsonExtrapolation engine) {
        this.view = view;
        this.repository = repository;
        this.engine = engine;
    }

    public void start() {
        boolean running = true;
        while (running) {
            int option = view.showMainMenu();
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

    private void runPreloadedExample(boolean comparisonOnly) {
        int index = view.selectExample(repository.getExamples());
        Function function = repository.getByIndex(index);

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

        int levels = view.readLevels();
        double tolerance = comparisonOnly ? 0.0 : view.readTolerance();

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

    private void runCustomFunction() {
        String expression = view.readExpression();
        try {
            DoubleUnaryOperator operator = 
                    ExpressionEvaluator.compile(expression);
            Function function = new Function("f(x) = " + expression, operator);

            double x = view.readXValue();
            double h = view.readStepSizeH();
            int levels = view.readLevels();
            double tolerance = view.readTolerance();

            RichardsonResult result = engine.compute(function, x, h, levels, 
                    tolerance);
            view.showResult(result);
            view.showMethodComparison(result);
        } catch (IllegalArgumentException | ArithmeticException e) {
            view.showError(e.getMessage());
        }
    }

    private void runErrorAnalysis() {
        int index = view.selectExample(repository.getExamples());
        Function function = repository.getByIndex(index);

        double x = view.confirmSuggestedX(function.getSuggestedX())
                ? function.getSuggestedX()
                : view.readXValue();

        try {
            ErrorAnalysisReport report = 
                    engine.analyzeTruncationVsRounding(function, x);
            view.showErrorAnalysis(report);
        } catch (IllegalArgumentException | ArithmeticException e) {
            view.showError(e.getMessage());
        }
    }
}