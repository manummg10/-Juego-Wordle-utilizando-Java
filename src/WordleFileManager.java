import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Clase WordleFileManager: lectura y escritura de ficheros.
 *
 * - Carga la lista de palabras: primero busca un "palabras.txt" en la carpeta
 *   desde la que se ejecuta el juego (así puedes usar tu propia lista) y, si no
 *   existe, usa la que va dentro del programa. Ya no hay rutas fijas de un PC.
 * - Guarda el historial de partidas y las estadísticas en una carpeta
 *   ".wordle-manu" dentro de la carpeta del usuario.
 */
public class WordleFileManager {

    public static final int LONGITUD = 5;
    private static final String FICHERO_PALABRAS = "palabras.txt";

    private final Path carpetaDatos;

    public WordleFileManager() {
        this(Paths.get(System.getProperty("user.home"), ".wordle-manu"));
    }

    /** Constructor con carpeta de datos propia (útil para las pruebas). */
    public WordleFileManager(Path carpetaDatos) {
        this.carpetaDatos = carpetaDatos;
    }

    public Path getFicheroPartidas() {
        return carpetaDatos.resolve("partidas.txt");
    }

    public Path getFicheroEstadisticas() {
        return carpetaDatos.resolve("estadisticas.properties");
    }

    /**
     * Carga las palabras válidas de 5 letras, normalizadas y sin repetir.
     *
     * @throws IOException si no se encuentra ninguna lista de palabras.
     */
    public List<String> cargarPalabras() throws IOException {
        Path local = Paths.get(FICHERO_PALABRAS);
        if (Files.isRegularFile(local)) {
            try (BufferedReader lector = Files.newBufferedReader(local, StandardCharsets.UTF_8)) {
                return leerPalabras(lector);
            }
        }
        try (InputStream recurso = WordleFileManager.class.getResourceAsStream("/" + FICHERO_PALABRAS)) {
            if (recurso == null) {
                throw new IOException("No se encontró " + FICHERO_PALABRAS + " ni en la carpeta actual ni dentro del programa.");
            }
            return leerPalabras(new BufferedReader(new InputStreamReader(recurso, StandardCharsets.UTF_8)));
        }
    }

    private List<String> leerPalabras(BufferedReader lector) throws IOException {
        Set<String> palabras = new LinkedHashSet<>();
        String linea;
        while ((linea = lector.readLine()) != null) {
            String palabra = normalizar(linea);
            if (esPalabraValida(palabra)) {
                palabras.add(palabra);
            }
        }
        return new ArrayList<>(palabras);
    }

    /**
     * Pasa a mayúsculas y quita tildes y diéresis (Á→A, Ü→U), pero respeta la Ñ.
     */
    public static String normalizar(String texto) {
        String limpio = texto.replace("\uFEFF", "").trim().toUpperCase().replace("Ñ", "\u0000");
        limpio = Normalizer.normalize(limpio, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return limpio.replace("\u0000", "Ñ");
    }

    /** Una palabra es válida si tiene 5 letras de la A a la Z o la Ñ. */
    public static boolean esPalabraValida(String palabra) {
        return palabra.length() == LONGITUD && palabra.matches("[A-ZÑ]+");
    }

    /** Añade una partida al historial (se crea la carpeta si no existe). */
    public void guardarPartida(String texto) throws IOException {
        Files.createDirectories(carpetaDatos);
        try (Writer escritor = Files.newBufferedWriter(getFicheroPartidas(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            escritor.write(texto);
        }
    }
}
