package algoritmos;

import java.util.*;

/**
 * Problema de Red de Amistades: Mínima Conectividad
 * Paradigma: Algoritmo Greedy - Kruskal para MST
 * Objetivo: Determinar el conjunto mínimo de conexiones necesarias para
 * asegurar que todos los usuarios estén conectados entre sí.
 */
public class RedAmistadesMinimaConectividad {

    /**
     * representa una arista (conexión) entre dos usuarios con un costo
     */
    public static class Arista implements Comparable<Arista> {
        String usuario1;
        String usuario2;
        int peso; // costo de la conexión

        public Arista(String usuario1, String usuario2, int peso) {
            this.usuario1 = usuario1;
            this.usuario2 = usuario2;
            this.peso = peso;
        }

        @Override
        public int compareTo(Arista otra) {
            return Integer.compare(this.peso, otra.peso);
        }

        @Override
        public String toString() {
            return usuario1 + " - " + usuario2 + " (costo: " + peso + ")";
        }
    }

    /**
     * Union-Find (Union de conjuntos disjuntos) para no generar ciclos
     */
    private static class UnionFind {
        private Map<String, String> padre;
        private Map<String, Integer> rango;

        public UnionFind(Set<String> usuarios) {
            padre = new HashMap<>();
            rango = new HashMap<>();

            // Inicializar: cada usuario es su propio padre
            for (String usuario : usuarios) {
                padre.put(usuario, usuario);
                rango.put(usuario, 0);
            }
        }

        // encuentra el representante del conjunto (con compresión de caminos)
        public String find(String usuario) {
            if (!padre.get(usuario).equals(usuario)) {
                // apuntar directamente a la raíz
                padre.put(usuario, find(padre.get(usuario)));
            }
            return padre.get(usuario);
        }

        /**
         * une dos conjuntos (por rango para mantener árbol balanceado)
         * retorna true si se unieron, false si ya estaban en el mismo conjunto
         */
        public boolean union(String usuario1, String usuario2) {
            String raiz1 = find(usuario1);
            String raiz2 = find(usuario2);

            // ya estan en el mismo conjunto (crearían ciclo)
            if (raiz1.equals(raiz2)) {
                return false;
            }

            // caso 2 - estan en conjuntos diferentes
            // Unión por rango: el árbol más pequeño apunta al más grande
            int rango1 = rango.get(raiz1);
            int rango2 = rango.get(raiz2);

            if (rango1 < rango2) {
                padre.put(raiz1, raiz2);
            } else if (rango1 > rango2) {
                padre.put(raiz2, raiz1);
            } else {
                padre.put(raiz2, raiz1);
                rango.put(raiz1, rango1 + 1);
            }

            return true;
        }
    }

    /**
     * algoritmo de KRUSKAL para encontrar el MST
     * estrategia Greedy: selecciona aristas de menor peso sin crear ciclos
     * 
     * toma el conjunto de usuarios y las aristas posibles y retorna la lista de
     * aristas del MST
     */
    public static List<Arista> construirMST(Set<String> usuarios, List<Arista> aristas) {
        List<Arista> mst = new ArrayList<>();
        int costoTotal = 0;

        // Ordenar aristas por peso (estrategia Greedy)
        Collections.sort(aristas);

        // Inicializar Union-Find
        UnionFind uf = new UnionFind(usuarios);

        System.out.println("\n=== ALGORITMO DE KRUSKAL (MST) ===");
        System.out.println("Estrategia Greedy: Seleccionar aristas de menor costo sin crear ciclos");

        // Mostrar tabla inicial de aristas ordenadas
        mostrarTablaKruskal(aristas);

        System.out.println("\nProcesando aristas en orden de costo creciente...\n");

        int aristasConsideradas = 0;
        int aristasDescartadas = 0;

        // procesar aristas en orden ascendente de peso
        for (Arista arista : aristas) {
            aristasConsideradas++;

            // Intentar unir los dos usuarios
            if (uf.union(arista.usuario1, arista.usuario2)) {
                // si no crea ciclo agregar al mst
                mst.add(arista);
                costoTotal += arista.peso;
                System.out.println("AGREGADA: " + arista);

                // n-1 aristas para n vertices
                if (mst.size() == usuarios.size() - 1) {
                    System.out.println("\n¡MST completo! (n-1 aristas alcanzadas)");
                    break;
                }
            } else {
                // descartar porque crea ciclo
                aristasDescartadas++;
                System.out.println("Descartada: " + arista + " (crearía ciclo)");
            }
        }

        System.out.println("\n=== RESULTADOS ===");
        System.out.println("Aristas consideradas: " + aristasConsideradas);
        System.out.println("Aristas descartadas (ciclos): " + aristasDescartadas);
        System.out.println("Aristas en el MST: " + mst.size());
        System.out.println("Costo total mínimo: " + costoTotal);

        // identificar usuarios fuera del MST
        Set<String> usuariosEnMST = new HashSet<>();
        for (Arista arista : mst) {
            usuariosEnMST.add(arista.usuario1);
            usuariosEnMST.add(arista.usuario2);
        }

        Set<String> usuariosFuera = new HashSet<>(usuarios);
        usuariosFuera.removeAll(usuariosEnMST);

        if (!usuariosFuera.isEmpty()) {
            System.out.println("\nUSUARIOS FUERA DEL MST: " + usuariosFuera.size());
            System.out.println("(Sin conexiones de amistad/aislados)");
            for (String usuario : usuariosFuera) {
                System.out.println("  - " + usuario);
            }
        } else {
            System.out.println("\nTodos los usuarios están incluidos en el MST");
        }

        return mst;
    }

