package cl.acme.pagos.clientes;

import cl.acme.pagos.pagos.Pago;
import cl.acme.pagos.pagos.PagoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clientes;
    private final PagoService pagos;

    public ClienteController(ClienteService clientes, PagoService pagos) {
        this.clientes = clientes;
        this.pagos = pagos;
    }

    @PostMapping
    public ResponseEntity<Cliente> crear(@Valid @RequestBody NuevoCliente solicitud) {
        Cliente cliente = clientes.crear(solicitud);
        return ResponseEntity.created(URI.create("/api/clientes/" + cliente.rut())).body(cliente);
    }

    @GetMapping("/{rut}")
    public Cliente buscar(@PathVariable String rut) {
        return clientes.buscarPorRut(rut);
    }

    @GetMapping("/{rut}/pagos")
    public List<Pago> pagosDelCliente(@PathVariable String rut) {
        return pagos.delCliente(clientes.buscarPorRut(rut).id());
    }
}
