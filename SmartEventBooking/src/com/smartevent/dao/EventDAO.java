package com.smartevent.dao;

import com.smartevent.db.DatabaseConnection;
import com.smartevent.model.Event;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO: All CRUD operations for the Events table.
 */
public class EventDAO {

    // ── CREATE ────────────────────────────────────────────────

    public boolean createEvent(Event event) throws SQLException {
        String sql = "INSERT INTO Events (name, event_date, event_time, venue, category, " +
                     "total_seats, available_seats, description, is_featured) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, event.getName());
            ps.setDate(2, Date.valueOf(event.getDate()));
            ps.setTime(3, Time.valueOf(event.getTime()));
            ps.setString(4, event.getVenue());
            ps.setString(5, event.getCategory());
            ps.setInt(6, event.getTotalSeats());
            ps.setInt(7, event.getAvailableSeats());
            ps.setString(8, event.getDescription());
            ps.setBoolean(9, event.isFeatured());
            return ps.executeUpdate() > 0;
        }
    }

    // ── READ ALL ──────────────────────────────────────────────

    public List<Event> getAllEvents() throws SQLException {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM Events ORDER BY event_date ASC";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── READ FEATURED ─────────────────────────────────────────

    public List<Event> getFeaturedEvents() throws SQLException {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM Events WHERE is_featured = TRUE ORDER BY event_date ASC LIMIT 3";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── READ BY ID ────────────────────────────────────────────

    public Event getEventById(int id) throws SQLException {
        String sql = "SELECT * FROM Events WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    // ── SEARCH ────────────────────────────────────────────────

    public List<Event> searchEvents(String keyword, String category) throws SQLException {
        List<Event> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Events WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (name LIKE ? OR venue LIKE ?)");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        if (category != null && !category.equals("All")) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        sql.append(" ORDER BY event_date ASC");

        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── UPDATE ────────────────────────────────────────────────

    public boolean updateEvent(Event event) throws SQLException {
        String sql = "UPDATE Events SET name=?, event_date=?, event_time=?, venue=?, " +
                     "category=?, total_seats=?, available_seats=?, description=?, is_featured=? " +
                     "WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, event.getName());
            ps.setDate(2, Date.valueOf(event.getDate()));
            ps.setTime(3, Time.valueOf(event.getTime()));
            ps.setString(4, event.getVenue());
            ps.setString(5, event.getCategory());
            ps.setInt(6, event.getTotalSeats());
            ps.setInt(7, event.getAvailableSeats());
            ps.setString(8, event.getDescription());
            ps.setBoolean(9, event.isFeatured());
            ps.setInt(10, event.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── UPDATE SEATS ──────────────────────────────────────────

    public boolean updateAvailableSeats(int eventId, int seatsToReduce) throws SQLException {
        String sql = "UPDATE Events SET available_seats = available_seats - ? " +
                     "WHERE id = ? AND available_seats >= ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, seatsToReduce);
            ps.setInt(2, eventId);
            ps.setInt(3, seatsToReduce);
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ────────────────────────────────────────────────

    public boolean deleteEvent(int id) throws SQLException {
        String sql = "DELETE FROM Events WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ── DASHBOARD STATS ───────────────────────────────────────

    public int getTotalEvents() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Events";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ── HELPER ───────────────────────────────────────────────

    private Event mapRow(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setId(rs.getInt("id"));
        e.setName(rs.getString("name"));
        e.setDate(rs.getDate("event_date").toLocalDate());
        e.setTime(rs.getTime("event_time").toLocalTime());
        e.setVenue(rs.getString("venue"));
        e.setCategory(rs.getString("category"));
        e.setTotalSeats(rs.getInt("total_seats"));
        e.setAvailableSeats(rs.getInt("available_seats"));
        e.setDescription(rs.getString("description"));
        e.setFeatured(rs.getBoolean("is_featured"));
        return e;
    }
}
