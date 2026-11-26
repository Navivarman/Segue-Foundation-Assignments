CREATE VIEW FlightRevenue AS (
    SELECT
        booking_id,
        passenger_id,
        flight_id,
        fare,
        booking_time,

        SUM(fare) OVER (
            PARTITION BY flight_id
            ORDER BY booking_time, booking_id
            ROWS BETWEEN UNBOUNDED PRECEDING
                     AND CURRENT ROW
        ) AS running_revenue

    FROM Bookings
    WHERE booking_status = 'CONFIRMED'
)

SELECT
    booking_id,
    passenger_id,
    flight_id,
    fare,
    running_revenue
FROM FlightRevenue
ORDER BY flight_id, booking_time, booking_id;