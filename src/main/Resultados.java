package org.example;

import java.util.List;

public class Resultados {
    public String nomeAlgoritmo;
    public long tempoNano;
    public long memoriaBytes;
    public int nosExplorados;
    public double distanciaFinal;
    public boolean caminhoEncontrado;
    public List<Integer> caminho;

    public Resultados(String nomeAlgoritmo, long tempoNano, long memoriaBytes,int nosExplorados, double distanciaFinal, boolean caminhoEncontrado) {
        this.nomeAlgoritmo = nomeAlgoritmo;
        this.tempoNano = tempoNano;
        this.memoriaBytes = memoriaBytes;
        this.nosExplorados = nosExplorados;
        this.distanciaFinal = distanciaFinal;
        this.caminhoEncontrado = caminhoEncontrado;
    }
}