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

    /*
    main
    - - Recibe:
    -   * `args` (`String[]`): argumentos de línea de comandos enviados al iniciar la aplicación.
    - - Flujo de datos:
    -   1. Instancia los componentes principales del patrón MVC: la vista (`ConsoleView`),
    -      el repositorio de ejemplos (`FunctionRepository`) y el motor de cálculo (`RichardsonExtrapolation`).
    -   2. Crea el controlador (`RichardsonController`) inyectándole la vista, el repositorio y el motor.
    -   3. Invoca `controller.start()` para abrir el ciclo del menú principal.
    */
    public static void main(String[] args) {
        // Paso 1: Crear instancias de la vista, el repositorio y el motor numérico
        ConsoleView view = new ConsoleView();
        FunctionRepository repository = new FunctionRepository();
        RichardsonExtrapolation engine = new RichardsonExtrapolation();
        // Paso 2: Ensamblar el controlador MVC con sus dependencias
        RichardsonController controller = new RichardsonController(view,
                repository, engine);
        // Paso 3: Iniciar la ejecución interactiva de la aplicación
        controller.start();
    }
}