-- ============================================================
-- Smart Event & Ticket Booking System - Database Setup
-- ============================================================

CREATE DATABASE IF NOT EXISTS smart_event_booking;
USE smart_event_booking;

-- Events Table
CREATE TABLE IF NOT EXISTS Events (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    event_date DATE NOT NULL,
    event_time TIME NOT NULL,
    venue VARCHAR(200) NOT NULL,
    category VARCHAR(50) NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    description TEXT,
    is_featured BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Users Table
CREATE TABLE IF NOT EXISTS Users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Bookings Table
CREATE TABLE IF NOT EXISTS Bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    event_id INT NOT NULL,
    user_id INT NOT NULL,
    seats_booked INT NOT NULL DEFAULT 1,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'CONFIRMED',
    FOREIGN KEY (event_id) REFERENCES Events(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES Users(id) ON DELETE CASCADE
);

-- ============================================================
-- Sample Data
-- ============================================================

INSERT INTO Users (name, email, phone) VALUES
('Alice Johnson', 'alice@example.com', '555-0101'),
('Bob Smith', 'bob@example.com', '555-0102'),
('Carol White', 'carol@example.com', '555-0103');

INSERT INTO Events (name, event_date, event_time, venue, category, total_seats, available_seats, description, is_featured) VALUES
('Future Beats Music Festival', '2026-05-15', '18:00:00', 'Central Park Arena', 'Music', 500, 500, 'A spectacular night of electronic and live music performances.', TRUE),
('AI & Machine Learning Summit', '2026-04-20', '09:00:00', 'Tech Hub Convention Center', 'Technology', 300, 300, 'Explore the latest trends in AI and machine learning.', TRUE),
('City Marathon 2026', '2026-06-01', '07:00:00', 'Downtown City Center', 'Sports', 1000, 1000, 'Annual city marathon open to all fitness levels.', FALSE),
('Comedy Night Live', '2026-04-10', '20:00:00', 'The Laugh Factory', 'Entertainment', 200, 200, 'Stand-up comedy with top local and national comedians.', FALSE),
('Spring Art Exhibition', '2026-05-05', '10:00:00', 'Modern Art Gallery', 'Arts', 150, 150, 'Showcasing contemporary works from emerging artists.', FALSE);

-- ============================================================
-- Useful Views
-- ============================================================

CREATE OR REPLACE VIEW BookingDetails AS
SELECT 
    b.id AS booking_id,
    e.name AS event_name,
    e.category,
    e.event_date,
    e.event_time,
    e.venue,
    u.name AS participant_name,
    u.email,
    b.seats_booked,
    b.booking_date,
    b.status
FROM Bookings b
JOIN Events e ON b.event_id = e.id
JOIN Users u ON b.user_id = u.id;

SELECT 'Database setup complete!' AS Status;
