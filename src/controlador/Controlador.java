package controlador;

import algoritmos.AlgoritmoReemplazo;
import algoritmos.FIFO;
import algoritmos.LRU;
import algoritmos.OPT;
import modelo.MemoriaFisica;
import modelo.MemoriaVirtual;
import modelo.Resultado;
import modelo.TablaPaginas;

import java.util.List;

/**
 * Orquesta la interacción entre el modelo (memoria, tabla de páginas) y los
 * algoritmos de reemplazo, exponiendo operaciones simples que la vista puede
 * invocar directamente.
 */
public class Controlador {

    // ---- Estado de la Implementación 1 (traducción de direcciones) ----
    private MemoriaVirtual memoriaVirtual;
    private MemoriaFisica memoriaFisica;
    private TablaPaginas tablaPaginas;
    private int relojLogico = 0;

    /** Inicializa (o reinicia) el entorno de traducción de direcciones. */
    public void inicializarTraduccion(int tamanoMemoriaVirtual, int tamanoPagina, int numMarcos) {
        this.memoriaVirtual = new MemoriaVirtual(tamanoMemoriaVirtual, tamanoPagina);
        this.memoriaFisica = new MemoriaFisica(numMarcos, tamanoPagina);
        this.tablaPaginas = new TablaPaginas(memoriaVirtual.getNumPaginas());
        this.relojLogico = 0;
    }

    public MemoriaVirtual getMemoriaVirtual() {
        return memoriaVirtual;
    }

    public MemoriaFisica getMemoriaFisica() {
        return memoriaFisica;
    }

    public TablaPaginas getTablaPaginas() {
        return tablaPaginas;
    }

    /**
     * Traduce una dirección virtual a física. Si la página no está presente
     * (fallo de página), intenta cargarla en un marco libre. Si no hay
     * marcos libres, la traducción falla y se informa el error (en esta
     * implementación no se aplica reemplazo, solo se reporta memoria llena;
     * el reemplazo de páginas se estudia en la Implementación 2).
     */
    public Resultado.ResultadoTraduccion traducir(int direccionVirtual) {
        Resultado.ResultadoTraduccion r = new Resultado.ResultadoTraduccion();
        r.direccionVirtual = direccionVirtual;

        if (memoriaVirtual == null) {
            r.direccionFisica = -1;
            r.mensaje = "Debe inicializar la memoria antes de traducir";
            return r;
        }

        if (!memoriaVirtual.esDireccionValida(direccionVirtual)) {
            r.direccionFisica = -1;
            r.mensaje = "Direccion virtual fuera de rango (0.." + (memoriaVirtual.getTamanoTotal() - 1) + ")";
            return r;
        }

        int numeroPagina = memoriaVirtual.obtenerNumeroPagina(direccionVirtual);
        int desplazamiento = memoriaVirtual.obtenerDesplazamiento(direccionVirtual);
        r.numeroPagina = numeroPagina;
        r.desplazamiento = desplazamiento;
        relojLogico++;

        if (tablaPaginas.estaPresente(numeroPagina)) {
            r.falloPagina = false;
            tablaPaginas.marcarUso(numeroPagina, relojLogico);
        } else {
            r.falloPagina = true;
            int marcoLibre = memoriaFisica.buscarMarcoLibre();
            if (marcoLibre == -1) {
                r.direccionFisica = -1;
                r.marco = -1;
                r.mensaje = "Fallo de pagina: memoria fisica llena, no hay marcos disponibles";
                return r;
            }
            memoriaFisica.asignarMarco(marcoLibre, numeroPagina);
            tablaPaginas.cargarPagina(numeroPagina, marcoLibre, relojLogico);
        }

        int marco = tablaPaginas.obtenerMarco(numeroPagina);
        r.marco = marco;
        r.direccionFisica = marco * memoriaVirtual.getTamanoPagina() + desplazamiento;
        r.mensaje = r.falloPagina ? "Fallo de pagina resuelto: se cargo la pagina " + numeroPagina + " en el marco " + marco
                                   : "Acierto: la pagina ya estaba en el marco " + marco;
        return r;
    }

    // ---- Implementación 2 (reemplazo de páginas) ----

    public AlgoritmoReemplazo crearAlgoritmo(String nombre) {
        return switch (nombre.toUpperCase()) {
            case "FIFO" -> new FIFO();
            case "LRU" -> new LRU();
            case "OPT" -> new OPT();
            default -> throw new IllegalArgumentException("Algoritmo desconocido: " + nombre);
        };
    }

    public Resultado.ResultadoReemplazo ejecutarReemplazo(List<Integer> referencias, int numMarcos, String nombreAlgoritmo) {
        AlgoritmoReemplazo algoritmo = crearAlgoritmo(nombreAlgoritmo);
        return algoritmo.ejecutar(referencias, numMarcos);
    }
}
