SELECT
    passenger_id,
    flight_id,
    fare,
    RANK() OVER (
        PARTITION BY flight_id
        ORDER BY fare DESC
    ) AS fare_rank,
    DENSE_RANK() OVER (
        PARTITION BY flight_id
        ORDER BY fare DESC
    ) AS dense_fare_rank
FROM Bookings
WHERE booking_status = 'CONFIRMED';