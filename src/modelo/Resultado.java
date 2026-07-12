package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Contenedor de los resultados producidos por los dos simuladores:
 * (1) Traducción de direcciones virtuales a físicas.
 * (2) Reemplazo de páginas.
 */
public class Resultado {

    /** Resultado de traducir UNA dirección virtual. */
    public static class ResultadoTraduccion {
        public int direccionVirtual;
        public int numeroPagina;
        public int desplazamiento;
        public int marco;           // -1 si hubo fallo y no se pudo cargar
        public int direccionFisica;  // -1 si no se pudo traducir
        public boolean falloPagina;
        public String mensaje;

        @Override
        public String toString() {
            if (direccionFisica == -1) {
                return "VA=" + direccionVirtual + " -> FALLO (" + mensaje + ")";
            }
            return "VA=" + direccionVirtual + " -> PA=" + direccionFisica +
                    (falloPagina ? " (fallo de pagina resuelto)" : " (acierto)");
        }
    }

    /** Un paso (una referencia procesada) dentro de la simulación de reemplazo. */
    public static class PasoReemplazo {
        public int paso;
        public int paginaSolicitada;
        public boolean fallo;
        public Integer paginaReemplazada; // null si no hubo que reemplazar nada
        public List<Integer> estadoMarcos; // snapshot de marcos tras procesar la referencia (-1 = vacío)

        public PasoReemplazo(int paso, int paginaSolicitada) {
            this.paso = paso;
            this.paginaSolicitada = paginaSolicitada;
            this.estadoMarcos = new ArrayList<>();
        }
    }

    /** Resultado completo de ejecutar un algoritmo de reemplazo sobre una cadena de referencias. */
    public static class ResultadoReemplazo {
        public String algoritmo;
        public List<PasoReemplazo> pasos = new ArrayList<>();
        public int totalFallos;
        public int totalAciertos;

        public double getTasaFallos() {
            int total = totalFallos + totalAciertos;
            return total == 0 ? 0 : (double) totalFallos / total;
        }
    }
}
