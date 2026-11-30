package cl.acme.pagos.clientes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.acme.pagos.BaseDePrueba;
import cl.acme.pagos.web.ConflictoException;
import cl.acme.pagos.web.NoEncontradoException;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClienteServiceTest {

    @TempDir
    Path carpeta;

    private ClienteService servicio;

    @BeforeEach
    void preparar() {
        servicio = new ClienteService(new ClienteRepository(BaseDePrueba.nueva(carpeta)));
    }

    @Test
    void creaClienteConDatosNormalizados() {
        Cliente cliente = servicio.crear(new NuevoCliente("12.345.678-5", "  Ana Pérez ", "ANA@Ejemplo.CL"));

        assertThat(cliente.id()).isPositive();
        assertThat(cliente.rut()).isEqualTo("12345678-5");
        assertThat(cliente.nombre()).isEqualTo("Ana Pérez");
        assertThat(cliente.email()).isEqualTo("ana@ejemplo.cl");
        assertThat(cliente.creado()).matches("\\d{4}-\\d{2}-\\d{2}T.*Z");
    }

    @Test
    void emailVacioQuedaNulo() {
        assertThat(servicio.crear(new NuevoCliente("5126663-3", "Luis", "  ")).email()).isNull();
        assertThat(servicio.crear(new NuevoCliente("10000013-K", "Rosa", null)).email()).isNull();
    }

    @Test
    void rechazaRutDuplicadoAunqueVengaEnOtroFormato() {
        servicio.crear(new NuevoCliente("12345678-5", "Ana", null));

        assertThatThrownBy(() -> servicio.crear(new NuevoCliente("12.345.678-5", "Otra Ana", null)))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Ya existe un cliente con RUT 12345678-5");
    }

    @Test
    void rechazaRutInvalido() {
        assertThatThrownBy(() -> servicio.crear(new NuevoCliente("12.345.678-4", "Ana", null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void buscaPorRutEnCualquierFormato() {
        assertThat(servicio.buscarPorRut("11.111.111-1").nombre()).isEqualTo("Cliente de demostración");
        assertThat(servicio.buscarPorRut("111111111").id()).isEqualTo(1);
    }

    @Test
    void informaClienteInexistente() {
        assertThatThrownBy(() -> servicio.buscarPorRut("12.345.678-5"))
                .isInstanceOf(NoEncontradoException.class)
                .hasMessage("No existe un cliente con RUT 12345678-5");
    }
}
