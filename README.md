# Biblioteca-Examen
Sistema de gestión de biblioteca desarrollado como proyecto de examen en Duoc UC. Permite administrar libros, préstamos y devoluciones con Java, JavaFX y MySQL, utilizando el patrón DAO para el acceso a datos.

## Cómo ejecutar Biblioteca

1. Descarga el repositorio desde **Code → Download ZIP** y descomprímelo.
2. Inicia MySQL 8, abre `Biblioteca_db.sql` en MySQL Workbench y ejecuta el script completo. Úsalo en una instalación donde `biblioteca_db` todavía no exista o esté vacía, porque el script contiene instrucciones `DROP TABLE`.
3. Abre `pom.xml` en IntelliJ IDEA como proyecto Maven, selecciona JDK 22 y espera a que se descarguen las dependencias.
4. En **Run → Edit Configurations**, crea una configuración **Application**, selecciona el módulo del proyecto y usa `cl.duoc.biblioteca.app.Launcher` como clase principal.
5. En **Environment variables**, agrega `DB_PASSWORD` con la contraseña de MySQL de tu equipo. La configuración del proyecto usa `root`, `localhost:3306` y `biblioteca_db`. Si tu instalación usa otro usuario o puerto, ajústalo en `ConexionBD.java`.
6. Ejecuta la aplicación. Para probarla, agrega un libro con stock y un socio de prueba. Con un precio base de $10.000, un estudiante paga $8.500 y un trabajador paga $9.000.
