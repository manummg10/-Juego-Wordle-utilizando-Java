import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/**
 * Pruebas automáticas sin librerías externas.
 * Se ejecutan con:  java -cp out PruebasWordle   (ver README).
 */
public class PruebasWordle {

    private static int pasadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) throws Exception {
        pruebasDeColores();
        pruebasDeNormalizacion();
        pruebasDePartida();
        pruebasDeEstadisticas();
        pruebasDeFicheros();

        System.out.println();
        System.out.println(pasadas + " pruebas correctas, " + fallidas + " fallidas.");
        if (fallidas > 0) System.exit(1);
    }

    private static void pruebasDeColores() {
        comprobar("acierto total", "VVVVV", pista("GATOS", "GATOS"));
        comprobar("ninguna letra", "GGGGG", pista("LUNES", "PATIO"));
        comprobar("letras descolocadas", "AAAAA", pista("TOSGA", "GATOS"));
        // Letras repetidas: la secreta solo tiene una R, así que solo una R puntúa.
        comprobar("repetida: una en su sitio y otra sobra", "GGVGG", pista("ARRRA", "PERDO"));
        comprobar("repetida: PERRO contra CARRO", "GGVVV", pista("PERRO", "CARRO"));
        comprobar("repetida: dos A cuando la secreta tiene una", "AGGGG", pista("AMAAN", "SALTO"));
        comprobar("repetida: verde tiene prioridad sobre amarillo", "GGGGV", pista("EEEEE", "CASTE"));
        comprobar("repetida: tres E cuando la secreta tiene una", "AAGGG", pista("TEEPE", "ESTAR"));
    }

    private static void pruebasDeNormalizacion() {
        comprobar("quita tildes", "CAMION", WordleFileManager.normalizar("camión"));
        comprobar("respeta la ñ", "NIÑOS", WordleFileManager.normalizar("niños"));
        comprobar("quita diéresis y espacios", "PINGU", WordleFileManager.normalizar("  pingü "));
        comprobar("valida 5 letras", "true", String.valueOf(WordleFileManager.esPalabraValida("PERRO")));
        comprobar("rechaza números", "false", String.valueOf(WordleFileManager.esPalabraValida("PERR0")));
        comprobar("rechaza 6 letras", "false", String.valueOf(WordleFileManager.esPalabraValida("PERROS")));
    }

    private static void pruebasDePartida() {
        WordleGame p = new WordleGame("verde");
        p.intentar("RATON");
        comprobar("no termina tras fallar", "false", String.valueOf(p.haTerminado()));
        comprobar("teclado: R amarilla", "AMARILLO", String.valueOf(p.getTeclado().get('R')));
        p.intentar("VERDE");
        comprobar("gana al acertar", "true", String.valueOf(p.haGanado()));
        comprobar("cuenta el intento ganador", "2", String.valueOf(p.getIntentosUsados()));
        comprobar("teclado: verde gana a amarillo", "VERDE", String.valueOf(p.getTeclado().get('R')));
        comprobar("el historial incluye el intento ganador", "true", String.valueOf(p.resumenParaHistorial().contains("VERDE  🟩🟩🟩🟩🟩")));

        WordleGame q = new WordleGame("MUNDO");
        for (String w : Arrays.asList("GATOS", "PERRO", "NUBES", "LIBRO", "PLAZA", "CIELO")) q.intentar(w);
        comprobar("pierde tras 6 intentos", "true", String.valueOf(q.haTerminado() && !q.haGanado()));

        WordleGame r = new WordleGame("MUNDO");
        r.rendirse();
        comprobar("rendirse termina la partida", "true", String.valueOf(r.haTerminado() && !r.haGanado()));
    }

    private static void pruebasDeEstadisticas() throws Exception {
        Estadisticas e = new Estadisticas(6);
        e.registrar(true, 3);
        e.registrar(true, 4);
        e.registrar(false, 6);
        e.registrar(true, 3);
        comprobar("jugadas", "4", String.valueOf(e.getJugadas()));
        comprobar("porcentaje", "75", String.valueOf(e.porcentajeVictorias()));
        comprobar("racha actual", "1", String.valueOf(e.getRachaActual()));
        comprobar("mejor racha", "2", String.valueOf(e.getMejorRacha()));
        comprobar("distribución", "[0, 0, 2, 1, 0, 0]", Arrays.toString(e.getDistribucion()));

        Path tmp = Files.createTempDirectory("wordle-pruebas");
        Path fichero = tmp.resolve("estadisticas.properties");
        e.guardar(fichero);
        Estadisticas leida = Estadisticas.cargar(fichero, 6);
        comprobar("guardar y cargar", Arrays.toString(e.getDistribucion()) + e.getMejorRacha(),
                Arrays.toString(leida.getDistribucion()) + leida.getMejorRacha());
    }

    private static void pruebasDeFicheros() throws Exception {
        List<String> palabras = new WordleFileManager().cargarPalabras();
        comprobar("carga muchas palabras", "true", String.valueOf(palabras.size() > 400));
        comprobar("todas tienen 5 letras", "true", String.valueOf(palabras.stream().allMatch(WordleFileManager::esPalabraValida)));
        comprobar("sin repetidas", String.valueOf(palabras.size()), String.valueOf(palabras.stream().distinct().count()));

        Path tmp = Files.createTempDirectory("wordle-pruebas");
        WordleFileManager f = new WordleFileManager(tmp.resolve("datos"));
        f.guardarPartida("uno\n");
        f.guardarPartida("dos\n");
        comprobar("el historial se acumula", "uno\ndos\n", Files.readString(f.getFicheroPartidas()));
    }

    /** Convierte la pista en texto: V verde, A amarillo, G gris. */
    private static String pista(String intento, String secreta) {
        StringBuilder sb = new StringBuilder();
        for (WordleFeedback.Estado e : WordleFeedback.evaluar(intento, secreta)) sb.append(e.name().charAt(0));
        return sb.toString();
    }

    private static void comprobar(String nombre, String esperado, String obtenido) {
        if (esperado.equals(obtenido)) {
            pasadas++;
            System.out.println("  ok   " + nombre);
        } else {
            fallidas++;
            System.out.println("  FALLO " + nombre + ": esperaba " + esperado + " y salió " + obtenido);
        }
    }
}
