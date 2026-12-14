package es.smartocupation.modelo;

/** Situación de los cobros de un alquiler. */
public enum EstadoCobro {
    AL_CORRIENTE("Al corriente"),
    PENDIENTE("Pendiente"),
    IMPAGADO("Impagado"),
    FINALIZADO("Finalizado");

    private final String texto;

    EstadoCobro(String texto) {
        this.texto = texto;
    }

    @Override
    public String toString() {
        return texto;
    }
}
