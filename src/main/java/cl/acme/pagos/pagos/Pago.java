package cl.acme.pagos.pagos;

import java.math.BigDecimal;

/** Pago registrado. Montos en pesos chilenos (enteros). */
public record Pago(long id, long clienteId, long monto, int cuotas, BigDecimal tasaMensual,
                   long total, String estado, String creado) {
}
