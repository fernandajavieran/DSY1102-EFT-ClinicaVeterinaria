package cl.duoc.veterinaria.model;

import cl.duoc.veterinaria.exception.ValidacionNegocioException;

public class Tutor {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Tutor() {
    }

    public Tutor(String rut, String nombreCompleto, String telefono) throws ValidacionNegocioException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws ValidacionNegocioException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new ValidacionNegocioException("El RUT del tutor es obligatorio.");
        }
        String rutLimpio = rut.trim().toUpperCase().replace(".", "");
        if (!rutLimpio.matches("^\\d{7,8}-[0-9K]$")) {
            throw new ValidacionNegocioException("El RUT debe tener formato válido sin puntos y con guion (Ej: 12345678-5).");
        }
        this.rut = rutLimpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionNegocioException {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new ValidacionNegocioException("El nombre completo del tutor es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionNegocioException {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new ValidacionNegocioException("El teléfono del tutor debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}