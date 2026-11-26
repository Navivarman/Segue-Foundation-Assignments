--Test 1: Successful single-row UPDATE
UPDATE product_price
SET selling_price = 47000
WHERE product_id = 101;

SELECT *
FROM product_price
WHERE product_id = 101;

SELECT *
FROM price_audit;

--Test 2: Rejected single-row UPDATE
UPDATE product_price
SET selling_price = 9000
WHERE product_id = 102;

SELECT *
FROM product_price
WHERE product_id = 102;

--Test 3: Successful multi-row UPDATE
UPDATE product_price
SET selling_price = selling_price + 500
WHERE product_id IN (103, 104, 105);

SELECT *
FROM product_price
WHERE product_id IN (103, 104, 105);

SELECT *
FROM price_audit
ORDER BY audit_id;

--Test 4: Multi-row UPDATE with an invalid price
UPDATE product_price
SET selling_price =
    CASE
        WHEN product_id = 101 THEN 50000
        WHEN product_id = 102 THEN 5000
    END
WHERE product_id IN (101, 102);

SELECT *
FROM product_price
WHERE product_id IN (101, 102);

SELECT *
FROM price_audit
ORDER BY audit_id;