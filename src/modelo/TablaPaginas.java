package modelo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tabla de páginas de un solo nivel: mapea número de página -> entrada (Pagina).
 */
public class TablaPaginas {

    private final Map<Integer, Pagina> entradas;

    public TablaPaginas(int numPaginas) {
        entradas = new LinkedHashMap<>();
        for (int i = 0; i < numPaginas; i++) {
            entradas.put(i, new Pagina(i));
        }
    }

    public Pagina obtenerPagina(int numeroPagina) {
        return entradas.get(numeroPagina);
    }

    public boolean existePagina(int numeroPagina) {
        return entradas.containsKey(numeroPagina);
    }

    public boolean estaPresente(int numeroPagina) {
        Pagina p = entradas.get(numeroPagina);
        return p != null && p.isPresente();
    }

    public int obtenerMarco(int numeroPagina) {
        Pagina p = entradas.get(numeroPagina);
        return (p == null) ? -1 : p.getMarcoAsignado();
    }

    public void cargarPagina(int numeroPagina, int marco, int tiempoActual) {
        Pagina p = entradas.get(numeroPagina);
        p.setMarcoAsignado(marco);
        p.setPresente(true);
        p.setTiempoCarga(tiempoActual);
        p.setTiempoUltimoUso(tiempoActual);
    }

    public void marcarUso(int numeroPagina, int tiempoActual) {
        Pagina p = entradas.get(numeroPagina);
        p.setReferenciada(true);
        p.setTiempoUltimoUso(tiempoActual);
    }

    public void invalidar(int numeroPagina) {
        Pagina p = entradas.get(numeroPagina);
        p.setPresente(false);
        p.setMarcoAsignado(-1);
    }

    public Map<Integer, Pagina> getEntradas() {
        return entradas;
    }

    public int getNumPaginas() {
        return entradas.size();
    }
}
