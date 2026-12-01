package cl.duoc.biblioteca.repository;

import cl.duoc.biblioteca.config.ConexionBD;
import cl.duoc.biblioteca.model.Prestamo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO implements Repositorio<Prestamo> {

    @Override
    public List<Prestamo> listar() {
        List<Prestamo> prestamos = new ArrayList<>();

        String sql = "SELECT * FROM prestamos ORDER BY id";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Timestamp fecha = rs.getTimestamp("fecha_prestamo");
                Date devolucion = rs.getDate("fecha_devolucion");

                Prestamo prestamo = new Prestamo(
                        rs.getInt("id"),
                        rs.getInt("socio_id"),
                        rs.getInt("libro_id"),
                        fecha != null ? fecha.toLocalDateTime() : null,
                        devolucion != null ? devolucion.toLocalDate() : null,
                        rs.getString("estado")
                );

                prestamos.add(prestamo);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar préstamos", e);
        }

        return prestamos;
    }


    @Override
    public boolean agregar(Prestamo prestamo) {

        String descontarStock = """
            UPDATE libros
            SET stock = stock - 1
            WHERE id = ? AND stock > 0
            """;

        String insertarPrestamo = """
            INSERT INTO prestamos
            (socio_id, libro_id, fecha_devolucion, estado)
            VALUES (?, ?, ?, 'PRESTADO')
            """;

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {

                if (prestamo.getFechaDevolucion() == null) {
                    throw new IllegalArgumentException(
                            "Debes indicar la fecha de devolución.");
                }

                try (PreparedStatement ps =
                             conexion.prepareStatement(descontarStock)) {

                    ps.setInt(1, prestamo.getLibroId());

                    if (ps.executeUpdate() != 1) {
                        throw new IllegalArgumentException(
                                "El libro no existe o no tiene stock disponible.");
                    }
                }

                try (PreparedStatement ps =
                             conexion.prepareStatement(insertarPrestamo)) {

                    ps.setInt(1, prestamo.getSocioId());
                    ps.setInt(2, prestamo.getLibroId());
                    ps.setDate(3,
                            Date.valueOf(prestamo.getFechaDevolucion()));

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo registrar el préstamo.");
                    }
                }

                conexion.commit();
                return true;

            } catch (Exception e) {
                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al registrar el préstamo", e);
        }
    }

    @Override
    public boolean modificar(Prestamo prestamo) {

        String sql = "UPDATE prestamos SET " +
                "socio_id=?, libro_id=?, fecha_devolucion=?, " +
                "estado=? WHERE id=?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, prestamo.getSocioId());
            ps.setInt(2, prestamo.getLibroId());
            ps.setDate(3, Date.valueOf(prestamo.getFechaDevolucion()));
            ps.setString(4, prestamo.getEstado());
            ps.setInt(5, prestamo.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al modificar préstamo", e);
        }
    }

    @Override
    public boolean eliminar(int id) {

        String sql = "DELETE FROM prestamos WHERE id=?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar préstamo", e);
        }
    }
}

