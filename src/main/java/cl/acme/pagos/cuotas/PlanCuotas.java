package cl.acme.pagos.cuotas;

import java.math.BigDecimal;
import java.util.List;

/** Resultado del cálculo: tasa aplicada, total a pagar y detalle de cuotas. */
public record PlanCuotas(BigDecimal tasaMensual, long total, List<Cuota> cuotas) {
}
