ALTER TABLE bookings
ADD COLUMN IF NOT EXISTS total_amount NUMERIC(19,2) NOT NULL DEFAULT 0;

-- Optional: kalau price_per_ticket belum ada juga
ALTER TABLE bookings
ADD COLUMN IF NOT EXISTS price_per_ticket NUMERIC(19,2) NOT NULL DEFAULT 0;
