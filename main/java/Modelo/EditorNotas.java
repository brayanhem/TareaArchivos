package Modelo;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class EditorNotas {

    // Archivo que se está editando actualmente (null si no hay ninguno)
    private File archivoActual;

    public EditorNotas() {
        this.archivoActual = null;
    }

    public String leerArchivo(File archivo) throws IOException {
        // StringBuilder para ir acumulando los caracteres leídos uno a uno
        StringBuilder contenidoTexto = new StringBuilder();

        // FileReader abre el archivo como flujo de caracteres
        try (FileReader lectorArchivo = new FileReader(archivo)) {

            // read() devuelve el caracter como int; regresa -1 al llegar al final
            int caracterLeido;
            while ((caracterLeido = lectorArchivo.read()) != -1) {
                contenidoTexto.append((char) caracterLeido);
            }
        }

        this.archivoActual = archivo;
        return contenidoTexto.toString();
    }

    public void guardarArchivo(File archivo, String textoAGuardar) throws IOException {
        // Agregar extensión .txt si el usuario no la escribió
        if (!archivo.getName().endsWith(".txt")) {
            archivo = new File(archivo.getPath() + ".txt");
        }

        // FileWriter crea o sobreescribe el archivo y escribe el contenido
        try (FileWriter escritorArchivo = new FileWriter(archivo)) {
            escritorArchivo.write(textoAGuardar);
        }

        this.archivoActual = archivo;
    }

    /** Devuelve el archivo que se editó por última vez. */
    public File getArchivoActual() {
        return archivoActual;
    }
}
