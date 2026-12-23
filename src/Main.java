import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Clase principal del Wordle de Manu Moraira García.
 *
 * - Carga las palabras (de la carpeta actual o de las que lleva el programa).
 * - Muestra el menú: jugar, estadísticas, cómo se juega y salir.
 * - Guarda cada partida en el historial y actualiza las estadísticas.
 *
 * Opciones: --sin-color  desactiva los colores (consolas antiguas).
 */
public class Main {

    /**
     * Si se abre el .jar con doble clic en Windows, Java arranca sin ventana
     * (javaw) y el juego no se ve. En ese caso se vuelve a lanzar dentro de
     * una consola nueva y este proceso termina. Devuelve true si lo ha hecho.
     */
    private static boolean abrirEnConsolaSiHaceFalta(String[] args) {
        String lanzadoCon = ProcessHandle.current().info().command().orElse("").toLowerCase();
        if (!lanzadoCon.endsWith("javaw.exe")) {
            return false;
        }
        for (String arg : args) {
            if (arg.equals("--consola")) {
                return false;
            }
        }
        if (!System.getProperty("os.name", "").toLowerCase().startsWith("windows")) {
            return false;
        }
        try {
            File jar = new File(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (!jar.isFile()) {
                return false;
            }
            File java = new File(System.getProperty("java.home"), "bin" + File.separator + "java.exe");
            StringBuilder extra = new StringBuilder();
            for (String arg : args) {
                extra.append(" \"").append(arg).append('"');
            }
            File lanzador = File.createTempFile("wordle-manu-", ".bat");
            String bat = "@echo off\r\n"
                    + "chcp 65001 >nul\r\n"
                    + "title Wordle - Manu Moraira\r\n"
                    + "\"" + java.getAbsolutePath() + "\" -Dfile.encoding=UTF-8 -jar \"" + jar.getAbsolutePath()
                    + "\" --consola" + extra + "\r\n"
                    + "pause\r\n"
                    + "(goto) 2>nul & del \"%~f0\"\r\n";
            Files.write(lanzador.toPath(), bat.getBytes(StandardCharsets.UTF_8));
            new ProcessBuilder("cmd", "/c", "start", "\"Wordle\"", "cmd", "/c", lanzador.getAbsolutePath()).start();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * La consola clásica de Windows 10 no entiende los colores ANSI si no se
     * activan antes: sin esto se verían códigos raros como "[1;37;40m".
     * Java 11 no puede hacerlo por sí mismo, así que se lo pide a PowerShell,
     * que comparte la misma consola. Devuelve false si no se ha podido
     * (entonces el juego se muestra sin colores).
     */
    private static boolean activarColoresEnWindows() {
        if (!System.getProperty("os.name", "").toLowerCase().startsWith("windows")) {
            return true;
        }
        if (System.getenv("WT_SESSION") != null || System.getenv("TERM") != null) {
            return true; // Windows Terminal, Git Bash, VS Code...: ya entienden los colores
        }
        if (System.console() == null) {
            return true; // la salida va a un fichero o a otro programa
        }
        String script = "$s='[DllImport(\"kernel32.dll\")] public static extern IntPtr GetStdHandle(int h);"
                + "[DllImport(\"kernel32.dll\")] public static extern bool GetConsoleMode(IntPtr h, out int m);"
                + "[DllImport(\"kernel32.dll\")] public static extern bool SetConsoleMode(IntPtr h, int m);';"
                + "$k=Add-Type -MemberDefinition $s -Name Consola -Namespace Wordle -PassThru;"
                + "$h=$k::GetStdHandle(-11); $m=0;"
                + "if (-not $k::GetConsoleMode($h, [ref]$m)) { exit 1 };"
                + "if (-not $k::SetConsoleMode($h, ($m -bor 4))) { exit 1 }; exit 0";
        try {
            Process ps = new ProcessBuilder("powershell", "-NoProfile", "-NonInteractive", "-EncodedCommand",
                    Base64.getEncoder().encodeToString(script.getBytes(StandardCharsets.UTF_16LE)))
                    .redirectInput(ProcessBuilder.Redirect.INHERIT)
                    .redirectOutput(ProcessBuilder.Redirect.INHERIT)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            return ps.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static void main(String[] args) {
        if (abrirEnConsolaSiHaceFalta(args)) {
            return;
        }
        for (String arg : args) {
            if (arg.equalsIgnoreCase("--sin-color") || arg.equalsIgnoreCase("--no-color")) {
                WordleFeedback.setColores(false);
            }
        }
        if (System.getenv("NO_COLOR") != null) {
            WordleFeedback.setColores(false);
        }
        if (WordleFeedback.hayColores() && !activarColoresEnWindows()) {
            WordleFeedback.setColores(false);
        }

        WordleFileManager ficheros = new WordleFileManager();
        List<String> palabras;
        try {
            palabras = ficheros.cargarPalabras();
        } catch (IOException e) {
            System.out.println("No se pudo cargar la lista de palabras: " + e.getMessage());
            return;
        }
        if (palabras.isEmpty()) {
            System.out.println("La lista de palabras está vacía.");
            return;
        }

        Estadisticas estadisticas = Estadisticas.cargar(ficheros.getFicheroEstadisticas(), WordleGame.MAX_INTENTOS);
        Scanner entrada = new Scanner(System.in);
        Random azar = new Random();

        titulo(palabras.size());
        while (true) {
            System.out.println("  1) Jugar   2) Estadísticas   3) Cómo se juega   4) Salir");
            System.out.print("  Elige una opción > ");
            if (!entrada.hasNextLine()) break;
            String opcion = entrada.nextLine().trim();

            if (opcion.equals("1") || opcion.isEmpty()) {
                WordleGame partida = new WordleGame(palabras, azar);
                partida.jugar(entrada);
                estadisticas.registrar(partida.haGanado(), partida.getIntentosUsados());
                try {
                    ficheros.guardarPartida(partida.resumenParaHistorial());
                    estadisticas.guardar(ficheros.getFicheroEstadisticas());
                } catch (IOException e) {
                    System.out.println("  No se pudo guardar la partida: " + e.getMessage());
                }
                System.out.println(estadisticas.resumen());
            } else if (opcion.equals("2")) {
                System.out.println();
                System.out.println(estadisticas.resumen());
                System.out.println("  Historial guardado en: " + ficheros.getFicheroPartidas() + "\n");
            } else if (opcion.equals("3")) {
                instrucciones();
            } else if (opcion.equals("4") || opcion.equalsIgnoreCase("salir")) {
                break;
            } else {
                System.out.println("  Opción no válida.\n");
            }
        }
        System.out.println("\n  ¡Hasta la próxima!\n");
    }

    private static void titulo(int numPalabras) {
        System.out.println();
        System.out.println(WordleFeedback.color(WordleFeedback.ANSI_VERDE, "  +--------------------------------------+"));
        System.out.println(WordleFeedback.color(WordleFeedback.ANSI_VERDE, "  |   W O R D L E   ·   Manu Moraira     |"));
        System.out.println(WordleFeedback.color(WordleFeedback.ANSI_VERDE, "  +--------------------------------------+"));
        System.out.println("  " + numPalabras + (numPalabras == 1 ? " palabra posible" : " palabras posibles") + ". ¡Suerte!\n");
    }

    private static void instrucciones() {
        WordleFeedback.Estado v = WordleFeedback.Estado.VERDE;
        WordleFeedback.Estado a = WordleFeedback.Estado.AMARILLO;
        WordleFeedback.Estado g = WordleFeedback.Estado.GRIS;
        System.out.println();
        System.out.println("  Adivina la palabra secreta de 5 letras en 6 intentos.");
        System.out.println("  Después de cada intento, las letras cambian de color:\n");
        System.out.println(WordleFeedback.pintarFila("GATOS", new WordleFeedback.Estado[] { v, g, g, g, g }) + "  la G está en su sitio");
        System.out.println(WordleFeedback.pintarFila("PERRO", new WordleFeedback.Estado[] { g, g, a, g, g }) + "  hay una R, pero en otro sitio");
        System.out.println(WordleFeedback.pintarFila("NUBES", new WordleFeedback.Estado[] { g, g, g, g, g }) + "  ninguna de estas letras está");
        System.out.println();
        System.out.println("  Las tildes no cuentan (CAMIÓN = CAMION) y la Ñ es una letra más.");
        if (!WordleFeedback.hayColores()) {
            System.out.println("  Sin colores: [A] en su sitio · (A) en otro sitio · ·A· no está.");
        }
        System.out.println();
    }
}
