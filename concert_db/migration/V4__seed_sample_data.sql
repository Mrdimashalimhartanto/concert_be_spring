-- V4__seed_sample_data.sql
-- Optional seed data. Comment out if you don't want seeds.

-- Sample concert
INSERT INTO concerts(name, artist, venue, start_time, status)
VALUES ('Sample Concert', 'Sample Artist', 'Jakarta', NOW() + INTERVAL '7 days', 'PUBLISHED')
ON CONFLICT DO NOTHING;

-- Sample ticket category
INSERT INTO ticket_categories(concert_id, name, price, capacity)
SELECT c.id, 'VIP', 2500000.00, 100
FROM concerts c
WHERE c.name = 'Sample Concert'
ON CONFLICT DO NOTHING;

-- Ensure inventory exists for the category (1-1)
INSERT INTO inventories(ticket_category_id, available_seats, reserved_seats)
SELECT tc.id, tc.capacity, 0
FROM ticket_categories tc
WHERE tc.name = 'VIP'
ON CONFLICT (ticket_category_id) DO NOTHING;
