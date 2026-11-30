package cl.acme.pagos.cuotas;

import java.time.LocalDate;

/** Una cuota del plan: número (desde 1), monto en pesos y fecha de vencimiento. */
public record Cuota(int numero, long monto, LocalDate vencimiento) {
}
