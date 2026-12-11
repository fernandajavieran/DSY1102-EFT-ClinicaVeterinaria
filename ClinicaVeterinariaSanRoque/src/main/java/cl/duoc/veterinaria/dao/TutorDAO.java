package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.exception.PersistenciaException;
import cl.duoc.veterinaria.exception.ValidacionNegocioException;
import cl.duoc.veterinaria.model.Tutor;
import cl.duoc.veterinaria.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TutorDAO {

    public void guardar(Tutor tutor) throws PersistenciaException {
        String sql = "INSERT INTO tutores (rut, nombre_completo, telefono) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo), telefono = VALUES(telefono)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tutor.getRut());
            ps.setString(2, tutor.getNombreCompleto());
            ps.setString(3, tutor.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar o actualizar el tutor en MySQL.", e);
        }
    }

    public Optional<Tutor> buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono FROM tutores WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut.trim().toUpperCase().replace(".", ""));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Tutor(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException | ValidacionNegocioException e) {
            throw new PersistenciaException("Error al buscar tutor por RUT.", e);
        }
    }

    public List<Tutor> listarTodos() throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono FROM tutores ORDER BY nombre_completo ASC";
        List<Tutor> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Tutor(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
            }
            return lista;
        } catch (SQLException | ValidacionNegocioException e) {
            throw new PersistenciaException("Error al listar los tutores desde la base de datos.", e);
        }
    }
}