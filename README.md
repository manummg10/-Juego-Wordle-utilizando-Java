# Wordle en Java

Juego de adivinar palabras de 5 letras para la consola, hecho en Java como trabajo de Programación y mejorado después.

![Partida en la consola](docs/captura.jpg)

## Cómo jugar

1. Necesitas **Java 11 o superior** (`java -version`).
2. Descarga `WordleManu.jar` desde la sección **Releases** de este repositorio.
3. Ejecútalo:
   - **Windows:** doble clic en `WordleManu.jar`. El juego se abre solo en una ventana de consola con colores. Si el doble clic abre otro programa (un descompresor, por ejemplo), usa `jugar.bat` o elige *Abrir con → Java(TM) Platform SE binary*.
   - **macOS / Linux:** `sh jugar.sh`
   - O directamente: `java -jar WordleManu.jar`

Si tu consola no muestra colores, usa `java -jar WordleManu.jar --sin-color`: las letras se marcan como `[A]` (en su sitio), `(A)` (en otro sitio) y `·A·` (no está).

## Qué hace

- **502 palabras** en español. Las tildes no cuentan (CAMIÓN = CAMION) y la Ñ es una letra más.
- **Tablero y teclado de colores** después de cada intento, con las letras ya usadas.
- **Pista correcta con letras repetidas:** si la palabra secreta tiene una sola R, solo una R del intento puede salir verde o amarilla.
- **Menú:** jugar, estadísticas, cómo se juega y salir. Con `/rendirse` ves la solución.
- **Estadísticas guardadas** entre partidas: jugadas, porcentaje de victorias, racha, mejor racha y en qué intento aciertas.
- **Historial** de cada partida en `~/.wordle-manu/partidas.txt`, con la cuadrícula de emojis para compartir.
- **Tu propia lista:** si hay un `palabras.txt` en la carpeta desde la que lanzas el juego, se usa esa en lugar de la incluida.

## Estructura

| Clase | Qué hace |
| --- | --- |
| `Main` | Menú, carga de palabras y guardado de cada partida |
| `WordleGame` | Una partida: intentos, tablero, teclado y resultado |
| `WordleFeedback` | Calcula la pista (verde, amarillo, gris) y pinta con colores ANSI |
| `WordleFileManager` | Lee la lista de palabras y guarda el historial |
| `Estadisticas` | Rachas y distribución de aciertos, guardadas en un `.properties` |
| `test/PruebasWordle` | 32 pruebas automáticas sin librerías externas |

## Compilar y probar

```sh
# Compilar
mkdir out
javac --release 11 -encoding UTF-8 -d out src/*.java
cp src/palabras.txt out/

# Crear el .jar
echo "Main-Class: Main" > manifest.txt
jar cfm WordleManu.jar manifest.txt -C out .

# Pruebas
javac --release 11 -encoding UTF-8 -d out src/*.java test/*.java
java -cp out PruebasWordle
```

En Eclipse: importa la carpeta como proyecto Java, marca `src` como carpeta de código y ejecuta `Main`.

---

Creado por [Manu Moraira García](https://www.linkedin.com/in/manumorairagarcia/).
