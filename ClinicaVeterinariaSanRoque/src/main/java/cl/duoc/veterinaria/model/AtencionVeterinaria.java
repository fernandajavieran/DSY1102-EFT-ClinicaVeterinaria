package cl.duoc.veterinaria.model;

import cl.duoc.veterinaria.exception.ValidacionNegocioException;

public abstract class AtencionVeterinaria implements AsegurableClinico {
    private String codigo;
    private String nombreMascota;
    private int diasHospitalizacion;
    private int tarifaBase;
    private EstadoAtencion estado;
    private Tutor tutor;

    public AtencionVeterinaria() {
        this.estado = EstadoAtencion.INGRESADO;
    }

    public AtencionVeterinaria(String codigo, String nombreMascota, int diasHospitalizacion,
                               int tarifaBase, EstadoAtencion estado, Tutor tutor) throws ValidacionNegocioException {
        setCodigo(codigo);
        setNombreMascota(nombreMascota);
        setDiasHospitalizacion(diasHospitalizacion);
        setTarifaBase(tarifaBase);
        setEstado(estado != null ? estado : EstadoAtencion.INGRESADO);
        setTutor(tutor);
    }

    public abstract int calcularCostoTotalAtencion();

    public int calcularCostoTotalAtencion(double porcentajeDescuento) throws ValidacionNegocioException {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 50) {
            throw new ValidacionNegocioException("El descuento debe estar entre 0% y 50%.");
        }
        int total = calcularCostoTotalAtencion();
        return (int) Math.round(total * (1 - (porcentajeDescuento / 100.0)));
    }

    public abstract String getTipoAtencion();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws ValidacionNegocioException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionNegocioException("El código de atención es obligatorio.");
        }
        String cod = codigo.trim().toUpperCase();
        if (!cod.matches("^[A-Z]{3}-\\d{3,4}$")) {
            throw new ValidacionNegocioException("El código debe tener 3 letras mayúsculas, guion y 3 o 4 dígitos (Ej: CON-101).");
        }
        this.codigo = cod;
    }

    public String getNombreMascota() {
        return nombreMascota;
    }

    public void setNombreMascota(String nombreMascota) throws ValidacionNegocioException {
        if (nombreMascota == null || nombreMascota.trim().isEmpty()) {
            throw new ValidacionNegocioException("El nombre de la mascota es obligatorio.");
        }
        this.nombreMascota = nombreMascota.trim();
    }

    public int getDiasHospitalizacion() {
        return diasHospitalizacion;
    }

    public void setDiasHospitalizacion(int diasHospitalizacion) throws ValidacionNegocioException {
        if (diasHospitalizacion < 0 || diasHospitalizacion > 15) {
            throw new ValidacionNegocioException("Los días de hospitalización deben estar entre 0 y 15 días.");
        }
        this.diasHospitalizacion = diasHospitalizacion;
    }

    public int getTarifaBase() {
        return tarifaBase;
    }

    public void setTarifaBase(int tarifaBase) throws ValidacionNegocioException {
        if (tarifaBase < 10000 || tarifaBase > 300000) {
            throw new ValidacionNegocioException("La tarifa base debe estar entre $10.000 y $300.000 CLP.");
        }
        this.tarifaBase = tarifaBase;
    }

    public EstadoAtencion getEstado() {
        return estado;
    }

    public void setEstado(EstadoAtencion estado) throws ValidacionNegocioException {
        if (estado == null) {
            throw new ValidacionNegocioException("El estado de la atención no puede ser nulo.");
        }
        this.estado = estado;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public void setTutor(Tutor tutor) throws ValidacionNegocioException {
        if (tutor == null) {
            throw new ValidacionNegocioException("Toda atención debe estar vinculada a un tutor.");
        }
        this.tutor = tutor;
    }
}