package cl.acme.pagos.pagos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Solicitud de pago en cuotas para un cliente existente. */
public record NuevoPago(
        @NotBlank @Size(max = 12) String rut,
        @Positive long monto,
        @Min(1) @Max(48) int cuotas) {
}
