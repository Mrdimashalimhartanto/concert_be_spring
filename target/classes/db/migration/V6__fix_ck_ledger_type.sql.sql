ALTER TABLE ledger_entries
DROP CONSTRAINT IF EXISTS ck_ledger_type;

ALTER TABLE ledger_entries
ADD CONSTRAINT ck_ledger_type
CHECK (type IN (
  'RESERVE_STOCK',
  'RELEASE_STOCK',
  'PAYMENT_RECEIVED',
  'REFUND'
));
