package cl.acme.pagos.pagos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.acme.pagos.BaseDePrueba;
import cl.acme.pagos.clientes.ClienteRepository;
import cl.acme.pagos.cuotas.CalculadoraCuotas;
import cl.acme.pagos.cuotas.Cuota;
import cl.acme.pagos.web.NoEncontradoException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PagoServiceTest {

    private static final Clock HOY = Clock.fixed(Instant.parse("2026-03-15T12:00:00Z"), ZoneId.of("America/Santiago"));

    @TempDir
    Path carpeta;

    private PagoService servicio;

    @BeforeEach
    void preparar() {
        var jdbc = BaseDePrueba.nueva(carpeta);
        servicio = new PagoService(new PagoRepository(jdbc), new ClienteRepository(jdbc),
                new CalculadoraCuotas(new BigDecimal("0.015"), 3), HOY);
    }

    @Test
    void registraPagoConPlanDeCuotas() {
        PagoDetalle detalle = servicio.crear(new NuevoPago("11.111.111-1", 120_000, 6));

        Pago pago = detalle.pago();
        assertThat(pago.id()).isPositive();
        assertThat(pago.clienteId()).isEqualTo(1);
        assertThat(pago.monto()).isEqualTo(120_000);
        assertThat(pago.cuotas()).isEqualTo(6);
        assertThat(pago.tasaMensual()).isEqualByComparingTo("0.015");
        assertThat(pago.total()).isEqualTo(130_800);                     // 120.000 × (1 + 0,015 × 6)
        assertThat(pago.estado()).isEqualTo("PENDIENTE");
        assertThat(detalle.cuotas()).hasSize(6).extracting(Cuota::monto).containsOnly(21_800L);
        assertThat(detalle.cuotas().get(0).vencimiento()).isEqualTo(LocalDate.of(2026, 4, 15));
        assertThat(detalle.cuotas().get(5).vencimiento()).isEqualTo(LocalDate.of(2026, 9, 15));
    }

    @Test
    void sinInteresHastaTresCuotas() {
        Pago pago = servicio.crear(new NuevoPago("111111111", 90_000, 3)).pago();

        assertThat(pago.total()).isEqualTo(90_000);
        assertThat(pago.tasaMensual()).isEqualByComparingTo("0");
    }

    @Test
    void recuperaElDetalleGuardado() {
        long id = servicio.crear(new NuevoPago("11111111-1", 50_000, 2)).pago().id();

        PagoDetalle detalle = servicio.detalle(id);
        assertThat(detalle.pago().total()).isEqualTo(50_000);
        assertThat(detalle.cuotas()).extracting(Cuota::numero).containsExactly(1, 2);
    }

    @Test
    void listaLosPagosDelClienteDelMasReciente() {
        long primero = servicio.crear(new NuevoPago("11111111-1", 10_000, 1)).pago().id();
        long segundo = servicio.crear(new NuevoPago("11111111-1", 20_000, 4)).pago().id();

        assertThat(servicio.delCliente(1)).extracting(Pago::id).containsExactly(segundo, primero);
        assertThat(servicio.delCliente(999)).isEmpty();
    }

    @Test
    void rechazaClienteInexistente() {
        assertThatThrownBy(() -> servicio.crear(new NuevoPago("12.345.678-5", 10_000, 2)))
                .isInstanceOf(NoEncontradoException.class)
                .hasMessage("No existe un cliente con RUT 12345678-5");
    }

    @Test
    void rechazaPagoInexistente() {
        assertThatThrownBy(() -> servicio.detalle(404))
                .isInstanceOf(NoEncontradoException.class)
                .hasMessage("No existe el pago 404");
    }

    @Test
    void cuotasInvalidasNoDejanRegistro() {
        assertThatThrownBy(() -> servicio.crear(new NuevoPago("11111111-1", 10_000, 60)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(servicio.delCliente(1)).isEmpty();
    }
}
