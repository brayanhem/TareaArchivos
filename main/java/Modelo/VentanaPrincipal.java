package Modelo;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;


public class VentanaPrincipal extends Application {

    // ── Objetos de lógica (sin GUI) ───────────────────────────────────────
    private EditorNotas       editorNotas       = new EditorNotas();
    private EstadisticasTexto estadisticasTexto = new EstadisticasTexto();
    private VisualizadorCSV visualizadorCSV   = new VisualizadorCSV();

    // ──────────────────────────────────────────────────────────────────────

    @Override
    public void start(Stage escenarioPrincipal) {
        // TabPane con una pestaña por ejercicio
        TabPane panelPestanas = new TabPane();
        panelPestanas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        panelPestanas.getTabs().addAll(
                new Tab("1. Editor de Notas",       construirPanelEditorNotas(escenarioPrincipal)),
                new Tab("2. Estadísticas de Texto", construirPanelEstadisticas(escenarioPrincipal)),
                new Tab("3. Visualizador CSV",      construirPanelCSV(escenarioPrincipal))
        );

        Scene escena = new Scene(panelPestanas, 850, 600);
        escenarioPrincipal.setTitle("Flujos de Character – Ejercicios POO");
        escenarioPrincipal.setScene(escena);
        escenarioPrincipal.show();
    }

    //  Ejercicio 1: Editor de Notas
    private VBox construirPanelEditorNotas(Stage escenario) {
        // TextArea donde se escribe o muestra el contenido del archivo
        TextArea areaTexto = new TextArea();
        areaTexto.setStyle("-fx-font-family: monospace; -fx-font-size: 13;");
        VBox.setVgrow(areaTexto, Priority.ALWAYS);

        // Botones
        Button botonAbrir   = new Button("Abrir archivo");
        Button botonGuardar = new Button("Guardar archivo");

        // FileChooser para filtrar solo archivos .txt
        FileChooser selectorArchivos = new FileChooser();
        selectorArchivos.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos de texto (*.txt)", "*.txt")
        );

        // Acción: Abrir
        botonAbrir.setOnAction(evento -> {
            selectorArchivos.setTitle("Abrir archivo de texto");
            File archivoSeleccionado = selectorArchivos.showOpenDialog(escenario);

            if (archivoSeleccionado != null) {
                try {
                    // Delegar la lectura a Modelo EditorNotas y mostrar el resultado en el TextArea
                    String contenidoLeido = editorNotas.leerArchivo(archivoSeleccionado);
                    areaTexto.setText(contenidoLeido);
                } catch (IOException error) {
                    mostrarError("Error al abrir", error.getMessage());
                }
            }
        });

        // Acción: Guardar
        botonGuardar.setOnAction(evento -> {
            selectorArchivos.setTitle("Guardar archivo de texto");
            File archivoDestino = selectorArchivos.showSaveDialog(escenario);

            if (archivoDestino != null) {
                try {
                    // Delegar el guardado a Modelo.EditorNotas con el texto actual del TextArea
                    editorNotas.guardarArchivo(archivoDestino, areaTexto.getText());
                    mostrarInfo("Archivo guardado correctamente.");
                } catch (IOException error) {
                    mostrarError("Error al guardar", error.getMessage());
                }
            }
        });

        // Barra de botones en la parte superior
        HBox barraBotones = new HBox(10, botonAbrir, botonGuardar);
        barraBotones.setPadding(new Insets(8));

