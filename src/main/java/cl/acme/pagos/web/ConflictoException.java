package cl.acme.pagos.web;

/** La operación choca con el estado actual, por ejemplo un RUT ya registrado (responde 409). */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
