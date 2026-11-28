package com.example.billboard;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.InputStream;
import java.util.*;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;

public class HelloApplication extends Application {

    private Cancion[] datasetCompleto = new Cancion[0];
    private final TableView<Cancion> tablaCanciones = new TableView<>();
    private final BarChart<String, Number> graficaTiempos;

    private ComboBox<String> comboColumna;
    private ComboBox<String> comboAlgoritmo;
    private Label lblEstado;

    public HelloApplication() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Algoritmo de Ordenamiento");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Tiempo de ejecución (ms)");
        graficaTiempos = new BarChart<>(xAxis, yAxis);
        graficaTiempos.setTitle("Rendimiento de Algoritmos (ms)");
        graficaTiempos.setLegendVisible(false);
        graficaTiempos.setAnimated(false);
    }

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));
        root.setStyle("-fx-background-color: #f4f6f9;");

        root.setTop(crearBarraControles(primaryStage));

        VBox panelCentral = new VBox(8);
        panelCentral.setPadding(new Insets(10, 12, 0, 0));
        VBox.setVgrow(tablaCanciones, Priority.ALWAYS);
        panelCentral.getChildren().add(tablaCanciones);
        root.setCenter(panelCentral);

        VBox panelDerecho = new VBox(10);
        panelDerecho.setPrefWidth(440);
        panelDerecho.setPadding(new Insets(10, 0, 0, 10));
        panelDerecho.setStyle("-fx-background-color: white; -fx-border-color: #dcdde1; -fx-border-radius: 6; -fx-padding: 10;");
        VBox.setVgrow(graficaTiempos, Priority.ALWAYS);
        panelDerecho.getChildren().add(graficaTiempos);
        root.setRight(panelDerecho);

        lblEstado = new Label("Cargando dataset...");
        lblEstado.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        lblEstado.setPadding(new Insets(8, 0, 0, 0));
        root.setBottom(lblEstado);

        Scene scene = new Scene(root, 1440, 840);
        primaryStage.setTitle("UABC - Práctica #6: Análisis de Algoritmos de Ordenamiento");
        primaryStage.setScene(scene);
        primaryStage.show();

        cargarCSVAutomaticamente();
    }

    private void cargarCSVAutomaticamente() {
        String nombreArchivo = "billboard_hot_100_spotify_audio_features_enriched.csv";
        try {
            InputStream is = getClass().getResourceAsStream(nombreArchivo);
            if (is == null) {
                is = getClass().getResourceAsStream("/" + nombreArchivo);
            }

            if (is != null) {
                datasetCompleto = LectorCSV.cargarDesdeInputStream(is);
                construirTodasLasColumnas();
                tablaCanciones.setItems(FXCollections.observableArrayList(datasetCompleto));
                lblEstado.setText("Dataset cargado automáticamente: " + datasetCompleto.length + " canciones.");
                return;
            }

            // 2. Respaldo en rutas físicas
            File[] posiblesRutas = {
                    new File("src/main/resources/com/example/billboard/" + nombreArchivo),
                    new File("src/main/resources/" + nombreArchivo),
                    new File(nombreArchivo)
            };

            for (File f : posiblesRutas) {
                if (f.exists()) {
                    cargarArchivo(f);
                    return;
                }
            }

            construirTodasLasColumnas();
            lblEstado.setText("No se encontró el CSV automáticamente. Usa el botón 'Cargar CSV'.");
        } catch (Exception ex) {
            construirTodasLasColumnas();
            lblEstado.setText("Error al cargar CSV: " + ex.getMessage());
        }
    }

    private ToolBar crearBarraControles(Stage stage) {
        Button btnCargar = new Button("Cargar CSV");
        btnCargar.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnCargar.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos CSV", "*.csv"));
            File file = fc.showOpenDialog(stage);
            if (file != null) cargarArchivo(file);
        });

        comboColumna = new ComboBox<>(FXCollections.observableArrayList(
                "song_id", "performer", "song", "spotify_genre", "spotify_track_id",
                "spotify_track_preview_url", "spotify_track_duration_ms", "spotify_track_explicit",
                "spotify_track_album", "danceability", "energy", "key", "loudness",
                "mode", "speechiness", "acousticness", "instrumentalness", "liveness",
                "valence", "tempo", "time_signature", "spotify_track_popularity",
                "peak_position", "weeks_on_chart", "first_week", "last_week",
                "chart_success_tier", "hit_longevity_profile", "acoustic_mood_cluster",
                "musical_era", "evidence_span", "cot_rationale", "confidence_score"
        ));
        comboColumna.getSelectionModel().select("danceability");

        comboAlgoritmo = new ComboBox<>(FXCollections.observableArrayList(
                "Todos a la vez", "QuickSort", "ShellSort", "Selección Directa",
                "MergeSort", "Arrays.sort()", "Arrays.parallelSort()"
        ));
        comboAlgoritmo.getSelectionModel().select("Todos a la vez");

        Button btnOrdenar = new Button("Ejecutar Ordenamiento");
        btnOrdenar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnOrdenar.setOnAction(e -> ejecutarOrdenamientos());

        return new ToolBar(
                btnCargar, new Separator(),
                new Label("Columna:"), comboColumna, new Separator(),
                new Label("Método:"), comboAlgoritmo, btnOrdenar
        );
    }

    private void cargarArchivo(File file) {
        try {
            datasetCompleto = LectorCSV.cargarCanciones(file.getAbsolutePath());
            construirTodasLasColumnas();
            tablaCanciones.setItems(FXCollections.observableArrayList(datasetCompleto));
            lblEstado.setText("Dataset cargado: " + datasetCompleto.length + " canciones.");
        } catch (Exception ex) {
            lblEstado.setText("Error al leer CSV: " + ex.getMessage());
        }
    }

    private void ejecutarOrdenamientos() {
        if (datasetCompleto.length == 0) {
            lblEstado.setText("Primero debes cargar el archivo CSV.");
            return;
        }

        final Comparator<Cancion> comparador = obtenerComparador(comboColumna.getValue());
        final String seleccionMetodo = comboAlgoritmo.getValue();

        lblEstado.setText("Ordenando " + datasetCompleto.length + " registros por '" + comboColumna.getValue() + "'...");

        new Thread(() -> {
            List<String> metodosAEjecutar = seleccionMetodo.equals("Todos a la vez")
                    ? Arrays.asList("QuickSort", "ShellSort", "Selección Directa", "MergeSort", "Arrays.sort()", "Arrays.parallelSort()")
                    : Collections.singletonList(seleccionMetodo);

            List<ResultadoOrdenamiento> resultados = new ArrayList<>();
            Cancion[] ultimoOrdenado = null;

            for (String metodo : metodosAEjecutar) {
                ResultadoOrdenamiento res = Ordenador.ejecutar(metodo, datasetCompleto, comparador);
                resultados.add(res);
                ultimoOrdenado = res.getArregloOrdenado();
            }

            final Cancion[] tablaFinal = ultimoOrdenado;
            Platform.runLater(() -> {
                if (tablaFinal != null) {
                    tablaCanciones.setItems(FXCollections.observableArrayList(tablaFinal));
                }
                actualizarGraficaTiempos(resultados);

                StringBuilder resumen = new StringBuilder("Completado (" + datasetCompleto.length + " registros) | ");
                for (ResultadoOrdenamiento r : resultados) {
                    resumen.append(r.getNombreAlgoritmo()).append(": ")
                            .append(String.format("%.2f ms", r.getTiempoMilisegundos())).append("   ");
                }
                lblEstado.setText(resumen.toString());
            });
        }).start();
    }

    private Comparator<Cancion> obtenerComparador(String columna) {
        switch (columna) {
            case "song_id": return Comparator.comparing(Cancion::getSongId, String.CASE_INSENSITIVE_ORDER);
            case "performer": return Comparator.comparing(Cancion::getPerformer, String.CASE_INSENSITIVE_ORDER);
            case "song": return Comparator.comparing(Cancion::getSong, String.CASE_INSENSITIVE_ORDER);
            case "spotify_genre": return Comparator.comparing(Cancion::getSpotifyGenre, String.CASE_INSENSITIVE_ORDER);
            case "spotify_track_id": return Comparator.comparing(Cancion::getSpotifyTrackId, String.CASE_INSENSITIVE_ORDER);
            case "spotify_track_preview_url": return Comparator.comparing(Cancion::getSpotifyTrackPreviewUrl, String.CASE_INSENSITIVE_ORDER);
            case "spotify_track_duration_ms": return Comparator.comparingDouble(Cancion::getSpotifyTrackDurationMs);
            case "spotify_track_explicit": return Comparator.comparing(Cancion::getSpotifyTrackExplicit, Comparator.nullsFirst(Boolean::compareTo));
            case "spotify_track_album": return Comparator.comparing(Cancion::getSpotifyTrackAlbum, String.CASE_INSENSITIVE_ORDER);
            case "danceability": return Comparator.comparingDouble(Cancion::getDanceability);
            case "energy": return Comparator.comparingDouble(Cancion::getEnergy);
            case "key": return Comparator.comparingDouble(Cancion::getKey);
            case "loudness": return Comparator.comparingDouble(Cancion::getLoudness);
            case "mode": return Comparator.comparingDouble(Cancion::getMode);
            case "speechiness": return Comparator.comparingDouble(Cancion::getSpeechiness);
            case "acousticness": return Comparator.comparingDouble(Cancion::getAcousticness);
            case "instrumentalness": return Comparator.comparingDouble(Cancion::getInstrumentalness);
            case "liveness": return Comparator.comparingDouble(Cancion::getLiveness);
            case "valence": return Comparator.comparingDouble(Cancion::getValence);
            case "tempo": return Comparator.comparingDouble(Cancion::getTempo);
            case "time_signature": return Comparator.comparingDouble(Cancion::getTimeSignature);
            case "spotify_track_popularity": return Comparator.comparingDouble(Cancion::getPopularity);
            case "peak_position": return Comparator.comparingDouble(Cancion::getPeakPosition);
            case "weeks_on_chart": return Comparator.comparingDouble(Cancion::getWeeksOnChart);
            case "first_week": return Comparator.comparing(Cancion::getFirstWeek, String.CASE_INSENSITIVE_ORDER);
            case "last_week": return Comparator.comparing(Cancion::getLastWeek, String.CASE_INSENSITIVE_ORDER);
            case "chart_success_tier": return Comparator.comparing(Cancion::getChartSuccessTier, String.CASE_INSENSITIVE_ORDER);
            case "hit_longevity_profile": return Comparator.comparing(Cancion::getHitLongevityProfile, String.CASE_INSENSITIVE_ORDER);
            case "acoustic_mood_cluster": return Comparator.comparing(Cancion::getAcousticMoodCluster, String.CASE_INSENSITIVE_ORDER);
            case "musical_era": return Comparator.comparing(Cancion::getMusicalEra, String.CASE_INSENSITIVE_ORDER);
            case "evidence_span": return Comparator.comparing(Cancion::getEvidenceSpan, String.CASE_INSENSITIVE_ORDER);
            case "cot_rationale": return Comparator.comparing(Cancion::getCotRationale, String.CASE_INSENSITIVE_ORDER);
            case "confidence_score": return Comparator.comparingDouble(Cancion::getConfidenceScore);
            default: return Comparator.comparingDouble(Cancion::getDanceability);
        }
    }

    private void construirTodasLasColumnas() {
        tablaCanciones.getColumns().clear();

        tablaCanciones.getColumns().addAll(
                crearColumnaString("A song_id", "string", 180, Cancion::getSongId),
                crearColumnaString("A performer", "string", 175, Cancion::getPerformer),
                crearColumnaString("A song", "string", 175, Cancion::getSong),
                crearColumnaString("A spotify_genre", "string", 185, Cancion::getSpotifyGenre),
                crearColumnaString("A spotify_track_id", "string", 180, Cancion::getSpotifyTrackId),
                crearColumnaString("🔗 spotify_track_preview_url", "string", 185, Cancion::getSpotifyTrackPreviewUrl)
        );

        tablaCanciones.getColumns().add(
                crearColumnaNumerica("# spotify_track_duration_ms", 185, Cancion::getSpotifyTrackDurationMs, 12)
        );

        TableColumn<Cancion, String> colExp = new TableColumn<>();
        colExp.setPrefWidth(185);
        colExp.setSortable(false);
        colExp.setGraphic(crearHeaderPastelExplicit());
        colExp.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSpotifyTrackExplicit() == null ? "[null]" : d.getValue().getSpotifyTrackExplicit().toString()
        ));
        tablaCanciones.getColumns().add(colExp);

        tablaCanciones.getColumns().add(
                crearColumnaString("A spotify_track_album", "string", 190, Cancion::getSpotifyTrackAlbum)
        );

        tablaCanciones.getColumns().addAll(
                crearColumnaNumerica("# danceability", 170, Cancion::getDanceability, 12),
                crearColumnaNumerica("# energy", 170, Cancion::getEnergy, 12),
                crearColumnaNumerica("# key", 170, Cancion::getKey, 12),
                crearColumnaNumerica("# loudness", 170, Cancion::getLoudness, 12),
                crearColumnaNumerica("# mode", 160, Cancion::getMode, 4),
                crearColumnaNumerica("# speechiness", 170, Cancion::getSpeechiness, 12),
                crearColumnaNumerica("# acousticness", 170, Cancion::getAcousticness, 12),
                crearColumnaNumerica("# instrumentalness", 175, Cancion::getInstrumentalness, 12),
                crearColumnaNumerica("# liveness", 170, Cancion::getLiveness, 12),
                crearColumnaNumerica("# valence", 170, Cancion::getValence, 12),
                crearColumnaNumerica("# tempo", 170, Cancion::getTempo, 12),
                crearColumnaNumerica("# time_signature", 170, Cancion::getTimeSignature, 6),
                crearColumnaNumerica("# spotify_track_popularity", 185, Cancion::getPopularity, 12),
                crearColumnaNumerica("# peak_position", 170, Cancion::getPeakPosition, 12),
                crearColumnaNumerica("# weeks_on_chart", 170, Cancion::getWeeksOnChart, 12)
        );

        tablaCanciones.getColumns().addAll(
                crearColumnaString(" first_week", "string", 165, Cancion::getFirstWeek),
                crearColumnaString(" last_week", "string", 165, Cancion::getLastWeek),
                crearColumnaString("A chart_success_tier", "string", 185, Cancion::getChartSuccessTier),
                crearColumnaString("A hit_longevity_profile", "string", 185, Cancion::getHitLongevityProfile),
                crearColumnaString("A acoustic_mood_cluster", "string", 185, Cancion::getAcousticMoodCluster),
                crearColumnaString("A musical_era", "string", 185, Cancion::getMusicalEra),
                crearColumnaString("A evidence_span", "string", 190, Cancion::getEvidenceSpan),
                crearColumnaString("A cot_rationale", "string", 190, Cancion::getCotRationale)
        );

        tablaCanciones.getColumns().add(
                crearColumnaNumerica("# confidence_score", 175, Cancion::getConfidenceScore, 12)
        );
    }

    private TableColumn<Cancion, String> crearColumnaString(
            String titulo, String tipo, double ancho, Function<Cancion, String> extractor) {

        TableColumn<Cancion, String> col = new TableColumn<>();
        col.setPrefWidth(ancho);
        col.setSortable(false);
        col.setCellValueFactory(d -> new SimpleStringProperty(extractor.apply(d.getValue())));

        VBox contenedor = new VBox(3);
        contenedor.setPadding(new Insets(6, 6, 4, 6));
        contenedor.setPrefHeight(140);
        contenedor.setAlignment(Pos.TOP_LEFT);

        Label lblNombre = new Label(titulo);
        lblNombre.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #2c3e50;");
        Label lblTipo = new Label(tipo);
        lblTipo.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");

        VBox infoUnicos = new VBox(3);
        infoUnicos.setPadding(new Insets(6, 0, 0, 0));

        if (datasetCompleto.length > 0) {
            Set<String> unicos = new HashSet<>();
            Map<String, Integer> frecuencias = new HashMap<>();
            int nullCount = 0;

            for (Cancion c : datasetCompleto) {
                String val = extractor.apply(c);
                if (val == null || val.equals("[null]") || val.isEmpty()) {
                    nullCount++;
                } else {
                    unicos.add(val);
                    frecuencias.put(val, frecuencias.getOrDefault(val, 0) + 1);
                }
            }

            int total = datasetCompleto.length;
            int cantidadUnicos = unicos.size();

            String topValor = "";
            int topFreq = 0;
            for (Map.Entry<String, Integer> entry : frecuencias.entrySet()) {
                if (entry.getValue() > topFreq) {
                    topFreq = entry.getValue();
                    topValor = entry.getKey();
                }
            }
            if (topValor.length() > 16) {
                topValor = topValor.substring(0, 14) + "...";
            }

            Label lblUnicos = new Label("Valores únicos: " + String.format("%,d", cantidadUnicos));
            lblUnicos.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #1a73e8;");
            infoUnicos.getChildren().add(lblUnicos);

            if (nullCount > 0) {
                int pctNull = (int) Math.round((nullCount * 100.0) / total);
                Label lblNull = new Label("[null]: " + pctNull + "% (" + nullCount + ")");
                lblNull.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #c0392b;");
                infoUnicos.getChildren().add(lblNull);
            }

            if (topFreq > 1) {
                int pctTop = (int) Math.round((topFreq * 100.0) / total);
                Label lblTop = new Label("Top: " + topValor + " (" + Math.max(1, pctTop) + "%)");
                lblTop.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #34495e;");
                infoUnicos.getChildren().add(lblTop);
            } else {
                Label lblIdent = new Label("100% registros distintos");
                lblIdent.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #27ae60;");
                infoUnicos.getChildren().add(lblIdent);
            }
        }

        contenedor.getChildren().addAll(lblNombre, lblTipo, infoUnicos);
        col.setGraphic(contenedor);
        return col;
    }

    private TableColumn<Cancion, Number> crearColumnaNumerica(
            String titulo, double ancho, ToDoubleFunction<Cancion> extractor, int bins) {

        TableColumn<Cancion, Number> col = new TableColumn<>();
        col.setPrefWidth(ancho);
        col.setSortable(false);
        col.setCellValueFactory(d -> new SimpleDoubleProperty(extractor.applyAsDouble(d.getValue())));

        VBox contenedor = new VBox(2);
        contenedor.setPadding(new Insets(6, 4, 4, 4));
        contenedor.setPrefHeight(140);
        contenedor.setAlignment(Pos.TOP_LEFT);

        Label lblNombre = new Label(titulo);
        lblNombre.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #2c3e50;");
        Label lblTipo = new Label("double");
        lblTipo.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setTickLabelsVisible(false);
        xAxis.setTickMarkVisible(false);
        xAxis.setOpacity(0);

        NumberAxis yAxis = new NumberAxis();
        yAxis.setTickLabelsVisible(false);
        yAxis.setTickMarkVisible(false);
        yAxis.setOpacity(0);

        BarChart<String, Number> miniBar = new BarChart<>(xAxis, yAxis);
        miniBar.setLegendVisible(false);
        miniBar.setAnimated(false);
        miniBar.setHorizontalGridLinesVisible(false);
        miniBar.setVerticalGridLinesVisible(false);
        miniBar.setBarGap(1);
        miniBar.setCategoryGap(1);
        miniBar.setPrefSize(ancho - 14, 88);
        miniBar.setMinHeight(88);
        miniBar.setMaxHeight(88);
        miniBar.setPadding(Insets.EMPTY);

        if (datasetCompleto.length > 0) {
            double min = Double.MAX_VALUE;
            double max = -Double.MAX_VALUE;
            for (Cancion c : datasetCompleto) {
                double val = extractor.applyAsDouble(c);
                if (val < min) min = val;
                if (val > max) max = val;
            }
            if (max == min) max = min + 1.0;

            int[] conteos = new int[bins];
            double paso = (max - min) / bins;
            for (Cancion c : datasetCompleto) {
                double val = extractor.applyAsDouble(c);
                int idx = (int) ((val - min) / paso);
                if (idx >= bins) idx = bins - 1;
                if (idx >= 0) conteos[idx]++;
            }

            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            for (int i = 0; i < bins; i++) {
                serie.getData().add(new XYChart.Data<>(String.valueOf(i), conteos[i]));
            }
            miniBar.getData().add(serie);

            Platform.runLater(() -> {
                for (XYChart.Data<String, Number> d : serie.getData()) {
                    if (d.getNode() != null) {
                        d.getNode().setStyle("-fx-bar-fill: #4285F4;");
                    }
                }
            });
        }

        contenedor.getChildren().addAll(lblNombre, lblTipo, miniBar);
        col.setGraphic(contenedor);
        return col;
    }

    private Node crearHeaderPastelExplicit() {
        VBox contenedor = new VBox(2);
        contenedor.setPadding(new Insets(6, 4, 4, 4));
        contenedor.setPrefHeight(140);
        contenedor.setAlignment(Pos.TOP_LEFT);

        Label lblNombre = new Label("✓ spotify_track_explicit");
        lblNombre.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #2c3e50;");
        Label lblTipo = new Label("boolean");
        lblTipo.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");

        int trueCount = 0, falseCount = 0, nullCount = 0;
        for (Cancion c : datasetCompleto) {
            if (c.getSpotifyTrackExplicit() == null) nullCount++;
            else if (c.getSpotifyTrackExplicit()) trueCount++;
            else falseCount++;
        }

        PieChart pie = new PieChart(FXCollections.observableArrayList(
                new PieChart.Data("false", falseCount),
                new PieChart.Data("true", trueCount),
                new PieChart.Data("null", nullCount)
        ));
        pie.setLabelsVisible(false);
        pie.setLegendVisible(false);
        pie.setAnimated(false);
        pie.setPrefSize(85, 85);
        pie.setMinSize(85, 85);
        pie.setMaxSize(85, 85);

        int total = Math.max(1, datasetCompleto.length);
        VBox stats = new VBox(2);
        stats.setAlignment(Pos.CENTER_LEFT);
        Label lTrue = new Label("true: " + (trueCount * 100 / total) + "%");
        Label lFalse = new Label("false: " + (falseCount * 100 / total) + "%");
        Label lNull = new Label("[null]: " + (nullCount * 100 / total) + "%");
        lTrue.setStyle("-fx-font-size: 10px; -fx-text-fill: #2c3e50;");
        lFalse.setStyle("-fx-font-size: 10px; -fx-text-fill: #2c3e50;");
        lNull.setStyle("-fx-font-size: 10px; -fx-text-fill: #e74c3c;");
        stats.getChildren().addAll(lTrue, lFalse, lNull);

        HBox fila = new HBox(6, pie, stats);
        fila.setAlignment(Pos.CENTER_LEFT);

        contenedor.getChildren().addAll(lblNombre, lblTipo, fila);
        return contenedor;
    }

    private void actualizarGraficaTiempos(List<ResultadoOrdenamiento> resultados) {
        graficaTiempos.getData().clear();
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (ResultadoOrdenamiento r : resultados) {
            serie.getData().add(new XYChart.Data<>(r.getNombreAlgoritmo(), r.getTiempoMilisegundos()));
        }
        graficaTiempos.getData().add(serie);
    }
}