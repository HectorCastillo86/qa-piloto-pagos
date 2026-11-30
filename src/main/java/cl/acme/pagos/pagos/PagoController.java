package cl.acme.pagos.pagos;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final PagoService pagos;

    public PagoController(PagoService pagos) {
        this.pagos = pagos;
    }

    @PostMapping
    public ResponseEntity<PagoDetalle> crear(@Valid @RequestBody NuevoPago solicitud) {
        PagoDetalle detalle = pagos.crear(solicitud);
        return ResponseEntity.created(URI.create("/api/pagos/" + detalle.pago().id())).body(detalle);
    }

    @GetMapping("/{id}")
    public PagoDetalle detalle(@PathVariable long id) {
        return pagos.detalle(id);
    }
}
