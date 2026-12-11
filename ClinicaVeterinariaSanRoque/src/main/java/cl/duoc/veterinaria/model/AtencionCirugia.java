package cl.duoc.veterinaria.model;

import cl.duoc.veterinaria.exception.ValidacionNegocioException;

public class AtencionCirugia extends AtencionVeterinaria {
    private int duracionMinutos;
    private boolean requiereAnestesiaGeneral;

    public AtencionCirugia(String codigo, String nombreMascota, int diasHospitalizacion,
                           int tarifaBase, EstadoAtencion estado, Tutor tutor,
                           int duracionMinutos, boolean requiereAnestesiaGeneral) throws ValidacionNegocioException {
        super(codigo, nombreMascota, diasHospitalizacion, tarifaBase, estado, tutor);
        setDuracionMinutos(duracionMinutos);
        setRequiereAnestesiaGeneral(requiereAnestesiaGeneral);
    }

    @Override
    public int calcularCostoTotalAtencion() {
        int total = getTarifaBase() + (5000 * getDiasHospitalizacion());
        if (requiereAnestesiaGeneral) {
            total += 25000;
        }
        if (duracionMinutos > 90) {
            total += 10000;
        }
        return total;
    }

    @Override
    public double calcularCobertura() {
        return calcularCostoTotalAtencion() * (requiereAnestesiaGeneral ? 0.25 : 0.15);
    }

    @Override
    public String generarIndicacionCuidado() {
        String anestesia = requiereAnestesiaGeneral ? "con anestesia general (ayuno post-operatorio 6h)" : "con anestesia local";
        return "Cirugía de " + duracionMinutos + " min " + anestesia + ": Usar collar isabelino y limpiar herida cada 12 horas.";
    }

    @Override
    public String getTipoAtencion() {
        return "CIRUGIA";
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) throws ValidacionNegocioException {
        if (duracionMinutos < 15 || duracionMinutos > 360) {
            throw new ValidacionNegocioException("La duración de la cirugía debe estar entre 15 y 360 minutos.");
        }
        this.duracionMinutos = duracionMinutos;
    }

    public boolean isRequiereAnestesiaGeneral() {
        return requiereAnestesiaGeneral;
    }

    public void setRequiereAnestesiaGeneral(boolean requiereAnestesiaGeneral) {
        this.requiereAnestesiaGeneral = requiereAnestesiaGeneral;
    }
}