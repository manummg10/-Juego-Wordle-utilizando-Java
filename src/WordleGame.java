import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

/**
 * Clase WordleGame: una partida.
 *
 * - Elige una palabra secreta al azar de la lista.
 * - Pide intentos de 5 letras (se aceptan tildes, que se quitan solas).
 * - Muestra el tablero y el teclado con colores después de cada intento.
 * - Al terminar, deja el resultado listo para las estadísticas y el historial.
 */
public class WordleGame {

    public static final int MAX_INTENTOS = 6;

    private final String secreta;
    private final List<String> intentos = new ArrayList<>();
    private final List<WordleFeedback.Estado[]> pistas = new ArrayList<>();
    private final Map<Character, WordleFeedback.Estado> teclado = new HashMap<>();
    private boolean rendido;

    public WordleGame(List<String> palabras, Random azar) {
        if (palabras.isEmpty()) {
            throw new IllegalArgumentException("La lista de palabras está vacía.");
        }
        this.secreta = palabras.get(azar.nextInt(palabras.size()));
    }

    /** Constructor con palabra fija (para las pruebas). */
    public WordleGame(String secreta) {
        this.secreta = WordleFileManager.normalizar(secreta);
    }

    public String getSecreta() { return secreta; }
    public int getIntentosUsados() { return intentos.size(); }
    public Map<Character, WordleFeedback.Estado> getTeclado() { return new HashMap<>(teclado); }

    public boolean haGanado() {
        return !intentos.isEmpty() && intentos.get(intentos.size() - 1).equals(secreta);
    }

    public boolean haTerminado() {
        return rendido || haGanado() || intentos.size() >= MAX_INTENTOS;
    }

    /** El jugador abandona: la partida cuenta como perdida. */
    public void rendirse() {
        rendido = true;
    }

    /**
     * Registra un intento ya validado y devuelve su pista.
     * El teclado guarda el mejor estado visto de cada letra.
     */
    public WordleFeedback.Estado[] intentar(String palabra) {
        if (haTerminado()) {
            throw new IllegalStateException("La partida ya ha terminado.");
        }
        WordleFeedback.Estado[] pista = WordleFeedback.evaluar(palabra, secreta);
        intentos.add(palabra);
        pistas.add(pista);
        for (int i = 0; i < palabra.length(); i++) {
            char letra = palabra.charAt(i);
            WordleFeedback.Estado previo = teclado.get(letra);
            if (previo == null || pista[i].ordinal() < previo.ordinal()) {
                teclado.put(letra, pista[i]);
            }
        }
        return pista;
    }

    /** Bucle de la partida por consola. */
    public void jugar(Scanner entrada) {
        System.out.println();
        System.out.println(WordleFeedback.color(WordleFeedback.ANSI_AMARILLO,
                "  Adivina la palabra de 5 letras. Tienes " + MAX_INTENTOS + " intentos."));
        System.out.println("  Escribe /rendirse para ver la solución.");
        pintarTablero();

        while (!haTerminado()) {
            String palabra = pedirIntento(entrada);
            if (palabra == null) {
                rendirse();
                break;
            }
            intentar(palabra);
            pintarTablero();
        }

        System.out.println("  ==============================");
        if (haGanado()) {
            String[] frases = { "¡Genial!", "¡Magnífico!", "¡Impresionante!", "¡Muy bien!", "¡Bien!", "¡Por los pelos!" };
            int n = getIntentosUsados();
            System.out.println(WordleFeedback.color(WordleFeedback.ANSI_VERDE,
                    "  " + frases[n - 1] + " Has acertado " + secreta + " en " + n + (n == 1 ? " intento." : " intentos.")));
        } else {
            System.out.println(WordleFeedback.color(WordleFeedback.ANSI_ROJO, "  ¡Has perdido! La palabra era: " + secreta));
        }
        System.out.println("  ==============================\n");
        System.out.println("  Para compartir:");
        System.out.println(resultadoParaCompartir());
    }

    private String pedirIntento(Scanner entrada) {
        while (true) {
            System.out.print("  Intento " + (intentos.size() + 1) + "/" + MAX_INTENTOS + " > ");
            if (!entrada.hasNextLine()) return null;
            String texto = entrada.nextLine();
            if (texto.trim().equalsIgnoreCase("/rendirse")) return null;
            String palabra = WordleFileManager.normalizar(texto);
            if (palabra.length() != WordleFileManager.LONGITUD) {
                System.out.println(WordleFeedback.color(WordleFeedback.ANSI_ROJO, "  La palabra debe tener 5 letras."));
            } else if (!WordleFileManager.esPalabraValida(palabra)) {
                System.out.println(WordleFeedback.color(WordleFeedback.ANSI_ROJO, "  Usa solo letras (sin números ni símbolos)."));
            } else if (intentos.contains(palabra)) {
                System.out.println(WordleFeedback.color(WordleFeedback.ANSI_ROJO, "  Ya has probado esa palabra."));
            } else {
                return palabra;
            }
        }
    }

    private void pintarTablero() {
        System.out.println();
        for (int i = 0; i < MAX_INTENTOS; i++) {
            if (i < intentos.size()) {
                System.out.println(WordleFeedback.pintarFila(intentos.get(i), pistas.get(i)));
            } else {
                System.out.println(WordleFeedback.pintarFilaVacia(WordleFileManager.LONGITUD));
            }
        }
        System.out.println();
        System.out.print(WordleFeedback.pintarTeclado(teclado));
        System.out.println();
    }

    /** Cuadrícula de emojis, como la que se comparte en redes. */
    public String resultadoParaCompartir() {
        StringBuilder sb = new StringBuilder();
        sb.append("  Wordle de Manu ").append(haGanado() ? getIntentosUsados() : "X").append('/').append(MAX_INTENTOS).append('\n');
        for (WordleFeedback.Estado[] pista : pistas) {
            sb.append("  ").append(WordleFeedback.emojis(pista)).append('\n');
        }
        return sb.toString();
    }

    /** Texto que se añade al historial de partidas (sin colores). */
    public String resumenParaHistorial() {
        StringBuilder sb = new StringBuilder("==============================\n");
        sb.append("Fecha: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append('\n');
        sb.append("Intentos:\n");
        for (int i = 0; i < intentos.size(); i++) {
            sb.append("  ").append(intentos.get(i)).append("  ").append(WordleFeedback.emojis(pistas.get(i))).append('\n');
        }
        String resultado = haGanado() ? "Ganada en " + getIntentosUsados() + " intentos"
                : rendido ? "Abandonada" : "Perdida";
        sb.append("Resultado: ").append(resultado).append('\n');
        sb.append("Palabra secreta: ").append(secreta).append("\n\n");
        return sb.toString();
    }
}
