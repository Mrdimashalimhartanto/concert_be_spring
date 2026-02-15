-- Drop constraint lama
ALTER TABLE bookings
DROP CONSTRAINT IF EXISTS ck_booking_payment_method;

-- Buat ulang constraint dengan value yang lengkap
ALTER TABLE bookings
ADD CONSTRAINT ck_booking_payment_method
CHECK (payment_method IN ('VA_BCA', 'VA_BNI', 'VA_BRI', 'GOPAY', 'QRIS'));
