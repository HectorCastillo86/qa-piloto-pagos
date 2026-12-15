package cl.acme.pagos.cuotas;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Calcula el plan de cuotas de un pago en pesos chilenos (sin decimales).
 *
 * <p>Hasta {@code cuotasSinInteres} cuotas no se cobra interés. Desde ahí se aplica interés simple:
 * total = monto × (1 + tasaMensual × cuotas). Las cuotas se reparten en partes iguales y la última
 * absorbe la diferencia de redondeo, de modo que la suma de las cuotas es exactamente el total.
 */
public class CalculadoraCuotas {

    public static final int MIN_CUOTAS = 1;
    public static final int MAX_CUOTAS = 48;
    public static final long MONTO_MAXIMO = 100_000_000L;

    private final BigDecimal tasaMensual;
    private final int cuotasSinInteres;

    public CalculadoraCuotas(BigDecimal tasaMensual, int cuotasSinInteres) {
        if (tasaMensual == null || tasaMensual.signum() < 0) {
            throw new IllegalArgumentException("La tasa mensual no puede ser negativa");
        }
        if (cuotasSinInteres < 0) {
            throw new IllegalArgumentException("Las cuotas sin interés no pueden ser negativas");
        }
        this.tasaMensual = tasaMensual;
        this.cuotasSinInteres = cuotasSinInteres;
    }

    public PlanCuotas calcular(long monto, int cuotas, LocalDate primerVencimiento) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero");
        }
        if (monto > MONTO_MAXIMO) {
            throw new IllegalArgumentException("El monto supera el máximo permitido de " + MONTO_MAXIMO);
        }
        if (cuotas < MIN_CUOTAS || cuotas > MAX_CUOTAS) {
            throw new IllegalArgumentException("Las cuotas deben estar entre " + MIN_CUOTAS + " y " + MAX_CUOTAS);
        }
        if (primerVencimiento == null) {
            throw new IllegalArgumentException("El primer vencimiento es obligatorio");
        }
        BigDecimal tasa = cuotas <= cuotasSinInteres ? BigDecimal.ZERO : tasaMensual;
        long total = BigDecimal.valueOf(monto)
                .multiply(BigDecimal.ONE.add(tasa.multiply(BigDecimal.valueOf(cuotas))))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
        long valorCuota = total / cuotas;
        List<Cuota> detalle = new ArrayList<>(cuotas);
        for (int i = 1; i <= cuotas; i++) {
            long valor = i < cuotas ? valorCuota : total - valorCuota * (cuotas - 1);
            detalle.add(new Cuota(i, valor, primerVencimiento.plusMonths(i - 1L)));
        }
        return new PlanCuotas(tasa, total, List.copyOf(detalle));
    }

    /** Indica si un plan de {@code cuotas} cuotas queda sin interés. */
    public boolean esSinInteres(int cuotas) {
        if (cuotas < MIN_CUOTAS || cuotas > MAX_CUOTAS) {
            return false;
        }
        return cuotas <= cuotasSinInteres;
    }
}
