package cl.acme.pagos.web;

/** El recurso pedido no existe (responde 404). */
public class NoEncontradoException extends RuntimeException {

    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
