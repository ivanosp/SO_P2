package modelo;

/**
 * Representa un marco (frame) de la memoria física.
 */
public class Marco {

    private final int id;
    private boolean libre;
    private Integer paginaAsignada; // número de página que ocupa el marco (null si libre)

    public Marco(int id) {
        this.id = id;
        this.libre = true;
        this.paginaAsignada = null;
    }

    public int getId() {
        return id;
    }

    public boolean isLibre() {
        return libre;
    }

    public Integer getPaginaAsignada() {
        return paginaAsignada;
    }

    public void asignar(int numeroPagina) {
        this.paginaAsignada = numeroPagina;
        this.libre = false;
    }

    public void liberar() {
        this.paginaAsignada = null;
        this.libre = true;
    }

    @Override
    public String toString() {
        return libre ? ("Marco " + id + " [libre]") : ("Marco " + id + " [pagina " + paginaAsignada + "]");
    }
}
