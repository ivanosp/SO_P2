package algoritmos;

import modelo.Resultado;

import java.util.List;

/**
 * Contrato que deben cumplir todas las estrategias de reemplazo de páginas.
 */
public interface AlgoritmoReemplazo {

    /** Nombre legible del algoritmo (FIFO, LRU, OPT...). */
    String getNombre();

    /**
     * Ejecuta la simulación completa sobre la cadena de referencias dada.
     *
     * @param referencias lista de números de página solicitados, en orden.
     * @param numMarcos   número de marcos disponibles en memoria física.
     * @return resultado detallado paso a paso.
     */
    Resultado.ResultadoReemplazo ejecutar(List<Integer> referencias, int numMarcos);
}
