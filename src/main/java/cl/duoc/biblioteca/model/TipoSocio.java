package cl.duoc.biblioteca.model;

import java.math.BigDecimal;

public enum TipoSocio implements Descontable {

    GENERAL("0.00"),
    TRABAJADOR("0.10"),
    ESTUDIANTE("0.15");

    private final BigDecimal tasa;

    TipoSocio(String tasa) {
        this.tasa = new BigDecimal(tasa);
    }

    @Override
    public BigDecimal tasaDescuento() {
        return tasa;
    }
}