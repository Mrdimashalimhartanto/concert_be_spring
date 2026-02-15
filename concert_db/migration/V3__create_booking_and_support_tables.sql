-- V3__create_booking_and_support_tables.sql
-- Tables: bookings, transactions, ledger_entries, idempotency_keys

-- bookings
CREATE TABLE IF NOT EXISTS bookings (
  id                BIGSERIAL PRIMARY KEY,
  concert_id         BIGINT NOT NULL REFERENCES concerts(id) ON DELETE RESTRICT,
  ticket_category_id BIGINT NOT NULL REFERENCES ticket_categories(id) ON DELETE RESTRICT,
  buyer_name         VARCHAR(160) NOT NULL,
  buyer_email        VARCHAR(180) NOT NULL,
  qty                INT NOT NULL CHECK (qty >= 1 AND qty <= 10),
  price_per_ticket   NUMERIC(14,2) NOT NULL,
  total_amount       NUMERIC(14,2) NOT NULL,
  payment_method     payment_method NOT NULL,
  state              booking_state NOT NULL DEFAULT 'PENDING_PAYMENT',
  expires_at         TIMESTAMPTZ NOT NULL,
  created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

DROP TRIGGER IF EXISTS trg_bookings_updated_at ON bookings;
CREATE TRIGGER trg_bookings_updated_at
BEFORE UPDATE ON bookings
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX IF NOT EXISTS idx_bookings_buyer_email ON bookings(buyer_email);
CREATE INDEX IF NOT EXISTS idx_bookings_state ON bookings(state);
CREATE INDEX IF NOT EXISTS idx_bookings_expires_at ON bookings(expires_at);
CREATE INDEX IF NOT EXISTS idx_bookings_created_at ON bookings(created_at);

-- transactions
CREATE TABLE IF NOT EXISTS transactions (
  id            BIGSERIAL PRIMARY KEY,
  booking_id    BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
  payment_method payment_method NOT NULL,
  amount        NUMERIC(14,2) NOT NULL CHECK (amount >= 0),
  status        transaction_status NOT NULL DEFAULT 'INITIATED',
  reference_no  VARCHAR(64) NULL UNIQUE,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

DROP TRIGGER IF EXISTS trg_transactions_updated_at ON transactions;
CREATE TRIGGER trg_transactions_updated_at
BEFORE UPDATE ON transactions
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX IF NOT EXISTS idx_transactions_booking_id ON transactions(booking_id);
CREATE INDEX IF NOT EXISTS idx_transactions_status ON transactions(status);
CREATE INDEX IF NOT EXISTS idx_transactions_created_at ON transactions(created_at);

-- (Optional) explicit check constraint (usually unnecessary if payment_method is ENUM)
-- ALTER TABLE transactions
--   DROP CONSTRAINT IF EXISTS ck_transaction_payment_method;
-- ALTER TABLE transactions
--   ADD CONSTRAINT ck_transaction_payment_method
--   CHECK (payment_method IN ('VA_BCA','VA_BNI','VA_BRI','GOPAY','QRIS'));

-- ledger_entries
CREATE TABLE IF NOT EXISTS ledger_entries (
  id           BIGSERIAL PRIMARY KEY,
  booking_id   BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
  type         ledger_type NOT NULL,
  amount       NUMERIC(14,2) NOT NULL CHECK (amount >= 0),
  description  TEXT NULL,
  created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

DROP TRIGGER IF EXISTS trg_ledger_entries_updated_at ON ledger_entries;
CREATE TRIGGER trg_ledger_entries_updated_at
BEFORE UPDATE ON ledger_entries
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX IF NOT EXISTS idx_ledger_entries_booking_id ON ledger_entries(booking_id);
CREATE INDEX IF NOT EXISTS idx_ledger_entries_type ON ledger_entries(type);

-- idempotency_keys
CREATE TABLE IF NOT EXISTS idempotency_keys (
  id            BIGSERIAL PRIMARY KEY,
  key           VARCHAR(128) NOT NULL UNIQUE,
  status        idempotency_status NOT NULL DEFAULT 'IN_PROGRESS',
  response_code INT NULL,
  response_body TEXT NULL,
  expires_at    TIMESTAMPTZ NOT NULL,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

DROP TRIGGER IF EXISTS trg_idempotency_keys_updated_at ON idempotency_keys;
CREATE TRIGGER trg_idempotency_keys_updated_at
BEFORE UPDATE ON idempotency_keys
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX IF NOT EXISTS idx_idempotency_keys_status ON idempotency_keys(status);
CREATE INDEX IF NOT EXISTS idx_idempotency_keys_expires_at ON idempotency_keys(expires_at);
