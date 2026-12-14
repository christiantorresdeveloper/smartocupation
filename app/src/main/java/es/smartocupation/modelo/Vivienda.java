package es.smartocupation.modelo;

import java.math.BigDecimal;

/** Vivienda en alquiler con sus datos inmobiliarios. */
public record Vivienda(
        int id,
        String referencia,
        String direccion,
        String ciudad,
        int metros,
        int habitaciones,
        int banos,
        BigDecimal precioMensual) {
}
