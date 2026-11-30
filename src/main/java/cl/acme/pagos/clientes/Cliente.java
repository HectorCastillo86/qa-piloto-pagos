package cl.acme.pagos.clientes;

/** Cliente registrado. El RUT se guarda normalizado (12345678-5). */
public record Cliente(long id, String rut, String nombre, String email, String creado) {
}
