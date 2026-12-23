import java.io.IOException;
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

    public static void main(String[] args) {
        for (String arg : args) {
            if (arg.equalsIgnoreCase("--sin-color") || arg.equalsIgnoreCase("--no-color")) {
                WordleFeedback.setColores(false);
            }
        }
        if (System.getenv("NO_COLOR") != null) {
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
