// Prueba de carga de humo (k6). La suite «rendimiento» la ejecuta contra la app levantada con Docker compose.
// Si un umbral no se cumple, k6 termina con error y la certificación lo reporta.
import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  vus: 10,
  duration: '45s',
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<400'],
  },
};

const BASE = __ENV.BASE_URL;
const JSON_HEADERS = { headers: { 'Content-Type': 'application/json' } };

export default function () {
  const cliente = http.get(`${BASE}/api/clientes/11111111-1`);
  check(cliente, { 'cliente 200': (r) => r.status === 200 });

  const pago = http.post(`${BASE}/api/pagos`,
    JSON.stringify({ rut: '11111111-1', monto: 50000 + __ITER, cuotas: 6 }), JSON_HEADERS);
  check(pago, { 'pago 201': (r) => r.status === 201 });

  const historial = http.get(`${BASE}/api/clientes/11111111-1/pagos`);
  check(historial, { 'historial 200': (r) => r.status === 200 });
  sleep(0.5);
}
