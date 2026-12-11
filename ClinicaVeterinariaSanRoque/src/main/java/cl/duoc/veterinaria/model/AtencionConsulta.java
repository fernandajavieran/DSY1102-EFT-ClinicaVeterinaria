package cl.duoc.veterinaria.model;

import cl.duoc.veterinaria.exception.ValidacionNegocioException;
import java.util.List;

public class AtencionConsulta extends AtencionVeterinaria {
    public static final List<String> TIPOS_VALIDOS = List.of("General", "Vacunación", "Urgencia");

    private double pesoKg;
    private String tipoConsulta;

    public AtencionConsulta(String codigo, String nombreMascota, int diasHospitalizacion,
                            int tarifaBase, EstadoAtencion estado, Tutor tutor,
                            double pesoKg, String tipoConsulta) throws ValidacionNegocioException {
        super(codigo, nombreMascota, diasHospitalizacion, tarifaBase, estado, tutor);
        setPesoKg(pesoKg);
        setTipoConsulta(tipoConsulta);
    }

    @Override
    public int calcularCostoTotalAtencion() {
        int total = getTarifaBase() + (5000 * getDiasHospitalizacion());
        if ("Urgencia".equalsIgnoreCase(tipoConsulta)) {
            total += 12000;
        }
        return total;
    }

    @Override
    public double calcularCobertura() {
        return calcularCostoTotalAtencion() * 0.15;
    }

    @Override
    public String generarIndicacionCuidado() {
        return "Consulta (" + tipoConsulta + ") - Peso " + pesoKg + " kg: Mantener hidratación y observar evolución por 24 horas.";
    }

    @Override
    public String getTipoAtencion() {
        return "CONSULTA";
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) throws ValidacionNegocioException {
        if (pesoKg < 0.5 || pesoKg > 90.0) {
            throw new ValidacionNegocioException("El peso debe estar entre 0.5 y 90.0 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public String getTipoConsulta() {
        return tipoConsulta;
    }

    public void setTipoConsulta(String tipoConsulta) throws ValidacionNegocioException {
        if (tipoConsulta == null || !TIPOS_VALIDOS.contains(tipoConsulta)) {
            throw new ValidacionNegocioException("Tipo de consulta inválido. Opciones: General, Vacunación, Urgencia.");
        }
        this.tipoConsulta = tipoConsulta;
    }
}