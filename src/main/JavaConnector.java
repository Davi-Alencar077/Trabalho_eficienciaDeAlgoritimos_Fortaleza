package org.example;

import javafx.scene.web.WebEngine;

import java.util.*;

public class JavaConnector {


    private final Map<Integer, List<Borda>> adjList;

    private final Map<Integer, Coordenadas> coordenadas;

    private final int n;

    private final WebEngine engine;


    public JavaConnector(
            Map<Integer, List<Borda>> adjList,
            Map<Integer, Coordenadas> coordenadas,
            int n,
            WebEngine engine) {

        this.adjList = adjList;

        this.coordenadas = coordenadas;

        this.n = n;

        this.engine = engine;
    }



    public void calcularRota(
            double latOrigem,
            double lonOrigem,
            double latDestino,
            double lonDestino) {

        System.out.println("================================");
        System.out.println("NOVA ROTA");
        System.out.println("================================");

        System.out.println(
                "Origem: "
                        + latOrigem
                        + ", "
                        + lonOrigem
        );

        System.out.println(
                "Destino: "
                        + latDestino
                        + ", "
                        + lonDestino
        );



        int origem =
                encontrarNoMaisProximo(
                        latOrigem,
                        lonOrigem
                );

        int destino =
                encontrarNoMaisProximo(
                        latDestino,
                        lonDestino
                );

        System.out.println();
        System.out.println("Nó origem: " + origem);
        System.out.println("Nó destino: " + destino);



        Resultados dijkstra =
                Algoritmos.dijkstra(
                        adjList,
                        n,
                        origem,
                        destino
                );

        Resultados aStar =
                Algoritmos.aStar(
                        adjList,
                        coordenadas,
                        n,
                        origem,
                        destino
                );


        imprimirResultado(dijkstra);

        imprimirResultado(aStar);



        desenharResultado(
                dijkstra,
                "red"
        );

        desenharResultado(
                aStar,
                "blue"
        );
    }


    private void desenharResultado(
            Resultados resultado,
            String cor) {

        // Se não encontrou caminho
        if (!resultado.caminhoEncontrado ||
                resultado.caminho == null ||
                resultado.caminho.isEmpty()) {

            System.out.println(
                    resultado.nomeAlgoritmo
                            + " não encontrou caminho."
            );

            return;
        }

        StringBuilder pontos =
                new StringBuilder("[");

        for (int no : resultado.caminho) {

            Coordenadas c =
                    coordenadas.get(no);


            if (c == null) {
                continue;
            }

            pontos.append(
                    "["
                            + c.lat
                            + ","
                            + c.lon
                            + "],"
            );
        }

        pontos.append("]");

        String nome =
                resultado.nomeAlgoritmo
                        .replace("'", "");

        String script =
                "desenharRota("
                        + "'"
                        + nome
                        + "',"
                        + pontos
                        + ",'"
                        + cor
                        + "')";

        engine.executeScript(script);
    }

    private int encontrarNoMaisProximo(
            double lat,
            double lon) {

        double menorDistancia =
                Double.MAX_VALUE;

        int melhorNo = -1;

        for (int id : coordenadas.keySet()) {

            Coordenadas c =
                    coordenadas.get(id);

            double dx = c.lat - lat;

            double dy = c.lon - lon;

            double dist =
                    Math.sqrt(dx * dx + dy * dy);

            if (dist < menorDistancia) {

                menorDistancia = dist;

                melhorNo = id;
            }
        }

        return melhorNo;
    }


    private void imprimirResultado(
            Resultados r) {

        System.out.println();
        System.out.println("--------------------------------");

        System.out.println(
                "Algoritmo: "
                        + r.nomeAlgoritmo
        );

        System.out.println(
                "Tempo: "
                        + (r.tempoNano / 1e6)
                        + " ms"
        );

        System.out.println(
                "Memória: "
                        + (r.memoriaBytes / 1024.0 / 1024.0)
                        + " MB"
        );

        System.out.println(
                "Nós explorados: "
                        + r.nosExplorados
        );

        System.out.println(
                "Distância final: "
                        + r.distanciaFinal
        );

        System.out.println(
                "Caminho encontrado: "
                        + r.caminhoEncontrado
        );

        System.out.println("--------------------------------");
    }
}