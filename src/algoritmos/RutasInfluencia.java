package algoritmos;

import java.util.*;

/**
 * Problema de Rutas de Influencia.
 * Paradigma: Backtracking con poda
 * Objetivo: Encontrar la cadena de influencia más efectiva entre dos usuarios.
 */
public class RutasInfluencia {
    private Map<String, List<String>> grafo;
    private List<List<String>> todasLasRutas;
    private List<Double> efectividades;
    private List<String> mejorCamino;
    private double mejorEfectividad;

    public RutasInfluencia() {
        this.grafo = new HashMap<>();
        this.todasLasRutas = new ArrayList<>();
        this.efectividades = new ArrayList<>();
        this.mejorCamino = null;
        this.mejorEfectividad = 0.0;
    }

    // Añade una conexión entre dos usuarios en el grafo.
    public void agregarConexion(String origen, String destino) {
        grafo.computeIfAbsent(origen, k -> new ArrayList<>()).add(destino);
    }

    // busca las cadenas entre usuarios usando backtracking con poda.
    public List<String> buscarCadenas(String origen, String destino) {
        Set<String> visitados = new HashSet<>();
        List<String> caminoActual = new ArrayList<>();
        todasLasRutas.clear();
        efectividades.clear();
        mejorCamino = null;
        mejorEfectividad = 0.0;

        caminoActual.add(origen);
        visitados.add(origen);

        backtrack(origen, destino, visitados, caminoActual);

        return mejorCamino;
    }

    /**
     * Retorna todas las rutas encontradas
     */
    public List<List<String>> obtenerTodasLasRutas() {
        return new ArrayList<>(todasLasRutas);
    }

    /**
     * Retorna las efectividades de todas las rutas
     */
    public List<Double> obtenerEfectividades() {
        return new ArrayList<>(efectividades);
    }

    /**
     * Implementa el backtracking con poda para encontrar TODAS las rutas válidas.
     */
    private void backtrack(String actual, String destino, Set<String> visitados, List<String> caminoActual) {
        // Caso base: llegamos al destino
        if (actual.equals(destino)) {
            double efectividadActual = evaluarCamino(caminoActual);

            // Guardar TODAS las rutas encontradas
            todasLasRutas.add(new ArrayList<>(caminoActual));
            efectividades.add(efectividadActual);

            // Actualizar la mejor si corresponde
            if (mejorCamino == null || efectividadActual > mejorEfectividad) {
                mejorCamino = new ArrayList<>(caminoActual);
                mejorEfectividad = efectividadActual;
            }
            return;
        }

        // PODA: verificar si el camino actual puede llevar a una solución válida
        if (!puedeMejorar(caminoActual, mejorCamino)) {
            return;
        }

        // ver vecinos
        List<String> vecinos = grafo.getOrDefault(actual, new ArrayList<>());
        for (String vecino : vecinos) {
            if (!visitados.contains(vecino)) {
                visitados.add(vecino);
                caminoActual.add(vecino);

                backtrack(vecino, destino, visitados, caminoActual);

                // volver para atras
                visitados.remove(vecino);
                caminoActual.remove(caminoActual.size() - 1);
            }
        }
    }

    /**
     * resolver la efectividad de un camino
     */
    private double evaluarCamino(List<String> camino) {

        if (camino.size() <= 1)
            return 0.0;

        double efectividad = 100.0; // Base inicial

        // Penalización por longitud
        efectividad /= camino.size();

        // Bonus por conexiones de nodos intermedios
        for (int i = 1; i < camino.size() - 1; i++) {
            String nodo = camino.get(i);
            int conexiones = grafo.getOrDefault(nodo, new ArrayList<>()).size();
            efectividad += conexiones * 0.5;
        }

        return efectividad;
    }

    /**
     * evaluar si puede mejorar el camino
     */
    private boolean puedeMejorar(List<String> caminoActual, List<String> mejorCamino) {
        if (mejorCamino == null)
            return true;

        if (caminoActual.size() > mejorCamino.size() * 1.5) {
            return false;
        }

        // estimacion de si hay nodos conectados
        String ultimoNodo = caminoActual.get(caminoActual.size() - 1);
        int conexionesRestantes = grafo.getOrDefault(ultimoNodo, new ArrayList<>()).size();
        return conexionesRestantes > 0;
    }

    /**
     * Muestra TODAS las rutas encontradas y destaca la mejor
     */
    public void mostrarTodasLasRutas(Map<String, String> nombresUsuarios) {
        System.out.println("\n╔════════════════════════════════════════════════════════╗");
        System.out.println("║       TODAS LAS RUTAS DE INFLUENCIA ENCONTRADAS       ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");

        if (todasLasRutas.isEmpty()) {
            System.out.println("\nNo existe conexión entre los usuarios.");
            return;
        }

        System.out.println("\nTotal de rutas válidas encontradas: " + todasLasRutas.size());
        System.out.println("\n" + "─".repeat(60));

        // Mostrar todas las rutas ordenadas por efectividad
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < todasLasRutas.size(); i++) {
            indices.add(i);
        }

        // Ordenar índices por efectividad descendente
        indices.sort((i1, i2) -> Double.compare(efectividades.get(i2), efectividades.get(i1)));

        for (int idx = 0; idx < indices.size(); idx++) {
            int i = indices.get(idx);
            List<String> ruta = todasLasRutas.get(i);
            double efectividad = efectividades.get(i);

            // Marcar la mejor ruta
            boolean esMejor = ruta.equals(mejorCamino);
            String marcador = esMejor ? " ÓPTIMA" : "";

            System.out.println("\nRuta #" + (idx + 1) + marcador);
            System.out.println("Longitud: " + (ruta.size() - 1) + " saltos | Efectividad: " +
                    String.format("%.2f", efectividad));
            System.out.print("Camino: ");

            for (int j = 0; j < ruta.size(); j++) {
                String usuarioId = ruta.get(j);
                String nombre = nombresUsuarios.getOrDefault(usuarioId, usuarioId);
                System.out.print(nombre);

                if (j < ruta.size() - 1) {
                    System.out.print(" - ");
                }
            }
            System.out.println();
        }

        System.out.println("\n" + "─".repeat(60));
        System.out.println("\nESTADÍSTICAS DE BÚSQUEDA:");
        System.out.println("   - Rutas totales encontradas: " + todasLasRutas.size());
        System.out.println("   - Mejor efectividad: " + String.format("%.2f", mejorEfectividad));

        // Calcular estadísticas
        double promedioSaltos = todasLasRutas.stream()
                .mapToInt(r -> r.size() - 1)
                .average()
                .orElse(0);
        int minSaltos = todasLasRutas.stream()
                .mapToInt(r -> r.size() - 1)
                .min()
                .orElse(0);
        int maxSaltos = todasLasRutas.stream()
                .mapToInt(r -> r.size() - 1)
                .max()
                .orElse(0);

        System.out.println("   - Promedio de saltos: " + String.format("%.1f", promedioSaltos));
        System.out.println("   - Ruta más corta: " + minSaltos + " saltos");
        System.out.println("   - Ruta más larga: " + maxSaltos + " saltos");
    }
}