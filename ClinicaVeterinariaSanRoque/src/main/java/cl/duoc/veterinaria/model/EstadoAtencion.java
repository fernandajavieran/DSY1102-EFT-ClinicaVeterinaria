package cl.duoc.veterinaria.model;

public enum EstadoAtencion {
    INGRESADO,
    EN_ATENCION,
    EN_OBSERVACION,
    ALTA_ENTREGADA;

    public EstadoAtencion siguienteEstado() {
        return switch (this) {
            case INGRESADO -> EN_ATENCION;
            case EN_ATENCION -> EN_OBSERVACION;
            case EN_OBSERVACION -> ALTA_ENTREGADA;
            case ALTA_ENTREGADA -> ALTA_ENTREGADA;
        };
    }
}