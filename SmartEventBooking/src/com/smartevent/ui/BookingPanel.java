package com.smartevent.ui;

import com.smartevent.dao.BookingDAO;
import com.smartevent.dao.EventDAO;
import com.smartevent.dao.UserDAO;
import com.smartevent.model.Booking;
import com.smartevent.model.Event;
import com.smartevent.model.User;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.smartevent.ui.UIConstants.*;

/**
 * Panel for booking tickets.
 * Features:
 *  - Live seat availability counter
 *  - Countdown timer thread per selected event
 *  - Booking history table
 */
public class BookingPanel extends JPanel {

    private final EventDAO   eventDAO   = new EventDAO();
    private final UserDAO    userDAO    = new UserDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    private Runnable onChangeCallback;

    // ── Booking form ──────────────────────────────────────────
    private JComboBox<String> cbEvents;
    private JComboBox<String> cbUsers;
    private JSpinner          spSeats;
    private JLabel            lblAvailSeats;
    private JLabel            lblCountdown;
    private JLabel            lblStatus;

    // ── Bookings table ────────────────────────────────────────
    private DefaultTableModel tableModel;

    // ── State ─────────────────────────────────────────────────
    private List<Event> eventList;
    private List<User>  userList;
    private Thread      countdownThread;

    public BookingPanel(Runnable onChangeCallback) {
        this.onChangeCallback = onChangeCallback;
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        add(buildFormPanel(),  BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);

        loadCombos();
        loadBookings();
    }

    // ── Booking form ──────────────────────────────────────────

    private JPanel buildFormPanel() {
        JPanel outer = makeCard("Book a Ticket 🎟️");
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.setPreferredSize(new Dimension(310, 0));

        // Event selector
        cbEvents = new JComboBox<>();
        cbEvents.setBackground(BG_CARD2); cbEvents.setForeground(TEXT_PRIMARY); cbEvents.setFont(FONT_BODY);
        cbEvents.addActionListener(e -> onEventSelected());
        addRow(outer, "Select Event *", cbEvents);

        // Live availability
        lblAvailSeats = makeLabel("💺 Available: —", FONT_HEADER, SUCCESS);
        lblAvailSeats.setAlignmentX(LEFT_ALIGNMENT);
        outer.add(lblAvailSeats);
        outer.add(Box.createVerticalStrut(6));

        // Countdown
        lblCountdown = makeLabel("⏳ —", FONT_MONO, ACCENT_CYAN);
        lblCountdown.setAlignmentX(LEFT_ALIGNMENT);
        outer.add(lblCountdown);
        outer.add(Box.createVerticalStrut(10));

        // User selector
        cbUsers = new JComboBox<>();
        cbUsers.setBackground(BG_CARD2); cbUsers.setForeground(TEXT_PRIMARY); cbUsers.setFont(FONT_BODY);
        addRow(outer, "Select Participant *", cbUsers);

        // Seats
        spSeats = makeSpinner(1, 20, 1);
        addRow(outer, "Number of Seats", spSeats);

        outer.add(Box.createVerticalStrut(10));

        JButton btnBook = makeButton("🎟  Book Tickets", ACCENT_PINK, Color.WHITE);
        btnBook.setAlignmentX(LEFT_ALIGNMENT);
        btnBook.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnBook.addActionListener(e -> bookTicket());
        outer.add(btnBook);

        outer.add(Box.createVerticalStrut(8));

        JButton btnExport = makeButton("📄 Export Bookings", BG_CARD2, ACCENT_CYAN);
        btnExport.setAlignmentX(LEFT_ALIGNMENT);
        btnExport.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnExport.addActionListener(e -> exportBookings());
        outer.add(btnExport);

        outer.add(Box.createVerticalStrut(10));

        lblStatus = makeLabel(" ", FONT_SMALL, SUCCESS);
        lblStatus.setAlignmentX(LEFT_ALIGNMENT);
        outer.add(lblStatus);

        return outer;
    }

    // ── Bookings table ────────────────────────────────────────

    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(BG_DARK);

        p.add(makeLabel("📋 Booking History", FONT_HEADER, TEXT_PRIMARY), BorderLayout.NORTH);

