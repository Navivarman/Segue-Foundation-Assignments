--Display all triggers in the current database
SELECT
    TRIGGER_NAME,
    EVENT_MANIPULATION,
    EVENT_OBJECT_TABLE,
    ACTION_TIMING,
    ACTION_STATEMENT
FROM information_schema.TRIGGERS
WHERE TRIGGER_SCHEMA = DATABASE();

--Display only triggers for product_price
SELECT *
FROM information_schema.TRIGGERS
WHERE TRIGGER_SCHEMA = 'RetailDB'
AND EVENT_OBJECT_TABLE = 'product_price';


SHOW TRIGGERS;
SHOW CREATE TRIGGER before_price_update;