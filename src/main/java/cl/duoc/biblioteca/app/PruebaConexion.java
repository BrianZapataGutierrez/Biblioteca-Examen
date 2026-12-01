package cl.duoc.biblioteca.app;

import cl.duoc.biblioteca.config.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion =
                ConexionBD.getConnection()){

            System.out.println("Conexion Exitosa"
            );

        }catch (SQLException e){

            System.out.println("Error al conectarse con la base de datos" + e.getMessage()

            );
        }
    }
}
