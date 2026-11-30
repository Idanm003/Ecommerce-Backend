INSERT INTO users (username, password, active, roles, permissions) VALUES
('Idan', '1234', 1, 'ADMIN', ''),
('Dana', '1234', 1, 'USER', '');

INSERT INTO profile (user_id, first_name, last_name, email, phone, country, city) VALUES
(1, 'Idan', 'Magen', 'Idan@example.com', '050-1234567', 'Israel', 'Tel Aviv'),
(2, 'Dana', 'Levi', 'DLevi@example.com', '052-7654321', 'Israel', 'Haifa');

INSERT INTO items (title, photo_url, price, stock) VALUES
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
('Graphics Card 16GB', '/items/graphics-card.png', 899.00, 6),
('Processor 8-Core', '/items/processor.png', 379.00, 14),
('ATX Motherboard', '/items/motherboard.png', 219.00, 9),
('32GB DDR5 RAM Kit', '/items/ram.png', 129.99, 25),
('1TB NVMe SSD', '/items/nvme-ssd.png', 89.99, 35),
('850W Power Supply', '/items/power-supply.png', 139.00, 0),
('Mid-Tower PC Case', '/items/pc-case.png', 109.00, 11),
('CPU Liquid Cooler', '/items/cpu-cooler.png', 149.00, 2),
('External SSD 2TB', '/items/external-ssd.png', 169.00, 18),
('USB-C Hub 7-in-1', '/items/usb-hub.png', 45.99, 60),
('Wi-Fi 6 Router', '/items/router.png', 159.00, 13),
('4TB Hard Drive', '/items/hard-drive.png', 99.99, 20),
('Gaming Chair', '/items/gaming-chair.png', 289.00, 4),
('Monitor Arm', '/items/monitor-arm.png', 79.00, 16),
('USB Desk Microphone', '/items/microphone.png', 119.00, 0),
('XL Mouse Pad', '/items/mouse-pad.png', 24.99, 45);

/*
NEED TO UPDATE PHOTO_URL FOR ACTUAL IMAGE OF ITEMS
*/

INSERT INTO favorites (user_id, item_id) VALUES
(1, 1),
(1, 7);

INSERT INTO orders (user_id, order_date, shipping_address, total_price, status) VALUES
(1, '2026-11-01 10:30:00', 'Tel Aviv, Israel', 209.87, 'CLOSE');

INSERT INTO order_items (order_id, item_id, quantity, price) VALUES
(1, 3, 1, 59.90),
(1, 5, 3, 49.99);
