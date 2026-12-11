package cl.duoc.veterinaria.repository;

import cl.duoc.veterinaria.dao.AtencionVeterinariaDAO;
import cl.duoc.veterinaria.dao.TutorDAO;
import cl.duoc.veterinaria.exception.PersistenciaException;
import cl.duoc.veterinaria.exception.ValidacionNegocioException;
import cl.duoc.veterinaria.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ClinicaRepository {
    private static final int MAX_ATENCIONES_ACTIVAS_POR_TUTOR = 3;
    private static final int CUPO_MAX_CONSULTA = 12;
    private static final int CUPO_MAX_CIRUGIA = 4;
    private static final int CUPO_MAX_PELUQUERIA = 6;

    private final TutorDAO tutorDAO;
    private final AtencionVeterinariaDAO atencionDAO;
    private final List<AtencionVeterinaria> cacheAtenciones;

    public ClinicaRepository() throws PersistenciaException {
        this.tutorDAO = new TutorDAO();
        this.atencionDAO = new AtencionVeterinariaDAO();
        this.cacheAtenciones = new ArrayList<>();
        sincronizarDesdeBD();
    }

    public void sincronizarDesdeBD() throws PersistenciaException {
        cacheAtenciones.clear();
        cacheAtenciones.addAll(atencionDAO.listarTodas());
    }

    public List<AtencionVeterinaria> obtenerTodas() {
        return new ArrayList<>(cacheAtenciones);
    }

    public List<Tutor> obtenerTodosTutores() throws PersistenciaException {
        return tutorDAO.listarTodos();
    }

    public Optional<Tutor> buscarTutorPorRut(String rut) throws PersistenciaException {
        return tutorDAO.buscarPorRut(rut);
    }

    public void registrarAtencion(AtencionVeterinaria nueva) throws ValidacionNegocioException, PersistenciaException {
        boolean existeCodigo = cacheAtenciones.stream()
                .anyMatch(a -> a.getCodigo().equalsIgnoreCase(nueva.getCodigo()));
        if (existeCodigo) {
            throw new ValidacionNegocioException("Ya existe una atención registrada con el código " + nueva.getCodigo() + ".");
        }

        validarReglasDeCapacidad(nueva, null);

        tutorDAO.guardar(nueva.getTutor());
        atencionDAO.insertar(nueva);
        cacheAtenciones.add(nueva);
    }

    public void actualizarAtencion(AtencionVeterinaria editada) throws ValidacionNegocioException, PersistenciaException {
        AtencionVeterinaria existente = cacheAtenciones.stream()
                .filter(a -> a.getCodigo().equalsIgnoreCase(editada.getCodigo()))
                .findFirst()
                .orElseThrow(() -> new ValidacionNegocioException("No se encontró la atención con código " + editada.getCodigo() + "."));

        validarReglasDeCapacidad(editada, existente.getCodigo());

        tutorDAO.guardar(editada.getTutor());
        atencionDAO.actualizar(editada);

        int idx = cacheAtenciones.indexOf(existente);
        cacheAtenciones.set(idx, editada);
    }

    public void avanzarEstado(String codigo) throws ValidacionNegocioException, PersistenciaException {
        AtencionVeterinaria atencion = cacheAtenciones.stream()
                .filter(a -> a.getCodigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() -> new ValidacionNegocioException("No se encontró la atención " + codigo + "."));

        if (atencion.getEstado() == EstadoAtencion.ALTA_ENTREGADA) {
            throw new ValidacionNegocioException("La atención " + codigo + " ya fue entregada (ALTA_ENTREGADA) y no puede avanzar más.");
        }

        EstadoAtencion siguiente = atencion.getEstado().siguienteEstado();
        atencionDAO.actualizarEstado(atencion.getCodigo(), siguiente);
        atencion.setEstado(siguiente);
    }

    public void eliminarAtencion(String codigo) throws ValidacionNegocioException, PersistenciaException {
        AtencionVeterinaria atencion = cacheAtenciones.stream()
                .filter(a -> a.getCodigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() -> new ValidacionNegocioException("No se encontró la atención " + codigo + " para eliminar."));

        atencionDAO.eliminar(atencion.getCodigo());
        cacheAtenciones.remove(atencion);
    }

    private void validarReglasDeCapacidad(AtencionVeterinaria candidato, String codigoAExcluir) throws ValidacionNegocioException {
        if (candidato.getEstado() == EstadoAtencion.ALTA_ENTREGADA) {
            return;
        }

        // Regla R2: Máximo 3 atenciones activas por tutor
        long activasTutor = cacheAtenciones.stream()
                .filter(a -> !a.getCodigo().equalsIgnoreCase(codigoAExcluir))
                .filter(a -> a.getEstado() != EstadoAtencion.ALTA_ENTREGADA)
                .filter(a -> a.getTutor().getRut().equalsIgnoreCase(candidato.getTutor().getRut()))
                .count();

        if (activasTutor >= MAX_ATENCIONES_ACTIVAS_POR_TUTOR) {
            throw new ValidacionNegocioException("El tutor " + candidato.getTutor().getNombreCompleto() +
                    " ya alcanzó el límite máximo de " + MAX_ATENCIONES_ACTIVAS_POR_TUTOR + " atenciones activas.");
        }

        // Regla R3: Cupos máximos por tipo de servicio activo
        String tipo = candidato.getTipoAtencion();
        long activasPorTipo = cacheAtenciones.stream()
                .filter(a -> !a.getCodigo().equalsIgnoreCase(codigoAExcluir))
                .filter(a -> a.getEstado() != EstadoAtencion.ALTA_ENTREGADA)
                .filter(a -> a.getTipoAtencion().equalsIgnoreCase(tipo))
                .count();

        int limiteTipo = switch (tipo) {
            case "CONSULTA" -> CUPO_MAX_CONSULTA;
            case "CIRUGIA" -> CUPO_MAX_CIRUGIA;
            case "PELUQUERIA" -> CUPO_MAX_PELUQUERIA;
            default -> 10;
        };

        if (activasPorTipo >= limiteTipo) {
            throw new ValidacionNegocioException("No hay cupos disponibles para " + tipo +
                    " (máximo " + limiteTipo + " atenciones activas simultáneas).");
        }
    }

    public List<AtencionVeterinaria> filtrar(String textoBusqueda, String filtroTipo, String filtroEstado) {
        return cacheAtenciones.stream()
                .filter(a -> {
                    if (textoBusqueda == null || textoBusqueda.trim().isEmpty()) return true;
                    String q = textoBusqueda.trim().toLowerCase();
                    return a.getCodigo().toLowerCase().contains(q) ||
                            a.getNombreMascota().toLowerCase().contains(q) ||
                            a.getTutor().getRut().toLowerCase().contains(q) ||
                            a.getTutor().getNombreCompleto().toLowerCase().contains(q);
                })
                .filter(a -> filtroTipo == null || "TODOS".equalsIgnoreCase(filtroTipo) ||
                        a.getTipoAtencion().equalsIgnoreCase(filtroTipo))
                .filter(a -> filtroEstado == null || "TODOS".equalsIgnoreCase(filtroEstado) ||
                        a.getEstado().name().equalsIgnoreCase(filtroEstado))
                .collect(Collectors.toList());
    }

    public int contarActivasPorTipo(String tipo) {
        return (int) cacheAtenciones.stream()
                .filter(a -> a.getEstado() != EstadoAtencion.ALTA_ENTREGADA)
                .filter(a -> a.getTipoAtencion().equalsIgnoreCase(tipo))
                .count();
    }

    public int calcularIngresosTotalesActivos() {
        return cacheAtenciones.stream()
                .filter(a -> a.getEstado() != EstadoAtencion.ALTA_ENTREGADA)
                .mapToInt(AtencionVeterinaria::calcularCostoTotalAtencion)
                .sum();
    }
}