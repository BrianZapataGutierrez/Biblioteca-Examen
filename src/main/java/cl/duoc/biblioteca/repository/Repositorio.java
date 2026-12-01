package cl.duoc.biblioteca.repository;

import java.util.List;

public interface Repositorio<T> {

    List<T> listar();

    boolean agregar(T objeto);

    boolean modificar(T objeto);

    boolean eliminar(int id);

}
