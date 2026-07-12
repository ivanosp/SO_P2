package algoritmos;

import modelo.Resultado;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Algoritmo FIFO (First In, First Out): se reemplaza la página que lleva
 * más tiempo en memoria, sin importar si fue usada recientemente.
 * Estructura de datos clave: una cola (Deque) que registra el orden de llegada.
 */
public class FIFO implements AlgoritmoReemplazo {

    @Override
    public String getNombre() {
        return "FIFO";
    }

    @Override
    public Resultado.ResultadoReemplazo ejecutar(List<Integer> referencias, int numMarcos) {
        Resultado.ResultadoReemplazo resultado = new Resultado.ResultadoReemplazo();
        resultado.algoritmo = getNombre();

        List<Integer> marcos = new ArrayList<>();          // páginas actualmente en memoria (orden de marco)
        Deque<Integer> colaFIFO = new ArrayDeque<>();       // orden de llegada para saber a quién sacar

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
                    colaFIFO.addLast(pagina);
                } else {
                    int victima = colaFIFO.pollFirst();
                    int idx = marcos.indexOf(victima);
                    marcos.set(idx, pagina);
                    colaFIFO.addLast(pagina);
                    paso.paginaReemplazada = victima;
                }
            }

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
