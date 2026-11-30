package cl.acme.pagos.pagos;

import cl.acme.pagos.clientes.Cliente;
import cl.acme.pagos.clientes.ClienteRepository;
import cl.acme.pagos.cuotas.CalculadoraCuotas;
import cl.acme.pagos.cuotas.Cuota;
import cl.acme.pagos.cuotas.PlanCuotas;
import cl.acme.pagos.rut.Rut;
import cl.acme.pagos.web.NoEncontradoException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagoService {

    private final PagoRepository pagos;
    private final ClienteRepository clientes;
    private final CalculadoraCuotas calculadora;
    private final Clock reloj;

    public PagoService(PagoRepository pagos, ClienteRepository clientes, CalculadoraCuotas calculadora, Clock reloj) {
        this.pagos = pagos;
        this.clientes = clientes;
        this.calculadora = calculadora;
        this.reloj = reloj;
    }

    /** Registra un pago y su plan de cuotas. La primera cuota vence un mes después de hoy. */
    @Transactional
    public PagoDetalle crear(NuevoPago solicitud) {
        String rut = Rut.normalizar(solicitud.rut());
        Cliente cliente = clientes.porRut(rut)
                .orElseThrow(() -> new NoEncontradoException("No existe un cliente con RUT " + rut));
        PlanCuotas plan = calculadora.calcular(solicitud.monto(), solicitud.cuotas(),
                LocalDate.now(reloj).plusMonths(1));
        long id = pagos.insertar(cliente.id(), solicitud.monto(), solicitud.cuotas(), plan.tasaMensual(), plan.total());
        for (Cuota cuota : plan.cuotas()) {
            pagos.insertarCuota(id, cuota);
        }
        return detalle(id);
    }

    public PagoDetalle detalle(long id) {
        Pago pago = pagos.porId(id).orElseThrow(() -> new NoEncontradoException("No existe el pago " + id));
        return new PagoDetalle(pago, pagos.cuotasDe(id));
    }

    public List<Pago> delCliente(long clienteId) {
        return pagos.delCliente(clienteId);
    }
}
