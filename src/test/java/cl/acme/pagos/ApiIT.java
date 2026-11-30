package cl.acme.pagos;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

/** Prueba de integración: la aplicación completa en un puerto aleatorio con una base SQLite propia. */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:sqlite:target/it-${random.uuid}.db?foreign_keys=on&busy_timeout=5000&journal_mode=WAL&transaction_mode=IMMEDIATE")
class ApiIT {

    @Value("${local.server.port}")
    int puerto;

    private final HttpClient http = HttpClient.newHttpClient();

    @Test
    void flujoDeClienteYPago() throws Exception {
        HttpResponse<String> alta = post("/api/clientes", """
                {"rut": "12.345.678-5", "nombre": "Ana Pérez", "email": "ana@ejemplo.cl"}""");
        assertThat(alta.statusCode()).isEqualTo(201);
        assertThat(alta.headers().firstValue("Location")).hasValue("/api/clientes/12345678-5");
        assertThat(alta.body()).contains("\"rut\":\"12345678-5\"");

        assertThat(post("/api/clientes", """
                {"rut": "12345678-5", "nombre": "Duplicada"}""").statusCode()).isEqualTo(409);

        HttpResponse<String> pago = post("/api/pagos", """
                {"rut": "12345678-5", "monto": 120000, "cuotas": 6}""");
        assertThat(pago.statusCode()).isEqualTo(201);
        assertThat(pago.body()).contains("\"total\":130800").contains("\"numero\":6");

        String ubicacion = pago.headers().firstValue("Location").orElseThrow();
        HttpResponse<String> detalle = get(ubicacion);
        assertThat(detalle.statusCode()).isEqualTo(200);
        assertThat(detalle.body()).contains("\"estado\":\"PENDIENTE\"");

        HttpResponse<String> delCliente = get("/api/clientes/12.345.678-5/pagos");
        assertThat(delCliente.statusCode()).isEqualTo(200);
        assertThat(delCliente.body()).contains("\"total\":130800");
    }

    @Test
    void erroresComoProblemDetails() throws Exception {
        HttpResponse<String> rutInvalido = post("/api/clientes", """
                {"rut": "12.345.678-4", "nombre": "Ana"}""");
        assertThat(rutInvalido.statusCode()).isEqualTo(400);
        assertThat(rutInvalido.body()).contains("Dígito verificador incorrecto");

        assertThat(post("/api/clientes", "{\"rut\": \"\", \"nombre\": \"\"}").statusCode()).isEqualTo(400);
        assertThat(post("/api/clientes", "{no es json").statusCode()).isEqualTo(400);
        assertThat(post("/api/pagos", """
                {"rut": "11111111-1", "monto": 1000, "cuotas": 49}""").statusCode()).isEqualTo(400);
        assertThat(post("/api/pagos", """
                {"rut": "5126663-3", "monto": 1000, "cuotas": 2}""").statusCode()).isEqualTo(404);
        assertThat(get("/api/clientes/5126663-3").statusCode()).isEqualTo(404);
        assertThat(get("/api/pagos/999999").statusCode()).isEqualTo(404);
        assertThat(get("/api/pagos/abc").statusCode()).isEqualTo(400);
    }

    /** Pagos simultáneos: cada uno lee el cliente y luego escribe; ninguno debe fallar por SQLITE_BUSY. */
    @Test
    void pagosConcurrentesNoFallan() throws Exception {
        List<Future<Integer>> respuestas = new ArrayList<>();
        try (ExecutorService hilos = Executors.newFixedThreadPool(8)) {
            for (int i = 0; i < 80; i++) {
                String json = "{\"rut\": \"11111111-1\", \"monto\": " + (50000 + i) + ", \"cuotas\": 6}";
                respuestas.add(hilos.submit(() -> post("/api/pagos", json).statusCode()));
            }
        }
        for (Future<Integer> respuesta : respuestas) {
            assertThat(respuesta.get()).isEqualTo(201);
        }
    }

    /** Un Content-Type no soportado o mal formado es error del cliente (4xx), nunca 500. */
    @Test
    void multipartSinBoundaryNoEsErrorDelServidor() throws Exception {
        HttpResponse<String> alta = http.send(HttpRequest.newBuilder(uri("/api/clientes"))
                        .header("Content-Type", "multipart/form-data")
                        .POST(HttpRequest.BodyPublishers.ofString("x"))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(alta.statusCode()).isEqualTo(415);

        HttpResponse<String> consulta = http.send(HttpRequest.newBuilder(uri("/api/clientes/11111111-1"))
                        .header("Content-Type", "multipart/form-data")
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(consulta.statusCode()).isEqualTo(200);
    }

    @Test
    void saludYContrato() throws Exception {
        assertThat(get("/actuator/health").body()).contains("UP");
        HttpResponse<String> contrato = get("/v3/api-docs");
        assertThat(contrato.statusCode()).isEqualTo(200);
        assertThat(contrato.body()).contains("/api/pagos").contains("/api/clientes/{rut}");
    }

    private HttpResponse<String> post(String ruta, String json) throws IOException, InterruptedException {
        return http.send(HttpRequest.newBuilder(uri(ruta))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String ruta) throws IOException, InterruptedException {
        return http.send(HttpRequest.newBuilder(uri(ruta)).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String ruta) {
        return URI.create("http://localhost:" + puerto + ruta);
    }
}
