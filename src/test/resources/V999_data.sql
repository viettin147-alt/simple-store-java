-- Xóa dữ liệu cũ để tránh xung đột (Tùy thuộc vào cấu hình DB của bạn)
DELETE FROM product;
DELETE FROM category;

-- 1. Thêm dữ liệu mẫu cho Category (Bảng danh mục)
INSERT INTO category (id, name) VALUES (1, 'Laptop');
INSERT INTO category (id, name) VALUES (2, 'Điện thoại');
INSERT INTO category (id, name) VALUES (3, 'Phụ kiện');

-- 2. Thêm dữ liệu mẫu cho Product (Bảng sản phẩm)
-- Category 1: Laptop
INSERT INTO product (id, name, description, category_id)
VALUES (1, 'Laptop Asus Zenbook', 'Máy tính xách tay Asus văn phòng mỏng nhẹ sang trọng', 1);

INSERT INTO product (id, name, description, category_id)
VALUES (2, 'Laptop Gaming MSI', 'Máy tính chơi game cấu hình cao đồ họa mạnh mẽ', 1);

-- Category 2: Điện thoại
INSERT INTO product (id, name, description, category_id)
VALUES (3, 'Điện thoại iPhone 15 Pro', 'Flagship mới nhất đến từ Apple hiệu năng đỉnh cao', 2);

INSERT INTO product (id, name, description, category_id)
VALUES (4, 'Điện thoại Samsung Galaxy S24', 'Điện thoại thông minh tích hợp công nghệ AI tiên tiến', 2);

-- Category 3: Phụ kiện (Không có sản phẩm nào để test case count = 0)