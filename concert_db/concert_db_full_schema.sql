-- =========================================================
-- Concert Ticketing DB Schema (PostgreSQL)
-- Database: concert_db
-- Generated: 2026-02-15
-- Notes:
-- - Safe to run on empty DB.
-- - Uses PostgreSQL ENUMs + updated_at trigger.
-- - If you already have tables, run parts selectively.
-- =========================================================

-- ----------
-- Extensions (optional)
-- ----------
-- CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ----------
-- Helper trigger for updated_at
-- ----------
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = NOW();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- =========================================================
-- ENUM TYPES
-- =========================================================
DO $$ BEGIN
  CREATE TYPE user_role AS ENUM ('USER', 'ADMIN');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  -- Adjust if you use different statuses
  CREATE TYPE concert_status AS ENUM ('DRAFT', 'PUBLISHED', 'CANCELLED');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE booking_state AS ENUM ('PENDING_PAYMENT', 'CONFIRMED', 'CANCELLED', 'EXPIRED');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE payment_method AS ENUM ('VA_BCA', 'VA_BNI', 'VA_BRI', 'GOPAY', 'QRIS');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE transaction_status AS ENUM ('INITIATED', 'PAID', 'FAILED', 'CANCELLED', 'EXPIRED', 'REFUNDED');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE ledger_type AS ENUM ('RESERVE_STOCK', 'RELEASE_STOCK', 'PAYMENT_CAPTURE', 'REFUND');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE idempotency_status AS ENUM ('IN_PROGRESS', 'COMPLETED', 'FAILED');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- =========================================================
-- TABLES
-- =========================================================

-- ----------
-- app_users
-- ----------
CREATE TABLE IF NOT EXISTS app_users (
  id           BIGSERIAL PRIMARY KEY,
  name         VARCHAR(120) NOT NULL,
  email        VARCHAR(180) NOT NULL UNIQUE,
  password_hash TEXT        NOT NULL,
  role         user_role    NOT NULL DEFAULT 'USER',
  created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
  updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

DROP TRIGGER IF EXISTS trg_app_users_updated_at ON app_users;
CREATE TRIGGER trg_app_users_updated_at
BEFORE UPDATE ON app_users
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX IF NOT EXISTS idx_app_users_email ON app_users(email);

-- ----------
-- refresh_tokens
-- ----------
CREATE TABLE IF NOT EXISTS refresh_tokens (
  id          BIGSERIAL PRIMARY KEY,
  user_id     BIGINT      NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  token       TEXT        NOT NULL UNIQUE,
  expires_at  TIMESTAMPTZ NOT NULL,
  revoked_at  TIMESTAMPTZ NULL,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

DROP TRIGGER IF EXISTS trg_refresh_tokens_updated_at ON refresh_tokens;
CREATE TRIGGER trg_refresh_tokens_updated_at
BEFORE UPDATE ON refresh_tokens
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_expires_at ON refresh_tokens(expires_at);

-- ----------
-- concerts
-- ----------
CREATE TABLE IF NOT EXISTS concerts (
  id          BIGSERIAL PRIMARY KEY,
  name        VARCHAR(200) NOT NULL,
  artist      VARCHAR(200) NOT NULL,
  venue       VARCHAR(200) NOT NULL,
  start_time  TIMESTAMPTZ  NOT NULL,
  status      concert_status NOT NULL DEFAULT 'DRAFT',
  created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
  updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

DROP TRIGGER IF EXISTS trg_concerts_updated_at ON concerts;
CREATE TRIGGER trg_concerts_updated_at
BEFORE UPDATE ON concerts
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX IF NOT EXISTS idx_concerts_start_time ON concerts(start_time);
CREATE INDEX IF NOT EXISTS idx_concerts_status ON concerts(status);

-- ----------
-- ticket_categories
-- ----------
CREATE TABLE IF NOT EXISTS ticket_categories (
  id          BIGSERIAL PRIMARY KEY,
  concert_id  BIGINT      NOT NULL REFERENCES concerts(id) ON DELETE CASCADE,
  name        VARCHAR(160) NOT NULL,
  price       NUMERIC(14,2) NOT NULL,
  capacity    INT         NOT NULL CHECK (capacity >= 0),
  created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
  updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

DROP TRIGGER IF EXISTS trg_ticket_categories_updated_at ON ticket_categories;
CREATE TRIGGER trg_ticket_categories_updated_at
BEFORE UPDATE ON ticket_categories
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX IF NOT EXISTS idx_ticket_categories_concert_id ON ticket_categories(concert_id);

-- ----------
-- inventories
-- ----------
CREATE TABLE IF NOT EXISTS inventories (
  id                BIGSERIAL PRIMARY KEY,
  ticket_category_id BIGINT NOT NULL UNIQUE REFERENCES ticket_categories(id) ON DELETE CASCADE,
  available_seats    INT    NOT NULL CHECK (available_seats >= 0),
  reserved_seats     INT    NOT NULL CHECK (reserved_seats >= 0),
  version            INT    NOT NULL DEFAULT 0, -- for optimistic locking (optional)
  created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

DROP TRIGGER IF EXISTS trg_inventories_updated_at ON inventories;
CREATE TRIGGER trg_inventories_updated_at
BEFORE UPDATE ON inventories
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX IF NOT EXISTS idx_inventories_ticket_category_id ON inventories(ticket_category_id);

-- ----------
-- bookings
-- ----------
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

-- ----------
-- transactions
-- ----------
CREATE TABLE IF NOT EXISTS transactions (
  id           BIGSERIAL PRIMARY KEY,
  booking_id   BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
  payment_method payment_method NOT NULL,
  amount       NUMERIC(14,2) NOT NULL CHECK (amount >= 0),
  status       transaction_status NOT NULL DEFAULT 'INITIATED',
  reference_no VARCHAR(64) NULL UNIQUE,
  created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

DROP TRIGGER IF EXISTS trg_transactions_updated_at ON transactions;
CREATE TRIGGER trg_transactions_updated_at
BEFORE UPDATE ON transactions
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX IF NOT EXISTS idx_transactions_booking_id ON transactions(booking_id);
CREATE INDEX IF NOT EXISTS idx_transactions_status ON transactions(status);
CREATE INDEX IF NOT EXISTS idx_transactions_created_at ON transactions(created_at);

-- If you still want an explicit CHECK constraint (optional), uncomment:
-- ALTER TABLE transactions
--   DROP CONSTRAINT IF EXISTS ck_transaction_payment_method;
-- ALTER TABLE transactions
--   ADD CONSTRAINT ck_transaction_payment_method
--   CHECK (payment_method IN ('VA_BCA','VA_BNI','VA_BRI','GOPAY','QRIS'));

-- ----------
-- ledger_entries
-- ----------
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

-- ----------
-- idempotency_keys
-- ----------
CREATE TABLE IF NOT EXISTS idempotency_keys (
  id            BIGSERIAL PRIMARY KEY,
  key           VARCHAR(128) NOT NULL UNIQUE,
  status        idempotency_status NOT NULL DEFAULT 'IN_PROGRESS',
  response_code INT NULL,
  response_body TEXT NULL, -- store JSON string if you want (or use JSONB)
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

-- =========================================================
-- OPTIONAL: Seed sample data (comment out if not needed)
-- =========================================================
-- INSERT INTO concerts(name, artist, venue, start_time, status)
-- VALUES ('Sample Concert', 'Sample Artist', 'Jakarta', NOW() + INTERVAL '7 days', 'PUBLISHED')
-- ON CONFLICT DO NOTHING;

-- =========================================================
-- END
-- =========================================================
