package co.edu.udistrital.model;

import java.util.function.DoubleUnaryOperator;

/**
 *
 * @author Jimmy86gb
 */
public class ExpressionEvaluator {

    /*
    compile
    - - Recibe:
    -   * `expression` (`String`): cadena de texto con la expresión matemática en función de `x`.
    - - Entrega / Devuelve: Un `DoubleUnaryOperator` capaz de evaluar la expresión para cualquier valor `x`.
    - - Flujo de datos:
    -   1. Valida que `expression` no sea nula ni esté vacía.
    -   2. Limpia espacios y convierte la cadena a minúsculas.
    -   3. Ejecuta una pasada previa del `Parser` en `validationMode = true` para detectar errores de sintaxis.
    -   4. Devuelve una función lambda que evalúa la expresión limpia para cada `x` recibido.
    */
    public static DoubleUnaryOperator compile(String expression) {
        // Paso 1: Verificar que la cadena de entrada contenga texto
        if (expression == null || expression.trim().isEmpty()) {
            throw new IllegalArgumentException("La expresion no puede estar "
                    + "vacia.");
        }
        // Paso 2: Normalizar la expresión eliminando espacios y pasando a minúsculas
        String cleaned = expression.replace(" ", "").toLowerCase();
        // Paso 3: Validar sintaxis antes de construir el evaluador definitivo
        new Parser(cleaned, 1.0, true).parse();
        // Paso 4: Retornar operador evaluable para cualquier valor real x
        return x -> new Parser(cleaned, x, false).parse();
    }

    private static class Parser {

        private final String text;
        private final double xValue;
        private final boolean validationMode;
        private int pos = -1;
        private int ch;

        /*
        Parser
        - - Recibe:
        -   * `text` (`String`): expresión matemática ya normalizada.
        -   * `xValue` (`double`): valor numérico que tomará la variable `x`.
        -   * `validationMode` (`boolean`): `true` para comprobar solo sintaxis sin evaluar dominio real,
        -     `false` para evaluación numérica completa.
        - - Flujo de datos:
        -   1. Almacena la cadena, el valor de `x` y el modo de ejecución en el estado del analizador.
        */
        Parser(String text, double xValue, boolean validationMode) {
            // Paso 1: Inicializar atributos internos del parser
            this.text = text;
            this.xValue = xValue;
            this.validationMode = validationMode;
        }

        /*
        nextChar
        - - Flujo de datos:
        -   1. Incrementa el cursor `pos` y guarda en `ch` el carácter actual o `-1` si llegó al final.
        */
        private void nextChar() {
            // Paso 1: Avanzar al siguiente carácter o marcar fin de cadena (-1)
            ch = (++pos < text.length()) ? text.charAt(pos) : -1;
        }

        /*
        consume
        - - Recibe:
        -   * `expected` (`int`): código del carácter esperado en la posición actual.
        - - Entrega / Devuelve: `true` si el carácter actual coincide y fue consumido, o `false` en caso contrario.
        - - Flujo de datos:
        -   1. Compara `ch` con `expected`; si coinciden, avanza con `nextChar()` y devuelve `true`.
        -   2. Si no coinciden, devuelve `false` sin mover el cursor.
        */
        private boolean consume(int expected) {
            // Paso 1: Consumir el carácter si coincide con el esperado
            if (ch == expected) {
                nextChar();
                return true;
            }
            // Paso 2: Indicar que no hubo coincidencia
            return false;
        }

        /*
        parse
        - - Entrega / Devuelve: Un `double` con el valor resultante de evaluar la expresión completa.
        - - Flujo de datos:
        -   1. Carga el primer carácter y lanza el análisis desde la regla de menor precedencia (`parseExpression`).
        -   2. Verifica que se haya consumido toda la cadena; si sobran caracteres, lanza `IllegalArgumentException`.
        -   3. Devuelve el resultado calculado.
        */
        double parse() {
            // Paso 1: Leer primer carácter y evaluar la expresión raíz
            nextChar();
            double result = parseExpression();
            // Paso 2: Confirmar que no queden caracteres sin procesar
            if (pos < text.length()) {
                throw new IllegalArgumentException("Caracter inesperado: '" +
                        (char) ch + "' en la posicion " + pos);
            }
            // Paso 3: Retornar resultado final del análisis
            return result;
        }

