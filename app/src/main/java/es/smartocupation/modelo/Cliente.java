package es.smartocupation.modelo;

/** Datos personales y de facturación de un cliente. */
public record Cliente(
        int id,
        String dni,
        String nombre,
        String apellidos,
        String telefono,
        String email,
        String direccionFacturacion,
        String ciudadFacturacion,
        String cpFacturacion,
        String iban) {

    public String nombreCompleto() {
        return nombre + " " + apellidos;
    }
}
