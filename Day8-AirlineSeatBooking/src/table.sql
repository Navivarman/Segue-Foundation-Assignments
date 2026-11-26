CREATE TABLE Seats (
    seat_id INT PRIMARY KEY,
    flight_id INT NOT NULL,
    seat_number VARCHAR(10),
    seat_status VARCHAR(20) DEFAULT 'AVAILABLE'
) ENGINE = InnoDB;

CREATE TABLE Passengers (
    passenger_id INT PRIMARY KEY,
    passenger_name VARCHAR(100)
) ENGINE = InnoDB;

CREATE TABLE Bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    passenger_id INT NOT NULL,
    flight_id INT NOT NULL,
    seat_id INT NOT NULL,
    fare DECIMAL(10,2) NOT NULL,
    booking_status VARCHAR(20) DEFAULT 'CONFIRMED',
    booking_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (flight_id, seat_id)
) ENGINE = InnoDB;