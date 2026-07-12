package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa la memoria física del sistema, compuesta por N marcos de un
 * tamaño fijo (tamañoMarco == tamañoPagina, esquema de paginación simple).
 */
public class MemoriaFisica {

    private final Marco[] marcos;
    private final int tamanoMarco;

    public MemoriaFisica(int numMarcos, int tamanoMarco) {
        this.tamanoMarco = tamanoMarco;
        this.marcos = new Marco[numMarcos];
        for (int i = 0; i < numMarcos; i++) {
            this.marcos[i] = new Marco(i);
        }
    }

    public int getNumMarcos() {
        return marcos.length;
    }

    public int getTamanoMarco() {
        return tamanoMarco;
    }

    public int getTamanoTotal() {
        return marcos.length * tamanoMarco;
    }

    public Marco[] getMarcos() {
        return marcos;
    }

    /** Busca el primer marco libre. Retorna -1 si no hay ninguno disponible. */
    public int buscarMarcoLibre() {
        for (Marco m : marcos) {
            if (m.isLibre()) {
                return m.getId();
            }
        }
        return -1;
    }

    public void asignarMarco(int idMarco, int numeroPagina) {
        marcos[idMarco].asignar(numeroPagina);
    }

    public void liberarMarco(int idMarco) {
        marcos[idMarco].liberar();
    }

    public boolean estaLlena() {
        return buscarMarcoLibre() == -1;
    }

    /** Retorna una lista con el número de página que ocupa cada marco (-1 si está libre). */
    public List<Integer> obtenerEstado() {
        List<Integer> estado = new ArrayList<>();
        for (Marco m : marcos) {
            estado.add(m.isLibre() ? -1 : m.getPaginaAsignada());
        }
        return estado;
    }
}
