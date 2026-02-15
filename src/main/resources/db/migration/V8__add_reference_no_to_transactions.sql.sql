ALTER TABLE transactions
ADD COLUMN reference_no VARCHAR(100);

CREATE UNIQUE INDEX idx_transactions_reference_no
ON transactions(reference_no);
