package cl.duoc.biblioteca.repository;

import cl.duoc.biblioteca.config.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DevolucionDAO {

    public boolean devolverLibro(int prestamoId) {

        String consultar = """
                SELECT libro_id, estado
                FROM prestamos
                WHERE id = ?
                FOR UPDATE
                """;

        String actualizarPrestamo = """
                UPDATE prestamos
                SET estado = 'DEVUELTO'
                WHERE id = ?
                """;

        String actualizarStock = """
                UPDATE libros
                SET stock = stock + 1
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                int libroId;
                String estado;

                try (PreparedStatement ps =
                             conexion.prepareStatement(consultar)) {

                    ps.setInt(1, prestamoId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalArgumentException(
                                    "El préstamo no existe.");
                        }

                        libroId = rs.getInt("libro_id");
                        estado = rs.getString("estado");
                    }
                }

                if (!"PRESTADO".equalsIgnoreCase(estado)) {
                    throw new IllegalArgumentException(
                            "Este préstamo ya fue devuelto.");
                }

                try (PreparedStatement ps =
                             conexion.prepareStatement(actualizarPrestamo)) {

                    ps.setInt(1, prestamoId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo actualizar el préstamo.");
                    }
                }

                try (PreparedStatement ps =
                             conexion.prepareStatement(actualizarStock)) {

                    ps.setInt(1, libroId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo actualizar el stock.");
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
                    "Error al registrar la devolución", e);
        }
    }
}

