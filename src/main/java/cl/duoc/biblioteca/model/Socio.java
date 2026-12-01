package cl.duoc.biblioteca.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Socio implements Descontable {

    private int id;
    private String nombre;
    private String rut;
    private String telefono;
    private String correo;
    private String direccion;
    private LocalDateTime fechaRegistro;
    private TipoSocio tipoSocio = TipoSocio.GENERAL;

    public Socio(int id, String nombre, String rut,
                 String telefono, String correo,
                 String direccion, LocalDateTime fechaRegistro) {
        this.id = id;
        this.nombre = nombre;
        this.rut = rut;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public BigDecimal tasaDescuento() {
        return tipoSocio.tasaDescuento();
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRut() {
        return rut;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public TipoSocio getTipoSocio() {
        return tipoSocio;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public void setTipoSocio(TipoSocio tipoSocio) {
        this.tipoSocio = tipoSocio;
    }
}