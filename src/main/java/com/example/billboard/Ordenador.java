package com.example.billboard;

import java.util.Arrays;
import java.util.Comparator;

public class Ordenador {

    public static ResultadoOrdenamiento ejecutar(String metodo, Cancion[] original, Comparator<Cancion> comp) {
        Cancion[] copia = Arrays.copyOf(original, original.length);

        long startTime = System.nanoTime();

        switch (metodo) {
            case "QuickSort":
                quickSort(copia, 0, copia.length - 1, comp);
                break;
            case "ShellSort":
                shellSort(copia, comp);
                break;
            case "Selección Directa":
                seleccionDirecta(copia, comp);
                break;
            case "MergeSort":
                mergeSort(copia, 0, copia.length - 1, comp);
                break;
            case "Arrays.sort()":
                Arrays.sort(copia, comp);
                break;
            case "Arrays.parallelSort()":
                Arrays.parallelSort(copia, comp);
                break;
            default:
                throw new IllegalArgumentException("Método desconocido: " + metodo);
        }

        long endTime = System.nanoTime();
        return new ResultadoOrdenamiento(metodo, endTime - startTime, copia);
    }

    public static void seleccionDirecta(Cancion[] arr, Comparator<Cancion> comp) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (comp.compare(arr[j], arr[minIdx]) < 0) {
                    minIdx = j;
                }
            }
            if (minIdx != i) {
                Cancion temp = arr[i];
                arr[i] = arr[minIdx];
                arr[minIdx] = temp;
            }
        }
    }

    public static void shellSort(Cancion[] arr, Comparator<Cancion> comp) {
        int n = arr.length;
        for (int gap = n / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < n; i++) {
                Cancion temp = arr[i];
                int j;
                for (j = i; j >= gap && comp.compare(arr[j - gap], temp) > 0; j -= gap) {
                    arr[j] = arr[j - gap];
                }
                arr[j] = temp;
            }
        }
    }

    public static void quickSort(Cancion[] arr, int izq, int der, Comparator<Cancion> comp) {
        if (izq >= der) return;
        int i = izq;
        int j = der;
        Cancion pivote = arr[izq + (der - izq) / 2];

        while (i <= j) {
            while (comp.compare(arr[i], pivote) < 0) i++;
            while (comp.compare(arr[j], pivote) > 0) j--;
            if (i <= j) {
                Cancion temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
                i++;
                j--;
            }
        }
        if (izq < j) quickSort(arr, izq, j, comp);
        if (i < der) quickSort(arr, i, der, comp);
    }

    public static void mergeSort(Cancion[] arr, int izq, int der, Comparator<Cancion> comp) {
        if (izq < der) {
            int medio = izq + (der - izq) / 2;
            mergeSort(arr, izq, medio, comp);
            mergeSort(arr, medio + 1, der, comp);
            merge(arr, izq, medio, der, comp);
        }
    }

    private static void merge(Cancion[] arr, int izq, int medio, int der, Comparator<Cancion> comp) {
        int n1 = medio - izq + 1;
        int n2 = der - medio;

        Cancion[] L = new Cancion[n1];
        Cancion[] R = new Cancion[n2];

        System.arraycopy(arr, izq, L, 0, n1);
        System.arraycopy(arr, medio + 1, R, 0, n2);

        int i = 0, j = 0, k = izq;
        while (i < n1 && j < n2) {
            if (comp.compare(L[i], R[j]) <= 0) {
                arr[k++] = L[i++];
            } else {
                arr[k++] = R[j++];
            }
        }
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }
}