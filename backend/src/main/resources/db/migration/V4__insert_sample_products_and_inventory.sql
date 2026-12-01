INSERT INTO products (sku, name)
VALUES
    ('TS-001', 'Temperature Sensor'),
    ('EM-001', 'Electric Motor'),
    ('PLC-001', 'PLC Controller');


INSERT INTO inventory_items (
    warehouse_id,
    product_id,
    stock,
    reserved
)
SELECT
    w.id,
    p.id,
    seed.stock,
    seed.reserved
FROM (
    VALUES
        ('WH-001', 'TS-001', 200, 40),
        ('WH-001', 'EM-001', 100, 20),
        ('WH-002', 'TS-001', 300, 50),
        ('WH-002', 'PLC-001', 150, 30),
        ('WH-003', 'EM-001', 80, 10)
) AS seed (warehouse_code, product_sku, stock, reserved)

JOIN warehouses w
    ON w.code = seed.warehouse_code

JOIN products p
    ON p.sku = seed.product_sku;