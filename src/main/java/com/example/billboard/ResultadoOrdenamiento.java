package com.example.billboard;

public class ResultadoOrdenamiento {
    private final String nombreAlgoritmo;
    private final long tiempoNanosegundos;
    private final Cancion[] arregloOrdenado;

    public ResultadoOrdenamiento(String nombreAlgoritmo, long tiempoNanosegundos, Cancion[] arregloOrdenado) {
        this.nombreAlgoritmo = nombreAlgoritmo;
        this.tiempoNanosegundos = tiempoNanosegundos;
        this.arregloOrdenado = arregloOrdenado;
    }

    public String getNombreAlgoritmo() { return nombreAlgoritmo; }
    public long getTiempoNanosegundos() { return tiempoNanosegundos; }
    public double getTiempoMilisegundos() { return tiempoNanosegundos / 1_000_000.0; }
    public Cancion[] getArregloOrdenado() { return arregloOrdenado; }
}