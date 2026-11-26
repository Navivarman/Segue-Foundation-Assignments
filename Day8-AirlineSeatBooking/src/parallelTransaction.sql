START TRANSACTION;

SELECT seat_status
FROM Seats
WHERE seat_id = 501
  AND flight_id = 101
FOR UPDATE;

START TRANSACTION;

SELECT seat_status
FROM Seats
WHERE seat_id = 501
  AND flight_id = 101
FOR UPDATE;

INSERT INTO Bookings (
    passenger_id, flight_id, seat_id, fare
)
VALUES (1, 101, 501, 4500.00);

UPDATE Seats
SET seat_status = 'BOOKED'
WHERE seat_id = 501
  AND flight_id = 101;

COMMIT;

ROLLBACK;