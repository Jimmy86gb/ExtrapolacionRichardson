package co.edu.udistrital.main;

import co.edu.udistrital.controller.RichardsonController;
import co.edu.udistrital.model.FunctionRepository;
import co.edu.udistrital.model.RichardsonExtrapolation;
import co.edu.udistrital.view.ConsoleView;

/**
 *
 * @author Jimmy86gb
 */
public class Main {

    public static void main(String[] args) {
        ConsoleView view = new ConsoleView();
        FunctionRepository repository = new FunctionRepository();
        RichardsonExtrapolation engine = new RichardsonExtrapolation();
        RichardsonController controller = new RichardsonController(view, 
                repository, engine);
        controller.start();
    }
}
