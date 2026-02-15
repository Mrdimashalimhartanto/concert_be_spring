-- V2__create_core_tables.sql
-- Tables: app_users, refresh_tokens, concerts, ticket_categories, inventories

CREATE TABLE IF NOT EXISTS app_users (
  id            BIGSERIAL PRIMARY KEY,
  name          VARCHAR(120) NOT NULL,
  email         VARCHAR(180) NOT NULL UNIQUE,
  password_hash TEXT NOT NULL,
  role          user_role NOT NULL DEFAULT 'USER',
  created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

DROP TRIGGER IF EXISTS trg_app_users_updated_at ON app_users;
CREATE TRIGGER trg_app_users_updated_at
BEFORE UPDATE ON app_users
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX IF NOT EXISTS idx_app_users_email ON app_users(email);

-- refresh_tokens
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

-- concerts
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

-- ticket_categories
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

-- inventories (1-1 with ticket_categories)
CREATE TABLE IF NOT EXISTS inventories (
  id                 BIGSERIAL PRIMARY KEY,
  ticket_category_id BIGINT NOT NULL UNIQUE REFERENCES ticket_categories(id) ON DELETE CASCADE,
  available_seats    INT    NOT NULL CHECK (available_seats >= 0),
  reserved_seats     INT    NOT NULL CHECK (reserved_seats >= 0),
  version            INT    NOT NULL DEFAULT 0,
  created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

DROP TRIGGER IF EXISTS trg_inventories_updated_at ON inventories;
CREATE TRIGGER trg_inventories_updated_at
BEFORE UPDATE ON inventories
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX IF NOT EXISTS idx_inventories_ticket_category_id ON inventories(ticket_category_id);