        VBox panel = new VBox(5, barraBotones, areaTexto);
        panel.setPadding(new Insets(10));
        return panel;
    }

    // Ejercicio 2: Estadísticas de Texto

    private VBox construirPanelEstadisticas(Stage escenario) {
        // Etiqueta que muestra el nombre del archivo cargado
        Label etiquetaArchivo = new Label("Ningún archivo cargado.");
        etiquetaArchivo.setStyle("-fx-font-style: italic;");

        // TableView con dos columnas: Métrica y Valor
        TableView<String[]> tablaResultados = new TableView<>();
        tablaResultados.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<String[], String> columnaMetrica = new TableColumn<>("Métrica");
        columnaMetrica.setCellValueFactory(celda ->
                new javafx.beans.property.SimpleStringProperty(celda.getValue()[0])
        );

        TableColumn<String[], String> columnaValor = new TableColumn<>("Valor");
        columnaValor.setCellValueFactory(celda ->
                new javafx.beans.property.SimpleStringProperty(celda.getValue()[1])
        );

        tablaResultados.getColumns().addAll(columnaMetrica, columnaValor);
        VBox.setVgrow(tablaResultados, Priority.ALWAYS);

        Button botonCargar = new Button("Cargar archivo .txt");

        botonCargar.setOnAction(evento -> {
            FileChooser selectorArchivos = new FileChooser();
            selectorArchivos.setTitle("Cargar archivo de texto");
            selectorArchivos.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Archivos de texto (*.txt)", "*.txt")
            );

            File archivoSeleccionado = selectorArchivos.showOpenDialog(escenario);
            if (archivoSeleccionado == null) return;

            try {
                // Mandar el análisis a Modelo EstadisticasTexto
                estadisticasTexto.analizarArchivo(archivoSeleccionado);

                // Actualizar etiqueta
                etiquetaArchivo.setText("Archivo: " + estadisticasTexto.getNombreArchivo());

                // Llenar la tabla con los resultados
                ObservableList<String[]> filas = FXCollections.observableArrayList();
                filas.add(new String[]{"Líneas",     String.valueOf(estadisticasTexto.getTotalLineas())});
                filas.add(new String[]{"Palabras",   String.valueOf(estadisticasTexto.getTotalPalabras())});
                filas.add(new String[]{"Caracteres", String.valueOf(estadisticasTexto.getTotalCaracteres())});
                tablaResultados.setItems(filas);

            } catch (IOException error) {
                mostrarError("Error al leer", error.getMessage());
            }
        });

        HBox barraSuperior = new HBox(10, botonCargar, etiquetaArchivo);
        barraSuperior.setPadding(new Insets(8));
        barraSuperior.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        VBox panel = new VBox(5, barraSuperior, tablaResultados);
        panel.setPadding(new Insets(10));
        return panel;
    }

    // Ejercicio 3: Visualizador CSV

    private VBox construirPanelCSV(Stage escenario) {
        // Etiqueta informativa con nombre de archivo, filas y columnas
        Label etiquetaArchivo = new Label("Ningún archivo cargado.");
        etiquetaArchivo.setStyle("-fx-font-style: italic;");

        // TableView dinámico: las columnas se crean según el CSV cargado
        TableView<ObservableList<String>> tablaCSV = new TableView<>();
        tablaCSV.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tablaCSV, Priority.ALWAYS);

        Button botonCargar = new Button("Cargar archivo .csv");

        botonCargar.setOnAction(evento -> {
            FileChooser selectorArchivos = new FileChooser();
            selectorArchivos.setTitle("Cargar archivo CSV");
            selectorArchivos.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Archivos CSV (*.csv)", "*.csv")
            );

            File archivoCSV = selectorArchivos.showOpenDialog(escenario);
            if (archivoCSV == null) return;

            try {
                // Delegar la lectura a Modelo.VisualizadorCSV
                visualizadorCSV.leerCSV(archivoCSV);

                // Limpiar columnas y filas anteriores
                tablaCSV.getColumns().clear();
                tablaCSV.getItems().clear();

                // Crear una columna por cada encabezado
                String[] encabezados = visualizadorCSV.getEncabezados();
                for (int indice = 0; indice < encabezados.length; indice++) {
                    // El índice final para usarlo dentro del lambda
                    final int indiceFinal = indice;
                    TableColumn<ObservableList<String>, String> columna =
                            new TableColumn<>(encabezados[indice]);
                    columna.setCellValueFactory(celda ->
                            new javafx.beans.property.SimpleStringProperty(
                                    celda.getValue().get(indiceFinal)
                            )
                    );
                    columna.setPrefWidth(120);
                    tablaCSV.getColumns().add(columna);
                }

                // Agregar cada fila de datos como ObservableList
                for (String[] filaDatos : visualizadorCSV.getFilasDatos()) {
                    ObservableList<String> filaObservable = FXCollections.observableArrayList(filaDatos);
                    tablaCSV.getItems().add(filaObservable);
                }

                // Actualizar etiqueta informativa
                etiquetaArchivo.setText(
                        "Archivo: " + visualizadorCSV.getNombreArchivo()
                                + "   |   Filas: "    + visualizadorCSV.getTotalFilas()
                                + "   |   Columnas: " + visualizadorCSV.getTotalColumnas()
                );

            } catch (IOException error) {
                mostrarError("Error al leer CSV", error.getMessage());
            }
        });

        HBox barraSuperior = new HBox(10, botonCargar, etiquetaArchivo);
        barraSuperior.setPadding(new Insets(8));
        barraSuperior.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        VBox panel = new VBox(5, barraSuperior, tablaCSV);
        panel.setPadding(new Insets(10));
        return panel;
    }

    // Métodos para mostrar diferentes alertas
    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Información");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }


    public static void main(String[] args) {
        launch(args);
    }
}