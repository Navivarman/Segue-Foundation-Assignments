SELECT
    p.passenger_name,
    b.flight_id,
    b.fare
FROM Bookings b
JOIN Passengers p
    ON b.passenger_id = p.passenger_id
WHERE b.booking_status = 'CONFIRMED'
  AND b.fare > (
      SELECT AVG(b2.fare)
      FROM Bookings b2
      WHERE b2.flight_id = b.flight_id
        AND b2.booking_status = 'CONFIRMED'
  );