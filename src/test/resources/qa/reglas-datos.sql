-- Reglas de datos de la suite «bd» de la certificación QA: cada consulta debe devolver 0 filas.

-- El total nunca es menor que el monto
SELECT id FROM pago WHERE total < monto;

-- La suma de las cuotas coincide con el total del pago
SELECT p.id FROM pago p JOIN cuota c ON c.pago_id = p.id GROUP BY p.id HAVING sum(c.monto) <> p.total;

-- Cada pago tiene exactamente tantas cuotas como declara
SELECT p.id FROM pago p LEFT JOIN cuota c ON c.pago_id = p.id GROUP BY p.id HAVING count(c.id) <> p.cuotas;

-- RUT guardado normalizado (sin puntos, con guion y DV en mayúscula)
SELECT id FROM cliente WHERE rut GLOB '*.*' OR rut NOT GLOB '*-[0-9K]';
