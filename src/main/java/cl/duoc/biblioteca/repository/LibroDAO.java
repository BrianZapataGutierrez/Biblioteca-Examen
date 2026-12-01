package cl.duoc.biblioteca.repository;

import cl.duoc.biblioteca.model.Libro;
import cl.duoc.biblioteca.config.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibroDAO implements Repositorio<Libro> {

    @Override
    public List<Libro> listar() {
        List<Libro> libros = new ArrayList<>();

        String sql = "SELECT * FROM libros ORDER BY id";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){

            while (rs.next()){
                Libro libro = new Libro(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("isbn"),
                        rs.getString("categoria"),
                        rs.getInt("stock")
                );
                libros.add(libro);
            }

        }catch (SQLException e){
            throw new RuntimeException("Error al listar libros", e);
        }
        return libros;
    }

    @Override
    public boolean agregar(Libro libro) {

        String sql = "INSERT INTO libros" +
                "(titulo, autor, isbn, categoria, stock) " +
                " VALUES (?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)){

            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setString(3, libro.getIsbn());
            ps.setString(4, libro.getCategoria());
            ps.setInt(5, libro.getStock());

            return ps.executeUpdate() > 0;

        }catch (SQLException e){
            if(e.getErrorCode() == 1062){
                throw new IllegalArgumentException("Ya existe un libro con ese ISBN");
            }
            throw new RuntimeException("Error al agregar libro", e);
        }
    }

    @Override
    public boolean modificar(Libro libro) {
        String sql ="UPDATE libros SET titulo=?, autor=?," +
                " isbn=?, categoria=?, stock=? WHERE id=?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)){

            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setString(3, libro.getIsbn());
            ps.setString(4, libro.getCategoria());
            ps.setInt(5, libro.getStock());
            ps.setInt(6, libro.getId());

            return ps.executeUpdate() > 0;

        }catch (SQLException e){
            if(e.getErrorCode() == 1062){
                throw new IllegalArgumentException(
                        "El ISBN ya pertenece a otro libro");
            }
            throw new RuntimeException("Error al modificar libro", e);
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM libros WHERE id=?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)){

            ps.setInt(1,id);

            return ps.executeUpdate() > 0;

        }catch (SQLException e){
            throw new RuntimeException("Error al eliminar libro", e);
        }
    }
}
