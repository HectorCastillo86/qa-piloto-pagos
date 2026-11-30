# qa-piloto-pagos

API de pagos en cuotas que sirve de piloto para la plataforma de certificación
[`HectorCastillo86/qa-platform`](https://github.com/HectorCastillo86/qa-platform): cada pull request
se certifica con agentes de API, servicios, base de datos, seguridad, buenas prácticas, mutación y
rendimiento, más el validador de cobertura por tecnología y rama.

**Stack:** Java 21 · Maven · Spring Boot 4 · JDBC · SQLite · Docker compose.

## API

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/clientes` | Alta de cliente (`rut`, `nombre`, `email`). El RUT se valida y se guarda normalizado |
| `GET` | `/api/clientes/{rut}` | Cliente por RUT, en cualquier formato (`12.345.678-5`, `123456785`) |
| `GET` | `/api/clientes/{rut}/pagos` | Pagos del cliente, del más reciente al más antiguo |
| `POST` | `/api/pagos` | Pago en cuotas (`rut`, `monto`, `cuotas` de 1 a 48) |
| `GET` | `/api/pagos/{id}` | Pago con su plan de cuotas |

Contrato OpenAPI en `/v3/api-docs` y Swagger UI en `/swagger-ui.html`. Salud en `/actuator/health`.
Los errores responden como Problem Details: 400 (datos inválidos), 404 (no existe) y 409 (RUT duplicado).

**Regla de negocio:** hasta 3 cuotas sin interés; desde 4 cuotas, interés simple de 1,5 % mensual:
`total = monto × (1 + 0,015 × cuotas)`. Las cuotas se reparten en partes iguales y la última absorbe el
redondeo, de modo que suman exactamente el total. La primera vence un mes después de la compra.

```bash
curl -X POST localhost:8080/api/pagos -H 'Content-Type: application/json' \
  -d '{"rut": "11.111.111-1", "monto": 120000, "cuotas": 6}'
# total 130.800 en 6 cuotas de 21.800
```

## Ejecutar

```bash
docker compose up -d --build --wait     # la base queda en el volumen pagos-data
mvn verify                              # unitarias + integración + cobertura (target/site/jacoco)
mvn test-compile org.pitest:pitest-maven:mutationCoverage   # mutación local (target/pit-reports)
```

## Certificación QA

`.github/workflows/qa.yml` llama a los workflows reutilizables de `qa-platform`; toda la configuración
propia de este repo está en `.qa/policy.yml`:

| Suite | Qué certifica aquí |
|---|---|
| plan | Tecnología, archivos cambiados, riesgo del cambio (rutas críticas: cuotas, pagos, rut) |
| cobertura | JaCoCo de pruebas unitarias e integración; umbrales según la rama |
| servicios | Pruebas `*IT` con Failsafe (la app completa en un puerto aleatorio) |
| api | Spectral y Schemathesis sobre el contrato que publica la app levantada con Docker compose |
| bd | `schema.sql` y `data.sql` idempotentes, integridad, cambios de esquema contra la rama destino, reglas de datos (`src/test/resources/qa/reglas-datos.sql`) y planes de consulta con datos sintéticos |
| seguridad | Gitleaks, Trivy, SBOM, Semgrep, revisión de dependencias y ZAP sobre la app |
| practicas | Lint configurado, guardián de pruebas |
| mutacion | PIT sobre las clases cambiadas (PR de riesgo medio o alto; mínimo 70 %, por ahora no bloquea) |
| rendimiento | k6 (`perf/smoke.js`), p95 contra la línea base de `main` |

El veredicto aparece como el check **`certificar / veredicto`** y como comentario en el PR.

### Regla de rama `qa-certificacion`

En `main`, `develop` y `release/**`:

- Todo cambio entra por pull request; no hay push directo, force push ni borrado de la rama.
- El check `certificar / veredicto` es obligatorio: sin certificado, GitHub no permite el merge.
- Las conversaciones del PR deben quedar resueltas.
- Aprobaciones requeridas: 0 mientras el piloto tenga un solo responsable; subir a 1 cuando se sume el equipo.

Los archivos `.github/workflows/qa-*.md` son agentes de GitHub Agentic Workflows: no corren hasta
compilarlos con `gh extension install github/gh-aw && gh aw compile`.

> Piloto: `qa.yml` usa la plataforma en `@main` para recibir ajustes de inmediato. Cuando se estabilice,
> cambie `@main` por `@v1` en los cuatro `uses:` y en `platform-ref`.
