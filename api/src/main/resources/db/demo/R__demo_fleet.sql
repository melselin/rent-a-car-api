-- Only loaded with the "demo" profile. Safe to run more than once.
INSERT INTO brands (name)
VALUES ('BMW'), ('Fiat'), ('Hyundai'), ('Mercedes'), ('Nissan'), ('Renault'), ('Skoda'), ('Toyota'), ('Volkswagen')
ON CONFLICT DO NOTHING;
INSERT INTO colors (name) VALUES ('White'), ('Grey'), ('Black') ON CONFLICT DO NOTHING;
INSERT INTO departments (name) VALUES ('Front desk'), ('Garage') ON CONFLICT DO NOTHING;

INSERT INTO cars (model, licence_plate, daily_price, description, brand_id, color_id)
SELECT v.model, v.plate, v.price, v.description, b.id, c.id
FROM (VALUES
    ('X3',      '34 RAC 001', 89.00, 'SUV, automatic, diesel', 'BMW', 'White'),
    ('Clio',    '34 RAC 002', 35.50, 'Hatchback, manual, petrol', 'Renault', 'White'),
    ('C200d',   '34 RAC 003', 95.00, 'Saloon, automatic, diesel', 'Mercedes', 'Grey'),
    ('Corolla', '34 RAC 004', 44.00, 'Saloon, automatic, hybrid', 'Toyota', 'Grey'),
    ('Egea',    '34 RAC 005', 32.00, 'Saloon, manual, petrol', 'Fiat', 'White'),
    ('i20',     '34 RAC 006', 36.00, 'Hatchback, automatic, petrol', 'Hyundai', 'White'),
    ('Qashqai', '34 RAC 007', 58.00, 'SUV, automatic, petrol', 'Nissan', 'Grey'),
    ('Superb',  '34 RAC 008', 62.00, 'Saloon, automatic, diesel', 'Skoda', 'Black'),
    ('Polo',    '34 RAC 009', 38.00, 'Hatchback, manual, petrol', 'Volkswagen', 'White'),
    ('320',     '34 RAC 010', 79.00, 'Saloon, automatic, petrol', 'BMW', 'Grey'),
    ('520',     '34 RAC 011', 98.00, 'Saloon, automatic, diesel', 'BMW', 'Black')
) AS v (model, plate, price, description, brand, color)
JOIN brands b ON b.name = v.brand
JOIN colors c ON c.name = v.color
ON CONFLICT DO NOTHING;
