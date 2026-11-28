package com.example.billboard;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class LectorCSV {

    public static Cancion[] cargarCanciones(String rutaArchivo) throws IOException {
        try (InputStream is = new FileInputStream(rutaArchivo)) {
            return cargarDesdeInputStream(is);
        }
    }

    public static Cancion[] cargarDesdeInputStream(InputStream is) throws IOException {
        List<Cancion> lista = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String linea = br.readLine();
            if (linea == null) return new Cancion[0];

            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] cols = parsearLineaCSV(linea);

                if (cols.length >= 24) {
                    lista.add(new Cancion(
                            obtenerStr(cols, 0),  // song_id
                            obtenerStr(cols, 1),  // performer
                            obtenerStr(cols, 2),  // song
                            obtenerStr(cols, 3),  // spotify_genre
                            obtenerStr(cols, 4),  // spotify_track_id
                            obtenerStr(cols, 5),  // spotify_track_preview_url
                            parseDoubleSeguro(obtenerRaw(cols, 6)),   // spotify_track_duration_ms
                            parseBooleanSeguro(obtenerRaw(cols, 7)),  // spotify_track_explicit
                            obtenerStr(cols, 8),  // spotify_track_album
                            parseDoubleSeguro(obtenerRaw(cols, 9)),   // danceability
                            parseDoubleSeguro(obtenerRaw(cols, 10)),  // energy
                            parseDoubleSeguro(obtenerRaw(cols, 11)),  // key
                            parseDoubleSeguro(obtenerRaw(cols, 12)),  // loudness
                            parseDoubleSeguro(obtenerRaw(cols, 13)),  // mode
                            parseDoubleSeguro(obtenerRaw(cols, 14)),  // speechiness
                            parseDoubleSeguro(obtenerRaw(cols, 15)),  // acousticness
                            parseDoubleSeguro(obtenerRaw(cols, 16)),  // instrumentalness
                            parseDoubleSeguro(obtenerRaw(cols, 17)),  // liveness
                            parseDoubleSeguro(obtenerRaw(cols, 18)),  // valence
                            parseDoubleSeguro(obtenerRaw(cols, 19)),  // tempo
                            parseDoubleSeguro(obtenerRaw(cols, 20)),  // time_signature
                            parseDoubleSeguro(obtenerRaw(cols, 21)),  // spotify_track_popularity
                            parseDoubleSeguro(obtenerRaw(cols, 22)),  // peak_position
                            parseDoubleSeguro(obtenerRaw(cols, 23)),  // weeks_on_chart
                            obtenerStr(cols, 24), // first_week
                            obtenerStr(cols, 25), // last_week
                            obtenerStr(cols, 26), // chart_success_tier
                            obtenerStr(cols, 27), // hit_longevity_profile
                            obtenerStr(cols, 28), // acoustic_mood_cluster
                            obtenerStr(cols, 29), // musical_era
                            obtenerStr(cols, 30), // evidence_span
                            obtenerStr(cols, 31), // cot_rationale
                            parseDoubleSeguro(obtenerRaw(cols, 32))   // confidence_score
                    ));
                }
            }
        }
        return lista.toArray(new Cancion[0]);
    }

    private static String obtenerRaw(String[] cols, int idx) {
        return (idx < cols.length) ? cols[idx] : "";
    }

    private static String obtenerStr(String[] cols, int idx) {
        if (idx >= cols.length) return "[null]";
        String val = cols[idx];
        return (val == null || val.isEmpty() || val.equalsIgnoreCase("nan")) ? "[null]" : val;
    }

    private static String[] parsearLineaCSV(String linea) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean dentroComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '"') {
                dentroComillas = !dentroComillas;
            } else if (c == ',' && !dentroComillas) {
                tokens.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString().trim());
        return tokens.toArray(new String[0]);
    }

    private static double parseDoubleSeguro(String val) {
        try {
            return (val == null || val.isEmpty() || val.equalsIgnoreCase("nan")) ? 0.0 : Double.parseDouble(val);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private static Boolean parseBooleanSeguro(String val) {
        if (val == null || val.isEmpty() || val.equalsIgnoreCase("nan")) return null;
        if (val.equalsIgnoreCase("true")) return Boolean.TRUE;
        if (val.equalsIgnoreCase("false")) return Boolean.FALSE;
        return null;
    }
}