package modelo;

/**
 * Representa una página lógica dentro de la memoria virtual de un proceso.
 * Cada página puede estar o no cargada en un marco de memoria física.
 */
public class Pagina {

    private final int numero;
    private int marcoAsignado; // -1 si no está cargada en memoria física
    private boolean presente;
    private boolean referenciada;
    private boolean modificada;
    private int tiempoCarga;      // "instante" (paso lógico) en que se cargó (útil para FIFO)
    private int tiempoUltimoUso;  // último paso lógico en que fue referenciada (útil para LRU)

    public Pagina(int numero) {
        this.numero = numero;
        this.marcoAsignado = -1;
        this.presente = false;
        this.referenciada = false;
        this.modificada = false;
        this.tiempoCarga = -1;
        this.tiempoUltimoUso = -1;
    }

    public int getNumero() {
        return numero;
    }

    public int getMarcoAsignado() {
        return marcoAsignado;
    }

    public void setMarcoAsignado(int marcoAsignado) {
        this.marcoAsignado = marcoAsignado;
    }

    public boolean isPresente() {
        return presente;
    }

    public void setPresente(boolean presente) {
        this.presente = presente;
    }

    public boolean isReferenciada() {
        return referenciada;
    }

    public void setReferenciada(boolean referenciada) {
        this.referenciada = referenciada;
    }

    public boolean isModificada() {
        return modificada;
    }

    public void setModificada(boolean modificada) {
        this.modificada = modificada;
    }

    public int getTiempoCarga() {
        return tiempoCarga;
    }

    public void setTiempoCarga(int tiempoCarga) {
        this.tiempoCarga = tiempoCarga;
    }

    public int getTiempoUltimoUso() {
        return tiempoUltimoUso;
    }

    public void setTiempoUltimoUso(int tiempoUltimoUso) {
        this.tiempoUltimoUso = tiempoUltimoUso;
    }

    @Override
    public String toString() {
        return "Pagina{" +
                "numero=" + numero +
                ", marco=" + marcoAsignado +
                ", presente=" + presente +
                '}';
    }
}
