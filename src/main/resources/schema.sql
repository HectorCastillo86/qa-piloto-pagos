-- Esquema de la API de pagos (SQLite). Spring lo ejecuta en cada arranque (spring.sql.init.mode=always),
-- por eso todo es idempotente: CREATE ... IF NOT EXISTS. La certificación QA lo verifica en cada PR.

CREATE TABLE IF NOT EXISTS cliente (
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    rut     TEXT    NOT NULL UNIQUE,
    nombre  TEXT    NOT NULL,
    email   TEXT,
    creado  TEXT    NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%SZ', 'now'))
);

CREATE TABLE IF NOT EXISTS pago (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    cliente_id    INTEGER NOT NULL REFERENCES cliente (id),
    monto         INTEGER NOT NULL CHECK (monto > 0),
    cuotas        INTEGER NOT NULL CHECK (cuotas BETWEEN 1 AND 48),
    tasa_mensual  NUMERIC NOT NULL DEFAULT 0,
    total         INTEGER NOT NULL CHECK (total >= monto),
    estado        TEXT    NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'PAGADO', 'ANULADO')),
    creado        TEXT    NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%SZ', 'now'))
);

CREATE INDEX IF NOT EXISTS idx_pago_cliente ON pago (cliente_id);

CREATE TABLE IF NOT EXISTS cuota (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    pago_id      INTEGER NOT NULL REFERENCES pago (id),
    numero       INTEGER NOT NULL CHECK (numero >= 1),
    monto        INTEGER NOT NULL CHECK (monto > 0),
    vencimiento  TEXT    NOT NULL,
    UNIQUE (pago_id, numero)
);
