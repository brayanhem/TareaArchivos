package Modelo;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

/**
 * EJERCICIO 3 – Visualizador CSV
 *
 * Lee un archivo .csv con BufferedReader, separa columnas con String.split(",")
 * y almacena los datos en un ArrayList de filas.
 * No contiene nada de interfaz gráfica.
 */
public class VisualizadorCSV {

    // Primera fila del CSV: nombres de las columnas
    private String[] encabezados;

    // Lista de filas de datos (cada fila es un arreglo de String, una celda por índice)
    private ArrayList<String[]> filasDatos;

    // Nombre del archivo que fue leído
    private String nombreArchivo;

    public VisualizadorCSV() {
        this.encabezados   = new String[0];
        this.filasDatos    = new ArrayList<>();
        this.nombreArchivo = "";
    }

    // ──────────────────────────────────────────────────────────────────────

    /**
     * Lee el archivo CSV y almacena los datos internamente.
     * La primera fila se usa como encabezados de columna.
     *
     * @param archivo  Archivo .csv a leer.
     * @throws IOException Si ocurre un error al leer.
     */
    public void leerCSV(File archivo) throws IOException {
        // Limpiar datos de una carga anterior
        filasDatos.clear();
        encabezados   = new String[0];
        nombreArchivo = archivo.getName();

        // BufferedReader envuelve FileReader para leer línea a línea
        try (BufferedReader lectorCSV = new BufferedReader(new FileReader(archivo))) {

            // Variable que guarda la línea actual
            String lineaActual;

            // Bandera para identificar la primera línea (encabezados)
            boolean esPrimeraLinea = true;

            while ((lineaActual = lectorCSV.readLine()) != null) {

                // Ignorar líneas vacías
                if (lineaActual.trim().isEmpty()) {
                    continue;
                }

                try {
                    // Separar la línea en celdas usando la coma como delimitador
                    String[] celdas = lineaActual.split(",");

                    if (esPrimeraLinea) {
                        // Guardar los encabezados quitando espacios con trim()
                        encabezados = new String[celdas.length];
                        for (int indice = 0; indice < celdas.length; indice++) {
                            encabezados[indice] = celdas[indice].trim();
                        }
                        esPrimeraLinea = false;
                    } else {
                        // Agregar la fila de datos a la lista
                        filasDatos.add(celdas);
                    }

                } catch (Exception errorEnLinea) {
                    // Si una línea tiene formato incorrecto se omite y se continúa
                    System.out.println("Línea omitida por formato incorrecto: " + lineaActual);
                }
            }
        }
    }

    // ── Getters ───────────────────────────────────────────────────────────

    public String[]           getEncabezados()   { return encabezados;          }
    public ArrayList<String[]> getFilasDatos()   { return filasDatos;           }
    public int                getTotalFilas()    { return filasDatos.size();    }
    public int                getTotalColumnas() { return encabezados.length;   }
    public String             getNombreArchivo() { return nombreArchivo;        }
}
