package com.smartevent.dao;

import com.smartevent.db.DatabaseConnection;
import com.smartevent.model.Booking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO: CRUD operations for the Bookings table.
 */
public class BookingDAO {

    /** Creates a booking and returns the generated booking id, or -1 on failure. */
    public int createBooking(Booking booking) throws SQLException {
        String sql = "INSERT INTO Bookings (event_id, user_id, seats_booked, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, booking.getEventId());
            ps.setInt(2, booking.getUserId());
            ps.setInt(3, booking.getSeatsBooked());
            ps.setString(4, "CONFIRMED");
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public List<Booking> getAllBookings() throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.id, b.event_id, b.user_id, b.seats_booked, " +
                     "b.booking_date, b.status, e.name AS event_name, " +
                     "u.name AS user_name, u.email AS user_email " +
                     "FROM Bookings b " +
                     "JOIN Events e ON b.event_id = e.id " +
                     "JOIN Users u ON b.user_id = u.id " +
                     "ORDER BY b.booking_date DESC";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Booking> getBookingsByEvent(int eventId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.id, b.event_id, b.user_id, b.seats_booked, " +
                     "b.booking_date, b.status, e.name AS event_name, " +
                     "u.name AS user_name, u.email AS user_email " +
                     "FROM Bookings b " +
                     "JOIN Events e ON b.event_id = e.id " +
                     "JOIN Users u ON b.user_id = u.id " +
                     "WHERE b.event_id = ? ORDER BY b.booking_date DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public int getTotalBookings() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Bookings";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int getTotalSeatsBooked() throws SQLException {
        String sql = "SELECT COALESCE(SUM(seats_booked), 0) FROM Bookings";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getInt("id"));
        b.setEventId(rs.getInt("event_id"));
        b.setUserId(rs.getInt("user_id"));
        b.setSeatsBooked(rs.getInt("seats_booked"));
        b.setStatus(rs.getString("status"));
        b.setEventName(rs.getString("event_name"));
        b.setUserName(rs.getString("user_name"));
        b.setUserEmail(rs.getString("user_email"));
        Timestamp ts = rs.getTimestamp("booking_date");
        if (ts != null) b.setBookingDate(ts.toLocalDateTime());
        return b;
    }
}
