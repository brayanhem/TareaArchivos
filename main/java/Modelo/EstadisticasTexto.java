package Modelo;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

/**
 * EJERCICIO 2 – Estadísticas de Texto
 *
 * Lee un archivo .txt línea por línea con BufferedReader y
 * calcula el total de líneas, palabras y caracteres.
 * No contiene nada de interfaz gráfica.
 */
public class EstadisticasTexto {

    // Total de líneas que tiene el archivo
    private int totalLineas;

    // Total de palabras encontradas en el archivo
    private int totalPalabras;

    // Total de caracteres (sin contar los saltos de línea)
    private int totalCaracteres;

    // Nombre del archivo analizado
    private String nombreArchivo;

    public EstadisticasTexto() {
        this.totalLineas     = 0;
        this.totalPalabras   = 0;
        this.totalCaracteres = 0;
        this.nombreArchivo   = "";
    }

    /**
     * Analiza el archivo recibido y guarda las estadísticas internamente.
     * Después de llamar este método se pueden leer los resultados con los getters.
     *
     * @param archivo  Archivo .txt a analizar.
     * @throws IOException Si ocurre un error al leer.
     */
    public void analizarArchivo(File archivo) throws IOException {
        // Reiniciar contadores antes de analizar un nuevo archivo
        totalLineas     = 0;
        totalPalabras   = 0;
        totalCaracteres = 0;
        nombreArchivo   = archivo.getName();

        // BufferedReader envuelve FileReader para leer de forma eficiente línea a línea
        try (BufferedReader lectorLineas = new BufferedReader(new FileReader(archivo))) {

            // Variable que guarda la línea que se acaba de leer
            String lineaActual;

            // readLine() devuelve null cuando llega al final del archivo
            while ((lineaActual = lectorLineas.readLine()) != null) {

                totalLineas++;

                // Sumar los caracteres de esta línea (sin el salto de línea)
                totalCaracteres += lineaActual.length();

                // Contar palabras solo si la línea no está vacía
                // trim() quita espacios al inicio y al final
                // split("\\s+") divide por uno o más espacios o tabulaciones
                String lineaSinEspacios = lineaActual.trim();
                if (!lineaSinEspacios.isEmpty()) {
                    String[] arregloPalabras = lineaSinEspacios.split("\\s+");
                    totalPalabras += arregloPalabras.length;
                }
            }
        }
    }

    // ── Getters ───────────────────────────────────────────────────────────

    public int    getTotalLineas()     { return totalLineas;     }
    public int    getTotalPalabras()   { return totalPalabras;   }
    public int    getTotalCaracteres() { return totalCaracteres; }
    public String getNombreArchivo()   { return nombreArchivo;   }
}