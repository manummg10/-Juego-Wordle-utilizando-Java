import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Clase Estadisticas: partidas jugadas, victorias, rachas y en qué intento
 * se acierta. Se guardan en un fichero .properties entre partidas.
 */
public class Estadisticas {

    private int jugadas;
    private int ganadas;
    private int rachaActual;
    private int mejorRacha;
    private final int[] distribucion; // distribucion[i] = victorias en el intento i+1

    public Estadisticas(int maxIntentos) {
        distribucion = new int[maxIntentos];
    }

    public void registrar(boolean ganada, int intentos) {
        jugadas++;
        if (ganada) {
            ganadas++;
            rachaActual++;
            mejorRacha = Math.max(mejorRacha, rachaActual);
            distribucion[intentos - 1]++;
        } else {
            rachaActual = 0;
        }
    }

    public int getJugadas() { return jugadas; }
    public int getGanadas() { return ganadas; }
    public int getRachaActual() { return rachaActual; }
    public int getMejorRacha() { return mejorRacha; }
    public int[] getDistribucion() { return distribucion.clone(); }

    public int porcentajeVictorias() {
        return jugadas == 0 ? 0 : Math.round(ganadas * 100f / jugadas);
    }

    /** Lee las estadísticas del fichero; si no existe, empiezan a cero. */
    public static Estadisticas cargar(Path fichero, int maxIntentos) {
        Estadisticas e = new Estadisticas(maxIntentos);
        if (!Files.isRegularFile(fichero)) return e;
        Properties p = new Properties();
        try (Reader lector = Files.newBufferedReader(fichero, StandardCharsets.UTF_8)) {
            p.load(lector);
            e.jugadas = entero(p, "jugadas");
            e.ganadas = entero(p, "ganadas");
            e.rachaActual = entero(p, "rachaActual");
            e.mejorRacha = entero(p, "mejorRacha");
            for (int i = 0; i < maxIntentos; i++) {
                e.distribucion[i] = entero(p, "intento" + (i + 1));
            }
        } catch (IOException ex) {
            // Fichero dañado: se empieza de cero en lugar de romper el juego.
        }
        return e;
    }

    public void guardar(Path fichero) throws IOException {
        Properties p = new Properties();
        p.setProperty("jugadas", String.valueOf(jugadas));
        p.setProperty("ganadas", String.valueOf(ganadas));
        p.setProperty("rachaActual", String.valueOf(rachaActual));
        p.setProperty("mejorRacha", String.valueOf(mejorRacha));
        for (int i = 0; i < distribucion.length; i++) {
            p.setProperty("intento" + (i + 1), String.valueOf(distribucion[i]));
        }
        Files.createDirectories(fichero.getParent());
        try (Writer escritor = Files.newBufferedWriter(fichero, StandardCharsets.UTF_8)) {
            p.store(escritor, "Estadísticas del Wordle de Manu Moraira");
        }
    }

    /** Resumen con una barra por cada intento. */
    public String resumen() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  Jugadas: %d   Victorias: %d%%   Racha: %d   Mejor racha: %d%n",
                jugadas, porcentajeVictorias(), rachaActual, mejorRacha));
        sb.append("\n  Aciertos por intento:\n");
        int max = 1;
        for (int v : distribucion) max = Math.max(max, v);
        for (int i = 0; i < distribucion.length; i++) {
            int largo = Math.round(distribucion[i] * 24f / max);
            String barra = "█".repeat(largo);
            sb.append(String.format("  %d │ %s %d%n", i + 1, barra, distribucion[i]));
        }
        return sb.toString();
    }

    private static int entero(Properties p, String clave) {
        try {
            return Integer.parseInt(p.getProperty(clave, "0").trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
