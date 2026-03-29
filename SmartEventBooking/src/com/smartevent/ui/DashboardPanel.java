package com.smartevent.ui;

import com.smartevent.dao.BookingDAO;
import com.smartevent.dao.EventDAO;
import com.smartevent.dao.UserDAO;
import com.smartevent.model.Event;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.smartevent.ui.UIConstants.*;

/**
 * Dashboard panel: stat cards + featured events strip + live clock.
 */
public class DashboardPanel extends JPanel {

    private final EventDAO   eventDAO   = new EventDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final UserDAO    userDAO    = new UserDAO();

    private JLabel lblTotalEvents;
    private JLabel lblTotalBookings;
    private JLabel lblTotalUsers;
    private JLabel lblTotalSeats;
    private JLabel lblClock;
    private JPanel featuredPanel;

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 10, 16));

        add(buildTopBar(),       BorderLayout.NORTH);
        add(buildStatsRow(),     BorderLayout.CENTER);
        add(buildFeaturedArea(), BorderLayout.SOUTH);

        startClock();
        refresh();
    }

    // ── Top bar ───────────────────────────────────────────────

    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JLabel title = makeLabel("🎟  Smart Event & Ticket Booking", FONT_TITLE, TEXT_PRIMARY);
        p.add(title, BorderLayout.WEST);

        lblClock = makeLabel("", FONT_MONO, ACCENT_CYAN);
        p.add(lblClock, BorderLayout.EAST);

        return p;
    }

    // ── Stats cards ───────────────────────────────────────────

    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setBackground(BG_DARK);

        lblTotalEvents   = statCard("📅 Events",   "0", ACCENT_PURPLE, row);
        lblTotalBookings = statCard("🎫 Bookings", "0", ACCENT_PINK,   row);
        lblTotalUsers    = statCard("👤 Users",    "0", ACCENT_CYAN,   row);
        lblTotalSeats    = statCard("💺 Seats Sold","0", ACCENT_YELLOW, row);

        return row;
    }

    /** Creates one stat card and returns the value label. */
    private JLabel statCard(String title, String value, Color accent, JPanel parent) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 2, true),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JLabel lblTitle = makeLabel(title, FONT_BODY, TEXT_SECONDARY);
        JLabel lblValue = makeLabel(value, new Font("Segoe UI", Font.BOLD, 28), accent);
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        lblValue.setHorizontalAlignment(JLabel.CENTER);

        card.add(lblTitle);
        card.add(lblValue);
        parent.add(card);
        return lblValue;
    }

    // ── Featured events ───────────────────────────────────────

    private JPanel buildFeaturedArea() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setBackground(BG_DARK);
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        wrapper.add(makeLabel("⭐  Featured Events", FONT_HEADER, ACCENT_YELLOW), BorderLayout.NORTH);

        featuredPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        featuredPanel.setBackground(BG_DARK);
        wrapper.add(featuredPanel, BorderLayout.CENTER);

        return wrapper;
    }

    // ── Refresh data ──────────────────────────────────────────

    public void refresh() {
        try {
            lblTotalEvents.setText(String.valueOf(eventDAO.getTotalEvents()));
            lblTotalBookings.setText(String.valueOf(bookingDAO.getTotalBookings()));
            lblTotalUsers.setText(String.valueOf(userDAO.getTotalUsers()));
            lblTotalSeats.setText(String.valueOf(bookingDAO.getTotalSeatsBooked()));
            refreshFeatured();
        } catch (SQLException ex) {
            System.err.println("Dashboard refresh error: " + ex.getMessage());
        }
    }

    private void refreshFeatured() throws SQLException {
        featuredPanel.removeAll();
        List<Event> events = eventDAO.getFeaturedEvents();

        if (events.isEmpty()) {
            JLabel none = makeLabel("No featured events.", FONT_BODY, TEXT_SECONDARY);
            none.setHorizontalAlignment(JLabel.CENTER);
            featuredPanel.add(none);
        } else {
            for (Event e : events) {
                featuredPanel.add(buildFeaturedCard(e));
            }
            // fill empty slots
            for (int i = events.size(); i < 3; i++) {
                JPanel blank = new JPanel();
                blank.setBackground(BG_DARK);
                featuredPanel.add(blank);
            }
        }

        featuredPanel.revalidate();
        featuredPanel.repaint();
    }

    private JPanel buildFeaturedCard(Event e) {
        Color accent = categoryColor(e.getCategory());

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 2, true),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel lName  = makeLabel("🎤 " + truncate(e.getName(), 28), FONT_HEADER, TEXT_PRIMARY);
        JLabel lCat   = makeLabel(e.getCategory(), FONT_SMALL, accent);
        JLabel lDate  = makeLabel("📅 " + e.getDate(), FONT_SMALL, TEXT_SECONDARY);
        JLabel lVenue = makeLabel("📍 " + truncate(e.getVenue(), 26), FONT_SMALL, TEXT_SECONDARY);
        JLabel lSeats = makeLabel("💺 " + e.getAvailableSeats() + " seats left", FONT_BODY, SUCCESS);

        for (JLabel lbl : new JLabel[]{lName, lCat, lDate, lVenue, lSeats}) {
            lbl.setAlignmentX(LEFT_ALIGNMENT);
            card.add(lbl);
            card.add(Box.createVerticalStrut(3));
        }

        return card;
    }

    // ── Live clock (multithreading) ────────────────────────────

    private void startClock() {
        Thread clockThread = new Thread(() -> {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm:ss");
            while (!Thread.currentThread().isInterrupted()) {
                String now = LocalDateTime.now().format(fmt);
                SwingUtilities.invokeLater(() -> lblClock.setText("🕐 " + now));
                try { Thread.sleep(1000); } catch (InterruptedException e) { break; }
            }
        });
        clockThread.setDaemon(true);
        clockThread.start();
    }

    // ── Utility ───────────────────────────────────────────────

    private String truncate(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
