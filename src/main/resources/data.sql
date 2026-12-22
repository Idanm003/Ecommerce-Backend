SET @first_start = (SELECT COUNT(*) FROM items) = 0;

INSERT INTO users (username, password, active, roles, permissions)
SELECT * FROM (VALUES
('Idan', '1234', 1, 'ADMIN', ''),
('Dana', '1234', 1, 'USER', '')
) WHERE @first_start;

INSERT INTO profile (user_id, first_name, last_name, email, phone, country, city)
SELECT * FROM (VALUES
(1, 'Idan', 'Magen', 'Idan@example.com', '050-1234567', 'Israel', 'Tel Aviv'),
(2, 'Dana', 'Levi', 'DLevi@example.com', '052-7654321', 'Israel', 'Haifa')
) WHERE @first_start;

INSERT INTO items (title, photo_url, price, stock)
SELECT * FROM (VALUES
('Wireless Headphones', '/items/headphones.svg', 149.99, 25),
('Wireless Earbuds', '/items/earbuds.svg', 89.99, 10),
('Bluetooth Speaker', '/items/speaker.svg', 59.90, 30),
('Mechanical Keyboard', '/items/keyboard.svg', 119.00, 15),
('Gaming Mouse', '/items/mouse.svg', 49.99, 40),
('27" 4K Monitor', '/items/monitor.svg', 329.00, 8),
('Smartwatch', '/items/smartwatch.svg', 199.00, 12),
('Smartphone', '/items/smartphone.svg', 699.00, 10),
('Ultrabook Laptop', '/items/laptop.svg', 1199.00, 5),
('Power Bank 20000mAh', '/items/powerbank.svg', 39.99, 50),
('HD Webcam', '/items/webcam.svg', 69.00, 3),
('Audio Sunglasses', '/items/sunglasses.svg', 179.00, 7),
('Graphics Card 16GB', '/items/graphics-card.svg', 899.00, 6),
('Processor 8-Core', '/items/processor.svg', 379.00, 14),
('ATX Motherboard', '/items/motherboard.svg', 219.00, 9),
('32GB DDR5 RAM Kit', '/items/ram.svg', 129.99, 25),
('1TB NVMe SSD', '/items/nvme-ssd.svg', 89.99, 35),
('850W Power Supply', '/items/power-supply.svg', 139.00, 0),
('Mid-Tower PC Case', '/items/pc-case.svg', 109.00, 11),
('CPU Liquid Cooler', '/items/cpu-cooler.svg', 149.00, 2),
('External SSD 2TB', '/items/external-ssd.svg', 169.00, 18),
('USB-C Hub 7-in-1', '/items/usb-hub.svg', 45.99, 60),
('Wi-Fi 6 Router', '/items/router.svg', 159.00, 13),
('4TB Hard Drive', '/items/hard-drive.svg', 99.99, 20),
('Gaming Chair', '/items/gaming-chair.svg', 289.00, 4),
('Monitor Arm', '/items/monitor-arm.svg', 79.00, 16),
('USB Desk Microphone', '/items/microphone.svg', 119.00, 0),
('XL Mouse Pad', '/items/mouse-pad.svg', 24.99, 45)
) WHERE @first_start;

INSERT INTO favorites (user_id, item_id)
SELECT * FROM (VALUES
(1, 1),
(1, 7)
) WHERE @first_start;

INSERT INTO orders (user_id, order_date, shipping_address, total_price, status)
SELECT * FROM (VALUES
(1, '2026-11-01 10:30:00', 'Tel Aviv, Israel', 209.87, 'CLOSE')
) WHERE @first_start;

INSERT INTO order_items (order_id, item_id, quantity, price)
SELECT * FROM (VALUES
(1, 3, 1, 59.90),
(1, 5, 3, 49.99)
) WHERE @first_start;
