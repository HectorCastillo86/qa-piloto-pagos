package cl.acme.pagos.pagos;

import cl.acme.pagos.cuotas.Cuota;
import java.util.List;

/** Pago con su plan de cuotas. */
public record PagoDetalle(Pago pago, List<Cuota> cuotas) {
}
