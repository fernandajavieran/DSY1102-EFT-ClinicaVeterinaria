package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.exception.PersistenciaException;
import cl.duoc.veterinaria.exception.ValidacionNegocioException;
import cl.duoc.veterinaria.model.*;
import cl.duoc.veterinaria.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AtencionVeterinariaDAO {

    public void insertar(AtencionVeterinaria atencion) throws PersistenciaException {
        String sql = "INSERT INTO atenciones (codigo, tipo_atencion, nombre_mascota, dias_hospitalizacion, " +
                "tarifa_base, estado, tutor_rut, peso_kg, tipo_consulta, duracion_minutos, " +
                "anestesia_general, tamano_mascota, servicio_extra) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, atencion.getCodigo());
            ps.setString(2, atencion.getTipoAtencion());
            ps.setString(3, atencion.getNombreMascota());
            ps.setInt(4, atencion.getDiasHospitalizacion());
            ps.setInt(5, atencion.getTarifaBase());
            ps.setString(6, atencion.getEstado().name());
            ps.setString(7, atencion.getTutor().getRut());

            setParametrosEspecificos(ps, atencion);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar la atención veterinaria en MySQL.", e);
        }
    }

    public void actualizar(AtencionVeterinaria atencion) throws PersistenciaException {
        String sql = "UPDATE atenciones SET tipo_atencion = ?, nombre_mascota = ?, dias_hospitalizacion = ?, " +
                "tarifa_base = ?, estado = ?, tutor_rut = ?, peso_kg = ?, tipo_consulta = ?, " +
                "duracion_minutos = ?, anestesia_general = ?, tamano_mascota = ?, servicio_extra = ? " +
                "WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, atencion.getTipoAtencion());
            ps.setString(2, atencion.getNombreMascota());
            ps.setInt(3, atencion.getDiasHospitalizacion());
            ps.setInt(4, atencion.getTarifaBase());
            ps.setString(5, atencion.getEstado().name());
            ps.setString(6, atencion.getTutor().getRut());

            setParametrosEspecificos(ps, atencion);
            ps.setString(13, atencion.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la atención veterinaria.", e);
        }
    }

    public void actualizarEstado(String codigo, EstadoAtencion nuevoEstado) throws PersistenciaException {
        String sql = "UPDATE atenciones SET estado = ? WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado.name());
            ps.setString(2, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el estado de la atención.", e);
        }
    }

    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM atenciones WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la atención veterinaria.", e);
        }
    }

    public Optional<AtencionVeterinaria> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = baseSelectSQL() + " WHERE a.codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearAtencion(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException | ValidacionNegocioException e) {
            throw new PersistenciaException("Error al buscar atención por código.", e);
        }
    }

    public List<AtencionVeterinaria> listarTodas() throws PersistenciaException {
        String sql = baseSelectSQL() + " ORDER BY a.codigo ASC";
        List<AtencionVeterinaria> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearAtencion(rs));
            }
            return lista;
        } catch (SQLException | ValidacionNegocioException e) {
            throw new PersistenciaException("Error al cargar el listado de atenciones desde MySQL.", e);
        }
    }

    private String baseSelectSQL() {
        return "SELECT a.*, t.nombre_completo, t.telefono " +
                "FROM atenciones a INNER JOIN tutores t ON a.tutor_rut = t.rut";
    }

    private void setParametrosEspecificos(PreparedStatement ps, AtencionVeterinaria atencion) throws SQLException {
        ps.setNull(8, Types.DOUBLE);
        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.INTEGER);
        ps.setNull(11, Types.BOOLEAN);
        ps.setNull(12, Types.VARCHAR);
        ps.setNull(13, Types.VARCHAR);

        if (atencion instanceof AtencionConsulta c) {
            ps.setDouble(8, c.getPesoKg());
            ps.setString(9, c.getTipoConsulta());
        } else if (atencion instanceof AtencionCirugia cir) {
            ps.setInt(10, cir.getDuracionMinutos());
            ps.setBoolean(11, cir.isRequiereAnestesiaGeneral());
        } else if (atencion instanceof AtencionPeluqueria p) {
            ps.setString(12, p.getTamanoMascota());
            ps.setString(13, p.getServicioExtra());
        }
    }

    private AtencionVeterinaria mapearAtencion(ResultSet rs) throws SQLException, ValidacionNegocioException {
        Tutor tutor = new Tutor(
                rs.getString("tutor_rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_atencion");
        String mascota = rs.getString("nombre_mascota");
        int dias = rs.getInt("dias_hospitalizacion");
        int tarifa = rs.getInt("tarifa_base");
        EstadoAtencion estado = EstadoAtencion.valueOf(rs.getString("estado"));

        return switch (tipo) {
            case "CONSULTA" -> new AtencionConsulta(
                    codigo, mascota, dias, tarifa, estado, tutor,
                    rs.getDouble("peso_kg"), rs.getString("tipo_consulta")
            );
            case "CIRUGIA" -> new AtencionCirugia(
                    codigo, mascota, dias, tarifa, estado, tutor,
                    rs.getInt("duracion_minutos"), rs.getBoolean("anestesia_general")
            );
            case "PELUQUERIA" -> new AtencionPeluqueria(
                    codigo, mascota, dias, tarifa, estado, tutor,
                    rs.getString("tamano_mascota"), rs.getString("servicio_extra")
            );
            default -> throw new ValidacionNegocioException("Tipo de atención desconocido en BD: " + tipo);
        };
    }
}