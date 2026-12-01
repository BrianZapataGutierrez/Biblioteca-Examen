package cl.duoc.biblioteca.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public interface Descontable {

    BigDecimal tasaDescuento();

    default BigDecimal calcularTotalArriendo(BigDecimal precioBase) {
        BigDecimal descuento = precioBase.multiply(tasaDescuento())
                .setScale(0, RoundingMode.HALF_UP);

        return precioBase.subtract(descuento);
    }
}