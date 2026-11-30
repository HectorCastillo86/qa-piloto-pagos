package cl.acme.pagos.clientes;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Solicitud de alta de cliente. */
public record NuevoCliente(
        @NotBlank @Size(max = 12) String rut,
        @NotBlank @Size(max = 120) String nombre,
        @Email @Size(max = 160) String email) {
}