        /*
        parseExpression
        - - Entrega / Devuelve: Un `double` resultante de evaluar sumas y restas encadenadas.
        - - Flujo de datos:
        -   1. Evalúa el primer término con `parseTerm()`.
        -   2. Mientras encuentre `+` o `-`, acumula sumando o restando el siguiente término.
        -   3. Devuelve el valor acumulado cuando ya no haya más operadores de suma o resta.
        */
        private double parseExpression() {
            // Paso 1: Evaluar primer término
            double x = parseTerm();
            // Paso 2 y 3: Procesar sumas y restas de izquierda a derecha y retornar
            while (true) {
                if (consume('+')) {
                    x += parseTerm();
                } else if (consume('-')) {
                    x -= parseTerm();
                } else {
                    return x;
                }
            }
        }

        /*
        parseTerm
        - - Entrega / Devuelve: Un `double` resultante de evaluar multiplicaciones y divisiones.
        - - Flujo de datos:
        -   1. Evalúa el primer factor con `parseFactor()`.
        -   2. Si encuentra `*`, multiplica por el siguiente factor.
        -   3. Si encuentra `/`, evalúa el divisor; en modo validación retorna `1.0`, y en modo real
        -      comprueba división por cero antes de dividir.
        -   4. Devuelve el resultado cuando terminan los operadores `*` y `/`.
        */
        private double parseTerm() {
            // Paso 1: Evaluar primer factor
            double x = parseFactor();
            // Paso 2, 3 y 4: Procesar multiplicaciones y divisiones y retornar
            while (true) {
                if (consume('*')) {
                    x *= parseFactor();
                } else if (consume('/')) {
                    double divisor = parseFactor();
                    if (validationMode) {
                        x = 1.0;
                    } else {
                        if (divisor == 0.0) {
                            throw new ArithmeticException("Division por cero "
                                    + "al evaluar la expresion.");
                        }
                        x /= divisor;
                    }
                } else {
                    return x;
                }
            }
        }

        /*
        parseFactor
        - - Entrega / Devuelve: Un `double` tras aplicar signos unarios (`+` o `-`) o potencias.
        - - Flujo de datos:
        -   1. Si encuentra signo unario `+` o `-`, llama recursivamente a `parseFactor()` aplicando el signo.
        -   2. En caso contrario, delega a `parsePower()`.
        */
        private double parseFactor() {
            // Paso 1: Manejar signos unarios + y -
            if (consume('+')) {
                return parseFactor();
            }
            if (consume('-')) {
                return -parseFactor();
            }
            // Paso 2: Evaluar potencia o elemento primario
            return parsePower();
        }

        /*
        parsePower
        - - Entrega / Devuelve: Un `double` correspondiente a `base ^ exponente` o solo `base`.
        - - Flujo de datos:
        -   1. Evalúa la base mediante `parsePrimary()`.
        -   2. Si sigue el operador `^`, evalúa el exponente con `parseFactor()` (asociativo a la derecha)
        -      y calcula `Math.pow(base, exponent)` (o `1.0` en modo validación).
        -   3. Si no hay `^`, devuelve directamente `base`.
        */
        private double parsePower() {
            // Paso 1: Obtener base de la potencia
            double base = parsePrimary();
            // Paso 2: Si existe '^', evaluar exponente y aplicar potencia
            if (consume('^')) {
                double exponent = parseFactor();
                return validationMode ? 1.0 : Math.pow(base, exponent);
            }
            // Paso 3: Retornar la base sin potencia
            return base;
        }

