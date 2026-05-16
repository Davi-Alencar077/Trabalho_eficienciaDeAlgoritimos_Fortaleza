package org.example;

import java.util.*;

public class Algoritmos {

    static class Node {
        int vertice;
        double distancia;

        public Node(int vertice, double distancia) {
            this.vertice = vertice;
            this.distancia = distancia;
        }
    }

    private static double heuristica(Coordenadas a, Coordenadas b) {
        if (a == null || b == null) return 0;
        double dx = a.lat - b.lat;
        double dy = a.lon - b.lon;
        return Math.sqrt(dx * dx + dy * dy);
    }

    private static List<Integer> reconstruirCaminho(Map<Integer, Integer> veioDe, int atual) {
        List<Integer> caminho = new ArrayList<>();
        Integer temp = atual;
        while (temp != null) {
            caminho.add(temp);
            temp = veioDe.get(temp);
        }
        Collections.reverse(caminho);
        return caminho;
    }


    public static Resultados dijkstra(Map<Integer, List<Borda>> adjList, int n, int origem, int destino) {
        Runtime runtime = Runtime.getRuntime();
        runtime.gc();
        long memoriaAntes = runtime.totalMemory() - runtime.freeMemory();
        long inicio = System.nanoTime();

        Map<Integer, Double> dist = new HashMap<>();
        Map<Integer, Integer> veioDe = new HashMap<>();
        Set<Integer> visitado = new HashSet<>();

        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a.distancia));

        dist.put(origem, 0.0);
        pq.add(new Node(origem, 0));

        int explorados = 0;
        boolean encontrou = false;

        while (!pq.isEmpty()) {
            Node atual = pq.poll();
            int u = atual.vertice;

            if (visitado.contains(u)) continue;
            visitado.add(u);
            explorados++;

            if (u == destino) {
                encontrou = true;
                break;
            }

            for (Borda b : adjList.getOrDefault(u, Collections.emptyList())) {
                int v = b.destino;
                double peso = b.peso;
                double novaDist = dist.get(u) + peso;

                if (novaDist < dist.getOrDefault(v, Double.POSITIVE_INFINITY)) {
                    dist.put(v, novaDist);
                    veioDe.put(v, u);
                    pq.add(new Node(v, novaDist));
                }
            }
        }

        long fim = System.nanoTime();
        long memoriaDepois = runtime.totalMemory() - runtime.freeMemory();

        Resultados res = new Resultados("Dijkstra", fim - inicio, memoriaDepois - memoriaAntes,
                explorados, dist.getOrDefault(destino, -1.0), encontrou);
        if (encontrou) res.caminho = reconstruirCaminho(veioDe, destino);
        return res;
    }


    public static Resultados aStar(Map<Integer, List<Borda>> adjList, Map<Integer, Coordenadas> coordenadas,
                                   int n, int origem, int destino) {
        Runtime runtime = Runtime.getRuntime();
        runtime.gc();
        long memoriaAntes = runtime.totalMemory() - runtime.freeMemory();
        long inicio = System.nanoTime();

        Map<Integer, Double> gScore = new HashMap<>();
        Map<Integer, Integer> veioDe = new HashMap<>();
        Set<Integer> visitado = new HashSet<>();

        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a.distancia));

        gScore.put(origem, 0.0);
        double hInicial = heuristica(coordenadas.get(origem), coordenadas.get(destino));
        pq.add(new Node(origem, hInicial));

        int explorados = 0;
        boolean encontrou = false;

        while (!pq.isEmpty()) {
            Node atual = pq.poll();
            int u = atual.vertice;

            if (visitado.contains(u)) continue;
            visitado.add(u);
            explorados++;

            if (u == destino) {
                encontrou = true;
                break;
            }

            for (Borda b : adjList.getOrDefault(u, Collections.emptyList())) {
                int v = b.destino;
                double tentativeG = gScore.get(u) + b.peso;

                if (tentativeG < gScore.getOrDefault(v, Double.POSITIVE_INFINITY)) {
                    veioDe.put(v, u);
                    gScore.put(v, tentativeG);
                    double fScore = tentativeG + heuristica(coordenadas.get(v), coordenadas.get(destino));
                    pq.add(new Node(v, fScore));
                }
            }
        }

        long fim = System.nanoTime();
        long memoriaDepois = runtime.totalMemory() - runtime.freeMemory();

        Resultados res = new Resultados("A*", fim - inicio, memoriaDepois - memoriaAntes,
                explorados, gScore.getOrDefault(destino, -1.0), encontrou);
        if (encontrou) res.caminho = reconstruirCaminho(veioDe, destino);
        return res;
    }


    public static Resultados bellmanFord(Map<Integer, List<Borda>> adjList, int n, int origem, int destino) {
        Runtime runtime = Runtime.getRuntime();
        runtime.gc();
        long memoriaAntes = runtime.totalMemory() - runtime.freeMemory();
        long inicio = System.nanoTime();

        Map<Integer, Double> dist = new HashMap<>();
        Map<Integer, Integer> veioDe = new HashMap<>();
        dist.put(origem, 0.0);

        int explorados = 0;
        Set<Integer> todosOsNos = adjList.keySet();

        for (int i = 0; i < n - 1; i++) {
            boolean mudou = false;
            for (int u : todosOsNos) {
                explorados++;
                for (Borda b : adjList.get(u)) {
                    double dU = dist.getOrDefault(u, Double.POSITIVE_INFINITY);
                    if (dU != Double.POSITIVE_INFINITY && dU + b.peso < dist.getOrDefault(b.destino, Double.POSITIVE_INFINITY)) {
                        dist.put(b.destino, dU + b.peso);
                        veioDe.put(b.destino, u);
                        mudou = true;
                    }
                }
            }
            if (!mudou) break;
        }

        long fim = System.nanoTime();
        long memoriaDepois = runtime.totalMemory() - runtime.freeMemory();

        boolean encontrou = dist.containsKey(destino) && dist.get(destino) != Double.POSITIVE_INFINITY;
        Resultados res = new Resultados("Bellman-Ford", fim - inicio, memoriaDepois - memoriaAntes,
                explorados, dist.getOrDefault(destino, -1.0), encontrou);
        if (encontrou) res.caminho = reconstruirCaminho(veioDe, destino);
        return res;
    }


    public static Resultados bidirectionalDijkstra(Map<Integer, List<Borda>> adjList, int n, int origem, int destino) {
        Runtime runtime = Runtime.getRuntime();
        runtime.gc();
        long memoriaAntes = runtime.totalMemory() - runtime.freeMemory();
        long inicio = System.nanoTime();

        // Para simplificação e funcionalidade, o Bidirecional exige um grafo reverso para a busca backward
        // Aqui implementamos uma versão de busca que para ao encontrar a interseção
        Map<Integer, Double> distF = new HashMap<>(), distB = new HashMap<>();
        Map<Integer, Integer> veioDeF = new HashMap<>(), veioDeB = new HashMap<>();
        PriorityQueue<Node> pqF = new PriorityQueue<>(Comparator.comparingDouble(a -> a.distancia));
        PriorityQueue<Node> pqB = new PriorityQueue<>(Comparator.comparingDouble(a -> a.distancia));

        distF.put(origem, 0.0);
        distB.put(destino, 0.0);
        pqF.add(new Node(origem, 0));
        pqB.add(new Node(destino, 0));

        int explorados = 0;
        int pontoEncontro = -1;
        double melhorDist = Double.POSITIVE_INFINITY;

        while (!pqF.isEmpty() && !pqB.isEmpty()) {
            // Forward
            Node currF = pqF.poll();
            explorados++;
            if (distB.containsKey(currF.vertice)) {
                pontoEncontro = currF.vertice;
                melhorDist = distF.get(currF.vertice) + distB.get(currF.vertice);
                break;
            }
            for (Borda b : adjList.getOrDefault(currF.vertice, Collections.emptyList())) {
                double nova = distF.get(currF.vertice) + b.peso;
                if (nova < distF.getOrDefault(b.destino, Double.POSITIVE_INFINITY)) {
                    distF.put(b.destino, nova);
                    veioDeF.put(b.destino, currF.vertice);
                    pqF.add(new Node(b.destino, nova));
                }
            }


            Node currB = pqB.poll();
            explorados++;
            if (distF.containsKey(currB.vertice)) {
                pontoEncontro = currB.vertice;
                melhorDist = distF.get(currB.vertice) + distB.get(currB.vertice);
                break;
            }

        }

        long fim = System.nanoTime();
        long memoriaDepois = runtime.totalMemory() - runtime.freeMemory();

        boolean encontrou = pontoEncontro != -1;
        Resultados res = new Resultados("Bidirectional Dijkstra", fim - inicio, memoriaDepois - memoriaAntes,
                explorados, melhorDist, encontrou);

        if (encontrou) {
            List<Integer> caminhoCompleto = reconstruirCaminho(veioDeF, pontoEncontro);
            List<Integer> caminhoReverso = reconstruirCaminho(veioDeB, pontoEncontro);
            Collections.reverse(caminhoReverso);
            caminhoReverso.remove(0); // Remove o ponto de encontro duplicado
            caminhoCompleto.addAll(caminhoReverso);
            res.caminho = caminhoCompleto;
        }

        return res;
    }
}