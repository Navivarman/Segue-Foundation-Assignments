CREATE DATABASE IF NOT EXISTS RetailDB;
USE RetailDB;

CREATE TABLE product_price (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    cost_price DECIMAL(10,2) NOT NULL,
    selling_price DECIMAL(10,2) NOT NULL
) ENGINE = InnoDB;

CREATE TABLE price_audit (
    audit_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    old_price DECIMAL(10,2),
    new_price DECIMAL(10,2),
    changed_by VARCHAR(255),
    changed_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE = InnoDB;

INSERT INTO product_price
(product_id, product_name, cost_price, selling_price)
VALUES
(101, 'Laptop', 40000, 45000),
(102, 'Mobile', 10000, 13000),
(103, 'Keyboard', 500, 800),
(104, 'Mouse', 200, 350),
(105, 'Monitor', 8000, 10000);

DELIMITER //

CREATE TRIGGER before_price_update
BEFORE UPDATE ON product_price
FOR EACH ROW
BEGIN

    IF NEW.selling_price < NEW.cost_price THEN

        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT =
        'Price update rejected: Selling price cannot be below cost price';

    END IF;

END //

DELIMITER ;


DELIMITER //

CREATE TRIGGER after_price_update
AFTER UPDATE ON product_price
FOR EACH ROW
BEGIN

    IF OLD.selling_price <> NEW.selling_price THEN

        INSERT INTO price_audit (
            product_id,
            old_price,
            new_price,
            changed_by,
            changed_at
        )
        VALUES (
            NEW.product_id,
            OLD.selling_price,
            NEW.selling_price,
            USER(),
            NOW()
        );

    END IF;

END //

DELIMITER ;