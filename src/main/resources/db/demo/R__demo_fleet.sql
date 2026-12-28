-- Only loaded with the "demo" profile. Safe to run more than once.
INSERT INTO brands (name) VALUES ('Fiat'), ('Renault'), ('Toyota'), ('Volkswagen') ON CONFLICT DO NOTHING;
INSERT INTO colors (name) VALUES ('White'), ('Red'), ('Blue'), ('Grey') ON CONFLICT DO NOTHING;
INSERT INTO departments (name) VALUES ('Front desk'), ('Garage') ON CONFLICT DO NOTHING;

INSERT INTO cars (model, licence_plate, daily_price, description, brand_id, color_id)
SELECT v.model, v.plate, v.price, v.description, b.id, c.id
FROM (VALUES
    ('Egea',  '34 RAC 001', 32.00, 'Saloon, manual, petrol', 'Fiat', 'White'),
    ('Clio',  '34 RAC 002', 35.50, 'Hatchback, manual, petrol', 'Renault', 'Red'),
    ('Yaris', '34 RAC 003', 41.00, 'Hatchback, automatic, hybrid', 'Toyota', 'Blue'),
    ('Golf',  '34 RAC 004', 48.00, 'Hatchback, automatic, petrol', 'Volkswagen', 'Grey')
) AS v (model, plate, price, description, brand, color)
JOIN brands b ON b.name = v.brand
JOIN colors c ON c.name = v.color
ON CONFLICT DO NOTHING;
