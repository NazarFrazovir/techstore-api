INSERT INTO categories (name, slug) VALUES
    ('Laptops', 'laptops'),
    ('Smartphones', 'smartphones'),
    ('Audio', 'audio'),
    ('Accessories', 'accessories');

INSERT INTO products (name, brand, category_id, price, stock_quantity, specifications) VALUES
    ('MacBook Pro 14"', 'Apple', 1, 1999.99, 10, '{"ram":"16GB","storage":"512GB","display":"14.2 inch"}'),
    ('ThinkPad X1 Carbon', 'Lenovo', 1, 1499.99, 8, '{"ram":"16GB","storage":"1TB","display":"14 inch"}'),
    ('iPhone 15 Pro', 'Apple', 2, 999.99, 25, '{"storage":"256GB","display":"6.1 inch"}'),
    ('Galaxy S24 Ultra', 'Samsung', 2, 1199.99, 15, '{"storage":"512GB","display":"6.8 inch"}'),
    ('AirPods Pro', 'Apple', 3, 249.99, 50, '{"noiseCancellation":"active","battery":"6h"}'),
    ('Sony WH-1000XM5', 'Sony', 3, 349.99, 20, '{"noiseCancellation":"active","battery":"30h"}'),
    ('USB-C Hub 7-in-1', 'Anker', 4, 49.99, 100, '{"ports":"7","powerDelivery":"100W"}');