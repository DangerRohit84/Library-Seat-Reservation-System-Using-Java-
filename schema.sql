DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS seats;

CREATE TABLE seats (
    seat_id INT AUTO_INCREMENT PRIMARY KEY,
    seat_number VARCHAR(10) NOT NULL UNIQUE,
    status VARCHAR(20) DEFAULT 'AVAILABLE'
);

CREATE TABLE bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    roll_no VARCHAR(100),
    seat_id INT,
    booking_date DATE,
    time_slot VARCHAR(50),
    booking_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    remarks VARCHAR(255),
    FOREIGN KEY (seat_id) REFERENCES seats(seat_id),
    FOREIGN KEY (roll_no) REFERENCES student_info(roll_no)
);

-- Insert dummy seats
INSERT INTO seats (seat_number, status) VALUES ('A1', 'AVAILABLE');
INSERT INTO seats (seat_number, status) VALUES ('A2', 'AVAILABLE');
INSERT INTO seats (seat_number, status) VALUES ('A3', 'AVAILABLE');
INSERT INTO seats (seat_number, status) VALUES ('A4', 'AVAILABLE');
INSERT INTO seats (seat_number, status) VALUES ('B1', 'AVAILABLE');
INSERT INTO seats (seat_number, status) VALUES ('B2', 'AVAILABLE');
INSERT INTO seats (seat_number, status) VALUES ('B3', 'AVAILABLE');
INSERT INTO seats (seat_number, status) VALUES ('B4', 'AVAILABLE');
