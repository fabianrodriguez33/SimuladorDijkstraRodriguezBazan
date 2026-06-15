package simulador;

import java.util.*;

public class DijkstraService {

    public static Map<Integer, Integer> calcular(List<Nodo> nodos, List<Arco> arcos, int inicio) {
        Map<Integer, Integer> dist = new HashMap<>();
        Map<Integer, Integer> previo = new HashMap<>();
        Set<Integer> visitados = new HashSet<>();

        for (Nodo n : nodos) {
            dist.put(n.id, Integer.MAX_VALUE);
            previo.put(n.id, -1);
        }
        dist.put(inicio, 0);

        while (visitados.size() < nodos.size()) {
            Integer actual = null;
            int menor = Integer.MAX_VALUE;

            for (Nodo n : nodos) {
                if (!visitados.contains(n.id) && dist.get(n.id) < menor) {
                    menor = dist.get(n.id);
                    actual = n.id;
                }
            }

            if (actual == null) break;
            visitados.add(actual);

            for (Arco a : arcos) {
                if (a.origen == actual && !visitados.contains(a.destino)) {
                    int nueva = dist.get(actual) + a.peso;
                    if (nueva < dist.get(a.destino)) {
                        dist.put(a.destino, nueva);
                        previo.put(a.destino, actual);
                    }
                }
            }
        }

        return dist;
    }

    public static Map<Integer, Integer> calcularPrevios(List<Nodo> nodos, List<Arco> arcos, int inicio) {
        Map<Integer, Integer> dist = new HashMap<>();
        Map<Integer, Integer> previo = new HashMap<>();
        Set<Integer> visitados = new HashSet<>();

        for (Nodo n : nodos) {
            dist.put(n.id, Integer.MAX_VALUE);
            previo.put(n.id, -1);
        }
        dist.put(inicio, 0);

        while (visitados.size() < nodos.size()) {
            Integer actual = null;
            int menor = Integer.MAX_VALUE;

            for (Nodo n : nodos) {
                if (!visitados.contains(n.id) && dist.get(n.id) < menor) {
                    menor = dist.get(n.id);
                    actual = n.id;
                }
            }

            if (actual == null) break;
            visitados.add(actual);

            for (Arco a : arcos) {
                if (a.origen == actual && !visitados.contains(a.destino)) {
                    int nueva = dist.get(actual) + a.peso;
                    if (nueva < dist.get(a.destino)) {
                        dist.put(a.destino, nueva);
                        previo.put(a.destino, actual);
                    }
                }
            }
        }

        return previo;
    }

    public static List<Integer> reconstruirRuta(Map<Integer, Integer> previo, int destino) {
        List<Integer> ruta = new ArrayList<>();
        int actual = destino;
        while (actual != -1) {
            ruta.add(0, actual);
            actual = previo.getOrDefault(actual, -1);
        }
        return ruta;
    }
}
