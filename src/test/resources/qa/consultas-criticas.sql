-- Consultas críticas de los repositorios. La suite «bd» las revisa con EXPLAIN QUERY PLAN sobre datos
-- sintéticos y falla si alguna recorre una tabla completa (falta un índice). Valores literales, sin «?».

-- ClienteRepository.porRut
SELECT id, rut, nombre, email, creado FROM cliente WHERE rut = '11111111-1';

-- PagoRepository.delCliente
SELECT id, cliente_id, monto, cuotas, tasa_mensual, total, estado, creado FROM pago WHERE cliente_id = 1 ORDER BY id DESC;

-- PagoRepository.cuotasDe
SELECT numero, monto, vencimiento FROM cuota WHERE pago_id = 1 ORDER BY numero;
