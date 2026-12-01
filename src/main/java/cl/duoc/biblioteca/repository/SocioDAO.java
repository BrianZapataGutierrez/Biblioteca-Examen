package cl.duoc.biblioteca.repository;

import cl.duoc.biblioteca.config.ConexionBD;
import cl.duoc.biblioteca.model.Socio;
import cl.duoc.biblioteca.model.TipoSocio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class SocioDAO implements Repositorio<Socio> {

    @Override
    public List<Socio> listar() {
        List<Socio> socios = new ArrayList<>();

        String sql = """
                SELECT id, nombre, rut, telefono, correo, direccion,
                       fecha_registro, tipo_socio
                FROM socios
                ORDER BY id
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Timestamp fechaRegistro = rs.getTimestamp("fecha_registro");

                Socio socio = new Socio(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("rut"),
                        rs.getString("telefono"),
                        rs.getString("correo"),
                        rs.getString("direccion"),
                        fechaRegistro != null ? fechaRegistro.toLocalDateTime() : null
                );

                socio.setTipoSocio(TipoSocio.valueOf(rs.getString("tipo_socio")));
                socios.add(socio);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar socios", e);
        }

        return socios;
    }

    @Override
    public boolean agregar(Socio socio) {
        String sql = """
                INSERT INTO socios
                    (nombre, rut, telefono, correo, direccion, tipo_socio)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, socio.getNombre());
            ps.setString(2, socio.getRut());
            ps.setString(3, socio.getTelefono());
            ps.setString(4, socio.getCorreo());
            ps.setString(5, socio.getDireccion());
            ps.setString(6, socio.getTipoSocio().name());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya existe un socio con ese RUT");
            }

            throw new RuntimeException("Error al agregar socio", e);
        }
    }

    @Override
    public boolean modificar(Socio socio) {
        String sql = """
                UPDATE socios
                SET nombre = ?, rut = ?, telefono = ?, correo = ?,
                    direccion = ?, tipo_socio = ?
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, socio.getNombre());
            ps.setString(2, socio.getRut());
            ps.setString(3, socio.getTelefono());
            ps.setString(4, socio.getCorreo());
            ps.setString(5, socio.getDireccion());
            ps.setString(6, socio.getTipoSocio().name());
            ps.setInt(7, socio.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("El RUT ya pertenece a otro socio");
            }

            throw new RuntimeException("Error al modificar socio", e);
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM socios WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar socio", e);
        }
    }
}