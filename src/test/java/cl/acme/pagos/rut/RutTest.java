package cl.acme.pagos.rut;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class RutTest {

    @ParameterizedTest
    @CsvSource({
        "12.345.678-5, 12345678-5",
        "12345678-5,   12345678-5",
        "123456785,    12345678-5",
        "11.111.111-1, 11111111-1",
        "5.126.663-3,  5126663-3",
        "10.000.013-k, 10000013-K",
        "0012345678-5, 12345678-5"
    })
    void normalizaFormatosValidos(String entrada, String esperado) {
        assertThat(Rut.normalizar(entrada)).isEqualTo(esperado);
        assertThat(Rut.esValido(entrada)).isTrue();
    }

    @Test
    void calculaDigitoVerificador() {
        assertThat(Rut.calcularDv(12345678)).isEqualTo('5');
        assertThat(Rut.calcularDv(11111111)).isEqualTo('1');
        assertThat(Rut.calcularDv(10000013)).isEqualTo('K');
        assertThat(Rut.calcularDv(6)).isEqualTo('K');
        assertThat(Rut.calcularDv(14)).isEqualTo('0');
        assertThat(Rut.calcularDv(1)).isEqualTo('9');
    }

    @ParameterizedTest
    @ValueSource(strings = {"12.345.678-4", "12345678-K", "1-8", "abc-1", "1234567890-1", "12-34-5", "0-0", "-5", "5"})
    void rechazaRutInvalidos(String entrada) {
        assertThat(Rut.esValido(entrada)).isFalse();
        assertThatThrownBy(() -> Rut.normalizar(entrada)).isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaVacio(String entrada) {
        assertThatThrownBy(() -> Rut.normalizar(entrada))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El RUT es obligatorio");
    }

    @Test
    void distingueErrorDeFormatoDeErrorDeDigito() {
        assertThatThrownBy(() -> Rut.normalizar("12.345.678-4")).hasMessageStartingWith("Dígito verificador incorrecto");
        assertThatThrownBy(() -> Rut.normalizar("12.345.67-85")).hasMessageStartingWith("RUT con formato inválido");
    }
}
