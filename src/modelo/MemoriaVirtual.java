package modelo;

/**
 * Representa el espacio de direcciones virtual de un proceso.
 * Se encarga de descomponer una dirección virtual en (número de página, desplazamiento).
 */
public class MemoriaVirtual {

    private final int tamañoTotal;   // tamaño total del espacio virtual (bytes)
    private final int tamañoPagina;  // tamaño de cada página (bytes)
    private final int numPaginas;
    private final int bitsDesplazamiento;

    public MemoriaVirtual(int tamañoTotal, int tamañoPagina) {
        if (tamañoPagina <= 0 || (tamañoPagina & (tamañoPagina - 1)) != 0) {
            throw new IllegalArgumentException("El tamaño de página debe ser potencia de 2 y mayor que 0");
        }
        this.tamañoTotal = tamañoTotal;
        this.tamañoPagina = tamañoPagina;
        this.numPaginas = (int) Math.ceil((double) tamañoTotal / tamañoPagina);
        this.bitsDesplazamiento = (int) (Math.log(tamañoPagina) / Math.log(2));
    }

    public int getTamanoTotal() {
        return tamañoTotal;
    }

    public int getTamanoPagina() {
        return tamañoPagina;
    }

    public int getNumPaginas() {
        return numPaginas;
    }

    public int obtenerNumeroPagina(int direccionVirtual) {
        return direccionVirtual >> bitsDesplazamiento;
    }

    public int obtenerDesplazamiento(int direccionVirtual) {
        int mascara = tamañoPagina - 1;
        return direccionVirtual & mascara;
    }

    public boolean esDireccionValida(int direccionVirtual) {
        return direccionVirtual >= 0 && direccionVirtual < tamañoTotal;
    }
}
