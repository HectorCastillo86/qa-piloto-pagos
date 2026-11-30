package cl.acme.pagos.cuotas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CalculadoraCuotasTest {

    private static final LocalDate PRIMERA = LocalDate.of(2026, 1, 31);
    private final CalculadoraCuotas calculadora = new CalculadoraCuotas(new BigDecimal("0.015"), 3);

    @Test
    void hastaTresCuotasNoCobraInteres() {
        PlanCuotas plan = calculadora.calcular(100_000, 3, PRIMERA);
        assertThat(plan.tasaMensual()).isEqualByComparingTo("0");
        assertThat(plan.total()).isEqualTo(100_000);
        assertThat(plan.cuotas()).extracting(Cuota::monto).containsExactly(33_333L, 33_333L, 33_334L);
    }

    @Test
    void desdeCuatroCuotasAplicaInteresSimple() {
        PlanCuotas plan = calculadora.calcular(100_000, 4, PRIMERA);
        assertThat(plan.tasaMensual()).isEqualByComparingTo("0.015");
        assertThat(plan.total()).isEqualTo(106_000);           // 100.000 × (1 + 0,015 × 4)
        assertThat(plan.cuotas()).extracting(Cuota::monto).containsOnly(26_500L);
    }

    @Test
    void laUltimaCuotaAbsorbeElRedondeo() {
        PlanCuotas plan = calculadora.calcular(99_999, 7, PRIMERA);
        assertThat(plan.total()).isEqualTo(110_499);           // 99.999 × 1,105 = 110.498,895 → 110.499
        assertThat(plan.cuotas()).hasSize(7);
        assertThat(plan.cuotas().subList(0, 6)).extracting(Cuota::monto).containsOnly(15_785L);
        assertThat(plan.cuotas().get(6).monto()).isEqualTo(15_789L);
        assertThat(plan.cuotas().stream().mapToLong(Cuota::monto).sum()).isEqualTo(plan.total());
    }

    @Test
    void unaCuotaEsElMontoCompleto() {
        PlanCuotas plan = calculadora.calcular(15_990, 1, PRIMERA);
        assertThat(plan.cuotas()).containsExactly(new Cuota(1, 15_990, PRIMERA));
    }

    @Test
    void vencimientosMensualesConsecutivos() {
        PlanCuotas plan = calculadora.calcular(120_000, 4, PRIMERA);
        assertThat(plan.cuotas()).extracting(Cuota::numero).containsExactly(1, 2, 3, 4);
        assertThat(plan.cuotas()).extracting(Cuota::vencimiento).containsExactly(
                LocalDate.of(2026, 1, 31), LocalDate.of(2026, 2, 28), LocalDate.of(2026, 3, 31),
                LocalDate.of(2026, 4, 30));
    }

    @Test
    void aceptaLosLimites() {
        assertThat(calculadora.calcular(1, 1, PRIMERA).total()).isEqualTo(1);
        assertThat(calculadora.calcular(CalculadoraCuotas.MONTO_MAXIMO, 48, PRIMERA).cuotas()).hasSize(48);
        assertThat(calculadora.calcular(100_000, 48, PRIMERA).total()).isEqualTo(172_000);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 49})
    void rechazaCuotasFueraDeRango(int cuotas) {
        assertThatThrownBy(() -> calculadora.calcular(10_000, cuotas, PRIMERA))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Las cuotas deben estar entre 1 y 48");
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -5})
    void rechazaMontoNoPositivo(long monto) {
        assertThatThrownBy(() -> calculadora.calcular(monto, 3, PRIMERA))
                .hasMessage("El monto debe ser mayor que cero");
    }

    @Test
    void rechazaMontoSobreElMaximo() {
        assertThatThrownBy(() -> calculadora.calcular(CalculadoraCuotas.MONTO_MAXIMO + 1, 3, PRIMERA))
                .hasMessageStartingWith("El monto supera el máximo");
    }

    @Test
    void rechazaVencimientoNulo() {
        assertThatThrownBy(() -> calculadora.calcular(1_000, 3, null))
                .hasMessage("El primer vencimiento es obligatorio");
    }

    @Test
    void rechazaConfiguracionInvalida() {
        assertThatThrownBy(() -> new CalculadoraCuotas(new BigDecimal("-0.01"), 3))
                .hasMessage("La tasa mensual no puede ser negativa");
        assertThatThrownBy(() -> new CalculadoraCuotas(null, 3))
                .hasMessage("La tasa mensual no puede ser negativa");
        assertThatThrownBy(() -> new CalculadoraCuotas(BigDecimal.ZERO, -1))
                .hasMessage("Las cuotas sin interés no pueden ser negativas");
    }
}
