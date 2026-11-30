package cl.acme.pagos.clientes;

import cl.acme.pagos.rut.Rut;
import cl.acme.pagos.web.ConflictoException;
import cl.acme.pagos.web.NoEncontradoException;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {

    private final ClienteRepository repositorio;

    public ClienteService(ClienteRepository repositorio) {
        this.repositorio = repositorio;
    }

    public Cliente crear(NuevoCliente solicitud) {
        String rut = Rut.normalizar(solicitud.rut());
        if (repositorio.porRut(rut).isPresent()) {
            throw new ConflictoException("Ya existe un cliente con RUT " + rut);
        }
        String email = solicitud.email() == null || solicitud.email().isBlank()
                ? null : solicitud.email().trim().toLowerCase();
        long id = repositorio.insertar(rut, solicitud.nombre().trim(), email);
        return repositorio.porId(id).orElseThrow();
    }

    public Cliente buscarPorRut(String rut) {
        String normalizado = Rut.normalizar(rut);
        return repositorio.porRut(normalizado)
                .orElseThrow(() -> new NoEncontradoException("No existe un cliente con RUT " + normalizado));
    }
}
