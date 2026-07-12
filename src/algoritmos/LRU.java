package algoritmos;

import modelo.Resultado;

import java.util.ArrayList;
import java.util.List;

/**
 * Algoritmo LRU (Least Recently Used): se reemplaza la página que no ha sido
 * utilizada durante más tiempo. Estructura de datos clave: un mapa de
 * "página -> instante del último uso" que se actualiza en cada referencia.
 */
public class LRU implements AlgoritmoReemplazo {

    @Override
    public String getNombre() {
        return "LRU";
    }

    @Override
    public Resultado.ResultadoReemplazo ejecutar(List<Integer> referencias, int numMarcos) {
        Resultado.ResultadoReemplazo resultado = new Resultado.ResultadoReemplazo();
        resultado.algoritmo = getNombre();

        List<Integer> marcos = new ArrayList<>();
        java.util.Map<Integer, Integer> ultimoUso = new java.util.HashMap<>();

        for (int i = 0; i < referencias.size(); i++) {
            int pagina = referencias.get(i);
            Resultado.PasoReemplazo paso = new Resultado.PasoReemplazo(i + 1, pagina);

            boolean hit = marcos.contains(pagina);

            if (hit) {
                paso.fallo = false;
                resultado.totalAciertos++;
            } else {
                paso.fallo = true;
                resultado.totalFallos++;

                if (marcos.size() < numMarcos) {
                    marcos.add(pagina);
                } else {
                    // Buscar la página con el instante de último uso más antiguo
                    int victima = marcos.get(0);
                    int menorTiempo = ultimoUso.getOrDefault(victima, -1);
                    for (int p : marcos) {
                        int t = ultimoUso.getOrDefault(p, -1);
                        if (t < menorTiempo) {
                            menorTiempo = t;
                            victima = p;
                        }
                    }
                    int idx = marcos.indexOf(victima);
                    marcos.set(idx, pagina);
                    paso.paginaReemplazada = victima;
                    ultimoUso.remove(victima);
                }
            }

            ultimoUso.put(pagina, i);
            paso.estadoMarcos = snapshot(marcos, numMarcos);
            resultado.pasos.add(paso);
        }

        return resultado;
    }

    private List<Integer> snapshot(List<Integer> marcos, int numMarcos) {
        List<Integer> estado = new ArrayList<>(marcos);
        while (estado.size() < numMarcos) {
            estado.add(-1);
        }
        return estado;
    }
}
