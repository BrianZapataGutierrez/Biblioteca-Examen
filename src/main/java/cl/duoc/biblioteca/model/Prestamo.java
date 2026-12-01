package cl.duoc.biblioteca.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Prestamo {

    private int id;
    private int socioId;
    private int libroId;
    private LocalDateTime fechaPrestamo;
    private LocalDate fechaDevolucion;
    private String estado;

    public Prestamo(int id, int socioId, int libroId,
                    LocalDateTime fechaPrestamo,
                    LocalDate fechaDevolucion, String estado) {
        this.id = id;
        this.socioId = socioId;
        this.libroId = libroId;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public int getSocioId() {
        return socioId;
    }

    public int getLibroId() {
        return libroId;
    }

    public LocalDateTime getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public String getEstado() {
        return estado;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setSocioId(int socioId) {
        this.socioId = socioId;
    }

    public void setLibroId(int libroId) {
        this.libroId = libroId;
    }

    public void setFechaPrestamo(LocalDateTime fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}