        String[] cols = {"#", "Event", "Participant", "Email", "Seats", "Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(row % 2 == 0 ? BG_CARD : BG_CARD2);
                c.setForeground(col == 6 ? SUCCESS : TEXT_PRIMARY);
                if (isRowSelected(row)) c.setBackground(ACCENT_PURPLE.darker());
                return c;
            }
        };

        table.setBackground(BG_CARD); table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_BODY); table.setRowHeight(26);
        table.setShowGrid(false); table.setIntercellSpacing(new Dimension(0, 2));

        JTableHeader header = table.getTableHeader();
        header.setBackground(ACCENT_PINK); header.setForeground(Color.WHITE); header.setFont(FONT_HEADER);

        int[] widths = {40, 200, 130, 160, 50, 150, 80};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(ACCENT_PINK.darker(), 1));
        p.add(sp, BorderLayout.CENTER);

        JButton btnRefresh = makeButton("🔄 Refresh", BG_CARD2, ACCENT_CYAN);
        btnRefresh.addActionListener(e -> loadBookings());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(BG_DARK); bottom.add(btnRefresh);
        p.add(bottom, BorderLayout.SOUTH);

        return p;
    }

    // ── Book ticket ───────────────────────────────────────────

    private void bookTicket() {
        int eventIdx = cbEvents.getSelectedIndex();
        int userIdx  = cbUsers.getSelectedIndex();
        if (eventIdx < 0 || userIdx < 0) { showStatus("⚠ Select event and participant.", WARNING); return; }

        Event event = eventList.get(eventIdx);
        User  user  = userList.get(userIdx);
        int   seats = (int) spSeats.getValue();

        if (seats > event.getAvailableSeats()) {
            showStatus("❌ Not enough seats available.", DANGER); return;
        }

        try {
            // Create booking in DB
            Booking booking = new Booking(event.getId(), user.getId(), seats);
            int bookingId   = bookingDAO.createBooking(booking);

            if (bookingId < 0) { showStatus("❌ Booking failed.", DANGER); return; }

            // Update available seats
            boolean updated = eventDAO.updateAvailableSeats(event.getId(), seats);
            if (!updated) { showStatus("❌ Seat update failed.", DANGER); return; }

            // Refresh local state
            event.setAvailableSeats(event.getAvailableSeats() - seats);
            updateAvailLabel(event);

            // Popup notification
            showBookingPopup(event, user, seats, bookingId);

            showStatus("✅ Booked! ID #" + bookingId, SUCCESS);
            loadBookings();
            if (onChangeCallback != null) onChangeCallback.run();

        } catch (SQLException ex) {
            showStatus("❌ DB Error: " + ex.getMessage(), DANGER);
        }
    }

    // ── Popup notification ────────────────────────────────────

    private void showBookingPopup(Event event, User user, int seats, int bookingId) {
        String msg = String.format(
            "<html><div style='font-family:Segoe UI;font-size:13px;'>" +
            "<b style='font-size:16px;color:#50d282;'>🎉 Booking Confirmed!</b><br><br>" +
            "<b>Booking ID:</b> #%d<br>" +
            "<b>Event:</b> %s<br>" +
            "<b>Participant:</b> %s<br>" +
            "<b>Seats Booked:</b> %d<br>" +
            "<b>Date:</b> %s at %s<br>" +
            "<b>Venue:</b> %s" +
            "</div></html>",
            bookingId, event.getName(), user.getName(), seats,
            event.getDate(), event.getTime(), event.getVenue()
        );

        JOptionPane pane = new JOptionPane(msg, JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = pane.createDialog(this, "✅ Booking Successful");
        dialog.getContentPane().setBackground(BG_CARD);
        dialog.setVisible(true);
    }

    // ── Export bookings ───────────────────────────────────────

    private void exportBookings() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Export Bookings");
        fc.setSelectedFile(new java.io.File("bookings_export.txt"));
        int result = fc.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        try (java.io.PrintWriter pw = new java.io.PrintWriter(fc.getSelectedFile())) {
            pw.println("=== Smart Event & Ticket Booking System - Booking Report ===");
            pw.println("Exported: " + LocalDateTime.now());
            pw.println("─".repeat(80));
            pw.printf("%-5s %-30s %-20s %-6s %-20s %-10s%n",
                "#", "Event", "Participant", "Seats", "Booking Date", "Status");
            pw.println("─".repeat(80));

            List<Booking> bookings = bookingDAO.getAllBookings();
            for (Booking b : bookings) {
                pw.printf("%-5d %-30s %-20s %-6d %-20s %-10s%n",
                    b.getId(),
                    truncate(b.getEventName(), 28),
                    truncate(b.getUserName(), 18),
                    b.getSeatsBooked(),
                    b.getBookingDate() != null ? b.getBookingDate().toString().substring(0, 16) : "—",
                    b.getStatus());
            }
            pw.println("─".repeat(80));
            pw.println("Total bookings: " + bookings.size());
            showStatus("📄 Exported to " + fc.getSelectedFile().getName(), SUCCESS);
        } catch (Exception ex) {
            showStatus("❌ Export failed: " + ex.getMessage(), DANGER);
        }
    }

    // ── Countdown timer (multithreading) ──────────────────────

    private void startCountdown(Event event) {
        if (countdownThread != null) countdownThread.interrupt();

        countdownThread = new Thread(() -> {
            LocalDate today = LocalDate.now();
            if (event.getDate().isBefore(today)) {
                SwingUtilities.invokeLater(() -> lblCountdown.setText("⏰ Event has passed"));
                return;
            }
            while (!Thread.currentThread().isInterrupted()) {
                LocalDateTime eventDT = LocalDateTime.of(event.getDate(), event.getTime());
                LocalDateTime now     = LocalDateTime.now();
                long days    = ChronoUnit.DAYS.between(now, eventDT);
                long hours   = ChronoUnit.HOURS.between(now, eventDT) % 24;
                long minutes = ChronoUnit.MINUTES.between(now, eventDT) % 60;
                long seconds = ChronoUnit.SECONDS.between(now, eventDT) % 60;

                if (days < 0) {
                    SwingUtilities.invokeLater(() -> lblCountdown.setText("⏰ Event started!"));
                    break;
                }
                String text = String.format("⏰ %dd %02dh %02dm %02ds", days, hours, minutes, seconds);
                SwingUtilities.invokeLater(() -> lblCountdown.setText(text));

                try { Thread.sleep(1000); } catch (InterruptedException e) { break; }
            }
        });
        countdownThread.setDaemon(true);
        countdownThread.start();
    }

    // ── Load helpers ──────────────────────────────────────────

    public void loadCombos() {
        try {
            eventList = eventDAO.getAllEvents();
            cbEvents.removeAllItems();
            for (Event e : eventList)
                cbEvents.addItem(e.getName() + " [" + e.getDate() + "]");
            if (!eventList.isEmpty()) onEventSelected();

            userList = userDAO.getAllUsers();
            cbUsers.removeAllItems();
            for (User u : userList)
                cbUsers.addItem(u.getName() + " — " + u.getEmail());
        } catch (SQLException ex) {
            showStatus("❌ Load error: " + ex.getMessage(), DANGER);
        }
    }

    public void loadBookings() {
        try {
            List<Booking> bookings = bookingDAO.getAllBookings();
            tableModel.setRowCount(0);
            for (Booking b : bookings) {
                tableModel.addRow(new Object[]{
                    b.getId(), b.getEventName(), b.getUserName(), b.getUserEmail(),
                    b.getSeatsBooked(),
                    b.getBookingDate() != null ? b.getBookingDate().toString().substring(0, 16) : "—",
                    b.getStatus()
                });
            }
        } catch (SQLException ex) {
            showStatus("❌ Load error: " + ex.getMessage(), DANGER);
        }
    }

    private void onEventSelected() {
        int idx = cbEvents.getSelectedIndex();
        if (idx < 0 || idx >= eventList.size()) return;
        Event e = eventList.get(idx);
        updateAvailLabel(e);
        startCountdown(e);
    }

    private void updateAvailLabel(Event e) {
        int avail = e.getAvailableSeats();
        Color c   = avail > 50 ? SUCCESS : (avail > 10 ? WARNING : DANGER);
        lblAvailSeats.setText("💺 Available: " + avail + " / " + e.getTotalSeats());
        lblAvailSeats.setForeground(c);
    }

    // ── Utility ───────────────────────────────────────────────

    private void showStatus(String msg, Color color) {
        lblStatus.setText(msg);
        lblStatus.setForeground(color);
    }

    private void addRow(JPanel panel, String label, JComponent field) {
        panel.add(makeLabel(label, FONT_SMALL, TEXT_SECONDARY));
        panel.add(Box.createVerticalStrut(2));
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(field);
        panel.add(Box.createVerticalStrut(10));
    }

    private String truncate(String s, int max) {
        return (s == null) ? "" : (s.length() > max ? s.substring(0, max - 1) + "…" : s);
    }
}
