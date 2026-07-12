package algoritmos;

import modelo.Resultado;

import java.util.ArrayList;
import java.util.List;

/**
 * Algoritmo OPT / MIN (óptimo de Belady): se reemplaza la página que no se
 * volverá a usar durante más tiempo hacia el futuro (o que nunca se vuelve a
 * usar). Requiere conocer por adelantado toda la cadena de referencias, por lo
 * que solo es aplicable en un simulador (no en un sistema real).
 */
public class OPT implements AlgoritmoReemplazo {

    @Override
    public String getNombre() {
        return "OPT";
    }

    @Override
    public Resultado.ResultadoReemplazo ejecutar(List<Integer> referencias, int numMarcos) {
        Resultado.ResultadoReemplazo resultado = new Resultado.ResultadoReemplazo();
        resultado.algoritmo = getNombre();

        List<Integer> marcos = new ArrayList<>();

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
                    int victima = elegirVictima(marcos, referencias, i);
                    int idx = marcos.indexOf(victima);
                    marcos.set(idx, pagina);
                    paso.paginaReemplazada = victima;
                }
            }

            paso.estadoMarcos = snapshot(marcos, numMarcos);
            resultado.pasos.add(paso);
        }

        return resultado;
    }

    /**
     * Elige como víctima la página cuyo próximo uso está más lejos en el
     * futuro. Si una página no se vuelve a usar, es la víctima ideal.
     */
    private int elegirVictima(List<Integer> marcos, List<Integer> referencias, int posicionActual) {
        int victima = -1;
        int distanciaMaxima = -1;

        for (int pagina : marcos) {
            int distancia = distanciaProximoUso(referencias, posicionActual, pagina);
            if (distancia > distanciaMaxima) {
                distanciaMaxima = distancia;
                victima = pagina;
            }
        }
        return victima;
    }

    private int distanciaProximoUso(List<Integer> referencias, int posicionActual, int pagina) {
        for (int j = posicionActual + 1; j < referencias.size(); j++) {
            if (referencias.get(j) == pagina) {
                return j - posicionActual;
            }
        }
        return Integer.MAX_VALUE; // nunca se vuelve a usar
    }

    private List<Integer> snapshot(List<Integer> marcos, int numMarcos) {
        List<Integer> estado = new ArrayList<>(marcos);
        while (estado.size() < numMarcos) {
            estado.add(-1);
        }
        return estado;
    }
}
