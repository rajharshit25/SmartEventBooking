package com.smartevent.ui;

import com.smartevent.db.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import static com.smartevent.ui.UIConstants.*;

/**
 * Application entry point and main JFrame.
 *
 * Layout:
 *   NORTH  → top header bar with dark-mode toggle
 *   CENTER → JTabbedPane (Dashboard | Events | Book Tickets | Participants)
 *   SOUTH  → status bar
 */
public class MainFrame extends JFrame {

    private DashboardPanel    dashboardPanel;
    private EventPanel        eventPanel;
    private BookingPanel      bookingPanel;
    private ParticipantPanel  participantPanel;
    private JTabbedPane       tabbedPane;
    private JLabel            lblStatusBar;
    private boolean           darkMode = true;

    public MainFrame() {
        super("🎟  Smart Event & Ticket Booking System");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                DatabaseConnection.closeConnection();
                dispose();
                System.exit(0);
            }
        });

        buildUI();
        setVisible(true);
        setStatusBar("Application started. Database connected ✅");
    }

    // ── Build UI ──────────────────────────────────────────────

    private void buildUI() {
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        add(buildHeaderBar(), BorderLayout.NORTH);
        add(buildTabs(),      BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    // ── Header ────────────────────────────────────────────────

    private JPanel buildHeaderBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(25, 25, 50));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_PURPLE));
        bar.setPreferredSize(new Dimension(0, 52));

        JLabel logo = makeLabel("  🎟  Smart Event & Ticket Booking System",
                                new Font("Segoe UI", Font.BOLD, 20), TEXT_PRIMARY);
        bar.add(logo, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        right.setBackground(new Color(25, 25, 50));

        JButton btnDarkMode = makeButton("🌙 Dark", BG_CARD2, ACCENT_YELLOW);
        btnDarkMode.addActionListener(e -> {
            darkMode = !darkMode;
            btnDarkMode.setText(darkMode ? "🌙 Dark" : "☀ Light");
            applyTheme();
        });
        right.add(btnDarkMode);

        JButton btnRefresh = makeButton("🔄 Refresh All", BG_CARD2, ACCENT_CYAN);
        btnRefresh.addActionListener(e -> refreshAll());
        right.add(btnRefresh);

        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Tabs ──────────────────────────────────────────────────

    private JTabbedPane buildTabs() {
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setBackground(BG_DARK);
        tabbedPane.setForeground(TEXT_PRIMARY);
        tabbedPane.setFont(FONT_HEADER);

        UIManager.put("TabbedPane.selected",             BG_CARD);
        UIManager.put("TabbedPane.background",           BG_DARK);
        UIManager.put("TabbedPane.foreground",           TEXT_PRIMARY);
        UIManager.put("TabbedPane.contentAreaColor",     BG_DARK);
        UIManager.put("TabbedPane.tabAreaBackground",    BG_DARK);

        dashboardPanel   = new DashboardPanel();
        eventPanel       = new EventPanel(this::refreshAll);
        bookingPanel     = new BookingPanel(this::refreshAll);
        participantPanel = new ParticipantPanel(this::refreshAll);

        tabbedPane.addTab("📊 Dashboard",    dashboardPanel);
        tabbedPane.addTab("📅 Events",       eventPanel);
        tabbedPane.addTab("🎟 Book Tickets", bookingPanel);
        tabbedPane.addTab("👤 Participants", participantPanel);

        tabbedPane.setBackgroundAt(0, BG_CARD);
        tabbedPane.setBackgroundAt(1, BG_CARD);
        tabbedPane.setBackgroundAt(2, BG_CARD);
        tabbedPane.setBackgroundAt(3, BG_CARD);

        // Reload combos when switching to booking tab
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 2) bookingPanel.loadCombos();
        });

        return tabbedPane;
    }

    // ── Status bar ────────────────────────────────────────────

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(20, 20, 40));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ACCENT_PURPLE.darker()));
        bar.setPreferredSize(new Dimension(0, 28));

        lblStatusBar = makeLabel("  Ready.", FONT_SMALL, TEXT_SECONDARY);
        bar.add(lblStatusBar, BorderLayout.WEST);

        JLabel version = makeLabel("Smart Event Booking v1.0  ", FONT_SMALL, TEXT_SECONDARY);
        bar.add(version, BorderLayout.EAST);

        return bar;
    }

    // ── Refresh / Theme ───────────────────────────────────────

    private void refreshAll() {
        SwingUtilities.invokeLater(() -> {
            dashboardPanel.refresh();
            eventPanel.loadEvents(null, "All");
            bookingPanel.loadBookings();
            participantPanel.loadUsers();
            setStatusBar("Data refreshed ✅");
        });
    }

    /** Basic dark/light mode toggle. */
    private void applyTheme() {
        Color bg   = darkMode ? BG_DARK : new Color(230, 230, 240);
        Color text = darkMode ? TEXT_PRIMARY : new Color(30, 30, 50);
        getContentPane().setBackground(bg);
        // For a full theme switch you would recursively set all component colours.
        // This is a simplified toggle.
        repaint();
        setStatusBar("Switched to " + (darkMode ? "dark" : "light") + " mode.");
    }

    private void setStatusBar(String msg) {
        if (lblStatusBar != null) lblStatusBar.setText("  " + msg);
    }

    // ── Main ──────────────────────────────────────────────────

    public static void main(String[] args) {
        // Set system look and feel as base, then override with custom colors
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("L&F error: " + e.getMessage());
        }

        // Global defaults
        UIManager.put("Panel.background",            BG_DARK);
        UIManager.put("OptionPane.background",       BG_CARD);
        UIManager.put("OptionPane.messageForeground",TEXT_PRIMARY);
        UIManager.put("Button.background",           BG_CARD2);
        UIManager.put("Button.foreground",           TEXT_PRIMARY);
        UIManager.put("Label.foreground",            TEXT_PRIMARY);
        UIManager.put("TextField.background",        BG_CARD2);
        UIManager.put("TextField.foreground",        TEXT_PRIMARY);
        UIManager.put("ComboBox.background",         BG_CARD2);
        UIManager.put("ComboBox.foreground",         TEXT_PRIMARY);
        UIManager.put("ScrollPane.background",       BG_DARK);
        UIManager.put("Viewport.background",         BG_DARK);
        UIManager.put("Table.background",            BG_CARD);
        UIManager.put("Table.foreground",            TEXT_PRIMARY);
        UIManager.put("TableHeader.background",      ACCENT_PURPLE);
        UIManager.put("TableHeader.foreground",      Color.WHITE);
        UIManager.put("TabbedPane.background",       BG_DARK);
        UIManager.put("TabbedPane.foreground",       TEXT_PRIMARY);
        UIManager.put("CheckBox.background",         BG_CARD);
        UIManager.put("CheckBox.foreground",         TEXT_PRIMARY);
        UIManager.put("Spinner.background",          BG_CARD2);
        UIManager.put("Spinner.foreground",          TEXT_PRIMARY);

        SwingUtilities.invokeLater(MainFrame::new);
    }
}
