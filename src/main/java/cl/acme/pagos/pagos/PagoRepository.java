package cl.acme.pagos.pagos;

import cl.acme.pagos.cuotas.Cuota;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class PagoRepository {

    private static final String COLUMNAS = "id, cliente_id, monto, cuotas, tasa_mensual, total, estado, creado";

    private final JdbcClient jdbc;

    public PagoRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public long insertar(long clienteId, long monto, int cuotas, BigDecimal tasaMensual, long total) {
        return jdbc.sql("""
                        INSERT INTO pago (cliente_id, monto, cuotas, tasa_mensual, total)
                        VALUES (:cliente, :monto, :cuotas, :tasa, :total) RETURNING id""")
                .param("cliente", clienteId)
                .param("monto", monto)
                .param("cuotas", cuotas)
                .param("tasa", tasaMensual.toPlainString())
                .param("total", total)
                .query(Long.class)
                .single();
    }

    public void insertarCuota(long pagoId, Cuota cuota) {
        jdbc.sql("INSERT INTO cuota (pago_id, numero, monto, vencimiento) VALUES (:pago, :numero, :monto, :vence)")
                .param("pago", pagoId)
                .param("numero", cuota.numero())
                .param("monto", cuota.monto())
                .param("vence", cuota.vencimiento().toString())
                .update();
    }

    public Optional<Pago> porId(long id) {
        return jdbc.sql("SELECT " + COLUMNAS + " FROM pago WHERE id = :id")
                .param("id", id)
                .query(PagoRepository::mapearPago)
                .optional();
    }

    public List<Pago> delCliente(long clienteId) {
        return jdbc.sql("SELECT " + COLUMNAS + " FROM pago WHERE cliente_id = :cliente ORDER BY id DESC")
                .param("cliente", clienteId)
                .query(PagoRepository::mapearPago)
                .list();
    }

    public List<Cuota> cuotasDe(long pagoId) {
        return jdbc.sql("SELECT numero, monto, vencimiento FROM cuota WHERE pago_id = :pago ORDER BY numero")
                .param("pago", pagoId)
                .query((rs, fila) -> new Cuota(rs.getInt("numero"), rs.getLong("monto"),
                        LocalDate.parse(rs.getString("vencimiento"))))
                .list();
    }

    private static Pago mapearPago(ResultSet rs, int fila) throws SQLException {
        return new Pago(rs.getLong("id"), rs.getLong("cliente_id"), rs.getLong("monto"), rs.getInt("cuotas"),
                new BigDecimal(rs.getString("tasa_mensual")), rs.getLong("total"), rs.getString("estado"),
                rs.getString("creado"));
    }
}
