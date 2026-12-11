package cl.duoc.veterinaria.model;

import cl.duoc.veterinaria.exception.ValidacionNegocioException;
import java.util.List;

public class AtencionPeluqueria extends AtencionVeterinaria {
    public static final List<String> TAMANOS_VALIDOS = List.of("Pequeño", "Mediano", "Grande");
    public static final List<String> EXTRAS_VALIDOS = List.of("Ninguno", "Baño Medicado", "Corte Sanitario");

    private String tamanoMascota;
    private String servicioExtra;

    public AtencionPeluqueria(String codigo, String nombreMascota, int diasHospitalizacion,
                              int tarifaBase, EstadoAtencion estado, Tutor tutor,
                              String tamanoMascota, String servicioExtra) throws ValidacionNegocioException {
        super(codigo, nombreMascota, diasHospitalizacion, tarifaBase, estado, tutor);
        setTamanoMascota(tamanoMascota);
        setServicioExtra(servicioExtra);
    }

    @Override
    public int calcularCostoTotalAtencion() {
        return getTarifaBase() + (5000 * getDiasHospitalizacion()) + 6000;
    }

    @Override
    public double calcularCobertura() {
        return calcularCostoTotalAtencion() * 0.10;
    }

    @Override
    public String generarIndicacionCuidado() {
        return "Peluquería tamaño " + tamanoMascota + " (Extra: " + servicioExtra + "): Evitar baños durante los próximos 7 días.";
    }

    @Override
    public String getTipoAtencion() {
        return "PELUQUERIA";
    }

    public String getTamanoMascota() {
        return tamanoMascota;
    }

    public void setTamanoMascota(String tamanoMascota) throws ValidacionNegocioException {
        if (tamanoMascota == null || !TAMANOS_VALIDOS.contains(tamanoMascota)) {
            throw new ValidacionNegocioException("Tamaño inválido. Opciones: Pequeño, Mediano, Grande.");
        }
        this.tamanoMascota = tamanoMascota;
    }

    public String getServicioExtra() {
        return servicioExtra;
    }

    public void setServicioExtra(String servicioExtra) throws ValidacionNegocioException {
        if (servicioExtra == null || !EXTRAS_VALIDOS.contains(servicioExtra)) {
            throw new ValidacionNegocioException("Servicio extra inválido. Opciones: Ninguno, Baño Medicado, Corte Sanitario.");
        }
        this.servicioExtra = servicioExtra;
    }
}