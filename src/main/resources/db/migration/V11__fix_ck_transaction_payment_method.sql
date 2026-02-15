-- 1) Drop constraint lama yang masih pake CREDIT_CARD / DIGITAL_*
ALTER TABLE transactions
DROP CONSTRAINT IF EXISTS ck_transaction_payment_method;

-- 2) Pastikan kolomnya string (aman kalau udah bener)
ALTER TABLE transactions
ALTER COLUMN payment_method TYPE VARCHAR(50);

-- 3) Buat constraint baru sesuai enum PaymentMethod sekarang
ALTER TABLE transactions
ADD CONSTRAINT ck_transaction_payment_method
CHECK (payment_method IN ('VA_BCA','VA_BNI','VA_BRI','GOPAY','QRIS'));