        /*
        parsePrimary
        - - Entrega / Devuelve: Un `double` obtenido de un paréntesis, un número literal,
        -   una variable/constante (`x`, `pi`, `e`) o una llamada a función matemática.
        - - Flujo de datos:
        -   1. Si encuentra `(`, evalúa la subexpresión interna y exige el paréntesis de cierre `)`.
        -   2. Si encuentra dígitos o punto decimal, extrae la subcadena numérica y la convierte a `double`.
        -   3. Si encuentra letras, lee el identificador: lo resuelve como `x`, `pi`, `e`, o como una
        -      función `nombre(argumento)` delegando a `applyFunction`.
        -   4. Si el carácter no corresponde a ningún token válido, lanza `IllegalArgumentException`.
        */
        private double parsePrimary() {
            double x;
            int startPos = this.pos;

            // Paso 1: Evaluar subexpresión agrupada entre paréntesis
            if (consume('(')) {
                x = parseExpression();
                if (!consume(')')) {
                    throw new IllegalArgumentException("Falta cerrar un "
                            + "parentesis ')'.");
                }
            // Paso 2: Leer y convertir constante numérica decimal
            } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                while ((ch >= '0' && ch <= '9') || ch == '.') {
                    nextChar();
                }
                String numberStr = text.substring(startPos, this.pos);
                try {
                    x = Double.parseDouble(numberStr);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Numero mal formado: "
                            + numberStr);
                }
            // Paso 3: Leer variable x, constante (pi, e) o función matemática
            } else if (ch >= 'a' && ch <= 'z') {
                while (ch >= 'a' && ch <= 'z') {
                    nextChar();
                }
                String identifier = text.substring(startPos, this.pos);
                if (identifier.equals("x")) {
                    x = xValue;
                } else if (identifier.equals("pi")) {
                    x = Math.PI;
                } else if (identifier.equals("e")) {
                    x = Math.E;
                } else {
                    if (!consume('(')) {
                        throw new IllegalArgumentException("Funcion o "
                                + "identificador desconocido: '" + identifier +
                                "'");
                    }
                    double arg = parseExpression();
                    if (!consume(')')) {
                        throw new IllegalArgumentException("Falta cerrar "
                                + "parentesis en la funcion " + identifier);
                    }
                    x = applyFunction(identifier, arg);
                }
            // Paso 4: Reportar token no reconocido
            } else {
                throw new IllegalArgumentException("Expresion invalida cerca "
                        + "de la posicion " + pos);
            }

            return x;
        }

        /*
        applyFunction
        - - Recibe:
        -   * `name` (`String`): nombre de la función matemática reconocida por el parser.
        -   * `arg` (`double`): valor numérico del argumento dentro de los paréntesis.
        - - Entrega / Devuelve: Un `double` con la evaluación de la función matemática (o `1.0` en modo validación).
        - - Flujo de datos:
        -   1. Si `validationMode` está activo, comprueba únicamente que `name` esté en la lista soportada.
        -   2. En modo real, ejecuta el método equivalente de `java.lang.Math` y devuelve el resultado.
        -   3. Si la función no está soportada, lanza `IllegalArgumentException`.
        */
        private double applyFunction(String name, double arg) {
            // Paso 1: En modo validación, verificar solo que el nombre exista
            if (validationMode) {
                switch (name) {
                    case "sin":
                    case "cos":
                    case "tan":
                    case "asin":
                    case "acos":
                    case "atan":
                    case "exp":
                    case "ln":
                    case "log":
                    case "sqrt":
                    case "abs":
                        return 1.0;
                    default:
                        throw new IllegalArgumentException("Funcion matematica "
                                + "no soportada: " + name);
                }
            }
            // Paso 2 y 3: Evaluar la función matemática correspondiente o lanzar error
            switch (name) {
                case "sin":
                    return Math.sin(arg);
                case "cos":
                    return Math.cos(arg);
                case "tan":
                    return Math.tan(arg);
                case "asin":
                    return Math.asin(arg);
                case "acos":
                    return Math.acos(arg);
                case "atan":
                    return Math.atan(arg);
                case "exp":
                    return Math.exp(arg);
                case "ln":
                    return Math.log(arg);
                case "log":
                    return Math.log10(arg);
                case "sqrt":
                    return Math.sqrt(arg);
                case "abs":
                    return Math.abs(arg);
                default:
                    throw new IllegalArgumentException("Funcion matematica no "
                            + "soportada: " + name);
            }
        }
    }
}