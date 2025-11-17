package pruebas;

import algoritmos.RedAmistadesMinimaConectividad;
import algoritmos.RedAmistadesMinimaConectividad.Arista;
import java.util.*;

public class TestRedAmistadesMinimaConectividad {
    public static void main(String[] args) {
        Set<String> usuarios = new HashSet<>(Arrays.asList("A", "B", "C", "D", "E", "F"));

        List<Arista> aristas = Arrays.asList(
                new Arista("A", "B", 2),
                new Arista("A", "C", 3),
                new Arista("B", "C", 1),
                new Arista("B", "D", 1),
                new Arista("C", "D", 4),
                new Arista("C", "E", 6),
                new Arista("D", "E", 2),
                new Arista("D", "F", 5),
                new Arista("E", "F", 3));

        Map<String, String> nombres = new HashMap<>();
        nombres.put("A", "Ana");
        nombres.put("B", "Beto");
        nombres.put("C", "Carla");
        nombres.put("D", "Damián");
        nombres.put("E", "Elsa");
        nombres.put("F", "Fede");

        List<Arista> mst = RedAmistadesMinimaConectividad.construirMST(usuarios, aristas);

        RedAmistadesMinimaConectividad.mostrarMST(mst, nombres);
    }
}
