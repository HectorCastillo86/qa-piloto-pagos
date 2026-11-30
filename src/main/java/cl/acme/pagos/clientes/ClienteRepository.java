package cl.acme.pagos.clientes;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ClienteRepository {

    private static final String COLUMNAS = "id, rut, nombre, email, creado";

    private final JdbcClient jdbc;

    public ClienteRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public long insertar(String rut, String nombre, String email) {
        return jdbc.sql("INSERT INTO cliente (rut, nombre, email) VALUES (:rut, :nombre, :email) RETURNING id")
                .param("rut", rut)
                .param("nombre", nombre)
                .param("email", email)
                .query(Long.class)
                .single();
    }

    public Optional<Cliente> porId(long id) {
        return jdbc.sql("SELECT " + COLUMNAS + " FROM cliente WHERE id = :id")
                .param("id", id)
                .query(ClienteRepository::mapear)
                .optional();
    }

    public Optional<Cliente> porRut(String rut) {
        return jdbc.sql("SELECT " + COLUMNAS + " FROM cliente WHERE rut = :rut")
                .param("rut", rut)
                .query(ClienteRepository::mapear)
                .optional();
    }

    private static Cliente mapear(ResultSet rs, int fila) throws SQLException {
        return new Cliente(rs.getLong("id"), rs.getString("rut"), rs.getString("nombre"),
                rs.getString("email"), rs.getString("creado"));
    }
}
