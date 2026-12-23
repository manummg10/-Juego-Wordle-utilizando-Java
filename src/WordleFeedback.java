import java.util.HashMap;
import java.util.Map;

/**
 * Clase WordleFeedback: calcula y pinta la pista de cada intento.
 *
 * - Compara la palabra del jugador con la secreta en dos pasadas, para que las
 *   letras repetidas se marquen bien (si la secreta tiene una sola A, solo una
 *   A del intento puede salir verde o amarilla).
 * - Pinta el tablero y el teclado con colores ANSI (se pueden desactivar).
 */
public class WordleFeedback {

    /** Resultado de cada letra de un intento. */
    public enum Estado { VERDE, AMARILLO, GRIS }

    // Códigos ANSI: texto en negrita sobre fondo de color.
    public static final String ANSI_RESET = "\u001B[0m";
    private static final String FONDO_VERDE = "\u001B[1;30;42m";
    private static final String FONDO_AMARILLO = "\u001B[1;30;43m";
    private static final String FONDO_GRIS = "\u001B[1;37;100m";
    private static final String FONDO_VACIO = "\u001B[1;37;40m";
    public static final String ANSI_VERDE = "\u001B[32m";
    public static final String ANSI_ROJO = "\u001B[31m";
    public static final String ANSI_AMARILLO = "\u001B[33m";

    private static final String[] FILAS_TECLADO = { "QWERTYUIOP", "ASDFGHJKLÑ", "ZXCVBNM" };

    private static boolean colores = true;

    private WordleFeedback() { }

    public static void setColores(boolean activar) {
        colores = activar;
    }

    public static boolean hayColores() {
        return colores;
    }

    /**
     * Evalúa un intento contra la palabra secreta.
     *
     * Primera pasada: marca las letras en su sitio (verde) y cuenta las letras
     * de la secreta que quedan sin emparejar.
     * Segunda pasada: una letra mal colocada es amarilla solo si aún queda
     * alguna sin emparejar; si no, es gris.
     */
    public static Estado[] evaluar(String intento, String secreta) {
        int n = secreta.length();
        Estado[] resultado = new Estado[n];
        Map<Character, Integer> pendientes = new HashMap<>();

        for (int i = 0; i < n; i++) {
            if (intento.charAt(i) == secreta.charAt(i)) {
                resultado[i] = Estado.VERDE;
            } else {
                pendientes.merge(secreta.charAt(i), 1, Integer::sum);
            }
        }
        for (int i = 0; i < n; i++) {
            if (resultado[i] == Estado.VERDE) continue;
            char letra = intento.charAt(i);
            int quedan = pendientes.getOrDefault(letra, 0);
            if (quedan > 0) {
                resultado[i] = Estado.AMARILLO;
                pendientes.put(letra, quedan - 1);
            } else {
                resultado[i] = Estado.GRIS;
            }
        }
        return resultado;
    }

    /** Pinta una fila del tablero: cada letra en una casilla de color. */
    public static String pintarFila(String intento, Estado[] estados) {
        StringBuilder sb = new StringBuilder("   ");
        for (int i = 0; i < intento.length(); i++) {
            char letra = intento.charAt(i);
            if (colores) {
                sb.append(fondo(estados[i])).append(' ').append(letra).append(' ').append(ANSI_RESET).append(' ');
            } else {
                // Sin colores: [A] en su sitio, (A) en otro sitio, ·A· no está.
                switch (estados[i]) {
                    case VERDE: sb.append('[').append(letra).append(']'); break;
                    case AMARILLO: sb.append('(').append(letra).append(')'); break;
                    default: sb.append('·').append(letra).append('·'); break;
                }
                sb.append(' ');
            }
        }
        return sb.toString();
    }

    /** Pinta una fila vacía del tablero (intentos que quedan). */
    public static String pintarFilaVacia(int longitud) {
        StringBuilder sb = new StringBuilder("   ");
        for (int i = 0; i < longitud; i++) {
            sb.append(colores ? FONDO_VACIO + " _ " + ANSI_RESET + " " : " _  ");
        }
        return sb.toString();
    }

    /**
     * Pinta el teclado con el mejor estado conocido de cada letra
     * (verde gana a amarillo, y amarillo a gris).
     */
    public static String pintarTeclado(Map<Character, Estado> letras) {
        StringBuilder sb = new StringBuilder();
        String[] sangria = { "  ", "   ", "     " };
        for (int f = 0; f < FILAS_TECLADO.length; f++) {
            sb.append(sangria[f]);
            for (char letra : FILAS_TECLADO[f].toCharArray()) {
                Estado e = letras.get(letra);
                if (!colores) {
                    sb.append(e == null ? " " + letra + " "
                            : e == Estado.VERDE ? "[" + letra + "]"
                            : e == Estado.AMARILLO ? "(" + letra + ")"
                            : "·" + letra + "·");
                } else if (e == null) {
                    sb.append(' ').append(letra).append(' ');
                } else {
                    sb.append(fondo(e)).append(' ').append(letra).append(' ').append(ANSI_RESET);
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    /** Fila de emojis para compartir el resultado sin desvelar la palabra. */
    public static String emojis(Estado[] estados) {
        StringBuilder sb = new StringBuilder();
        for (Estado e : estados) {
            sb.append(e == Estado.VERDE ? "🟩" : e == Estado.AMARILLO ? "🟨" : "⬛");
        }
        return sb.toString();
    }

    /** Texto en un color (o sin color si están desactivados). */
    public static String color(String codigo, String texto) {
        return colores ? codigo + texto + ANSI_RESET : texto;
    }

    private static String fondo(Estado e) {
        switch (e) {
            case VERDE: return FONDO_VERDE;
            case AMARILLO: return FONDO_AMARILLO;
            default: return FONDO_GRIS;
        }
    }
}
