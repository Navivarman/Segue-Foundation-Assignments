DELIMITER //

CREATE PROCEDURE BookSeat(
    IN p_passenger_id INT,
    IN p_flight_id INT,
    IN p_seat_id INT,
    IN p_fare DECIMAL(10,2)
)
BEGIN
    DECLARE v_status VARCHAR(20) DEFAULT NULL;

    DECLARE CONTINUE HANDLER FOR NOT FOUND
        SET v_status = NULL;

    START TRANSACTION;

    -- Lock the seat row and check its current status
    SELECT seat_status
    INTO v_status
    FROM Seats
    WHERE seat_id = p_seat_id
      AND flight_id = p_flight_id
    FOR UPDATE;

    -- Check whether the seat is available
    IF v_status = 'AVAILABLE' THEN

        -- Insert the booking
        INSERT INTO Bookings (
            passenger_id,
            flight_id,
            seat_id,
            fare,
            booking_status
        )
        VALUES (
            p_passenger_id,
            p_flight_id,
            p_seat_id,
            p_fare,
            'CONFIRMED'
        );

        -- Update the seat status
        UPDATE Seats
        SET seat_status = 'BOOKED'
        WHERE seat_id = p_seat_id
          AND flight_id = p_flight_id;

        COMMIT;

        SELECT 'Booking successful' AS message;

    ELSE

        ROLLBACK;

        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Seat is not available';

    END IF;
END //

DELIMITER ;

CALL BookSeat(1, 101, 501, 4500.00);