    // muestra el mst en consola con detalles
    public static void mostrarMST(List<Arista> mst, Map<String, String> nombresUsuarios) {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║          RED DE MÍNIMA CONECTIVIDAD (MST)                ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");

        if (mst.isEmpty()) {
            System.out.println("No se pudo construir el MST (grafo desconectado o sin aristas).");
            return;
        }

        System.out.println("\nConexiones mínimas necesarias:\n");

        // Identificar usuarios incluidos en el MST
        Set<String> usuariosEnMST = new HashSet<>();
        int costoTotal = 0;

        for (int i = 0; i < mst.size(); i++) {
            Arista arista = mst.get(i);
            usuariosEnMST.add(arista.usuario1);
            usuariosEnMST.add(arista.usuario2);

            String nombre1 = nombresUsuarios.getOrDefault(arista.usuario1, arista.usuario1);
            String nombre2 = nombresUsuarios.getOrDefault(arista.usuario2, arista.usuario2);

            System.out.printf("%2d. %s - %s (costo: %d)\n",
                    i + 1, nombre1, nombre2, arista.peso);

            costoTotal += arista.peso;
        }

        System.out.println("\n═════════════════════════════════════════");
        System.out.println("Total de conexiones: " + mst.size());
        System.out.println("Costo total mínimo: " + costoTotal);
        System.out.println("Usuarios conectados en MST: " + usuariosEnMST.size());

        // Identificar usuarios fuera del MST
        Set<String> todosLosUsuarios = nombresUsuarios.keySet();
        Set<String> usuariosFuera = new HashSet<>(todosLosUsuarios);
        usuariosFuera.removeAll(usuariosEnMST);

        if (!usuariosFuera.isEmpty()) {
            System.out.println("\nUSUARIOS EXCLUIDOS DEL MST: " + usuariosFuera.size());
            System.out.println("(Sin amistades/aislados en la red):");
            for (String usuarioId : usuariosFuera) {
                String nombre = nombresUsuarios.getOrDefault(usuarioId, usuarioId);
                System.out.println("  - " + nombre + " (" + usuarioId + ")");
            }
        } else {
            System.out.println("\nTodos los usuarios están conectados en el MST");
        }
    }

    // muestra la tabla de aristas ordenadas por costo (tabla de Kruskal)
    private static void mostrarTablaKruskal(List<Arista> aristas) {
        System.out.println("\n┌───────────────────────────┐");
        System.out.println("│      TABLA DE KRUSKAL     │");
        System.out.println("├────────┬─────────┬────────┤");
        System.out.println("│ Origen │ Destino │  Costo │");
        System.out.println("├────────┼─────────┼────────┤");

        for (Arista arista : aristas) {
            System.out.printf("│   %-4s │   %-5s │   %-4d │%n",
                    arista.usuario1, arista.usuario2, arista.peso);
        }

        System.out.println("└────────┴─────────┴────────┘");
    }
}
