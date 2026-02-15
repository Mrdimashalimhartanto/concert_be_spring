-- drop constraint lama kalau ada
ALTER TABLE transactions
DROP CONSTRAINT IF EXISTS ck_transaction_payment_method;

-- bikin ulang sesuai enum PaymentMethod Java
ALTER TABLE transactions
ADD CONSTRAINT ck_transaction_payment_method
CHECK (payment_method IN ('VA_BCA','VA_BNI','VA_BRI','GOPAY','QRIS'));
