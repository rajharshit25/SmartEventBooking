package com.smartevent.ui;

import com.smartevent.dao.EventDAO;
import com.smartevent.model.Event;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import static com.smartevent.ui.UIConstants.*;

/**
 * Panel for managing events: Create / Update / Delete / Search.
 * Contains a JTable and a form panel.
 */
public class EventPanel extends JPanel {

    private final EventDAO eventDAO = new EventDAO();
    private Runnable onChangeCallback; // notifies main window to refresh dashboard

    // ── Table ─────────────────────────────────────────────────
    private DefaultTableModel tableModel;
    private JTable table;

    // ── Form fields ───────────────────────────────────────────
    private JTextField  tfName, tfDate, tfTime, tfVenue, tfDesc, tfSearch;
    private JComboBox<String> cbCategory, cbSearchCat;
    private JSpinner    spSeats;
    private JCheckBox   chkFeatured;
    private JLabel      lblStatus;

    private int selectedEventId = -1;

    private static final String[] CATEGORIES = {
        "Music", "Technology", "Sports", "Entertainment", "Arts", "Business", "Education", "Other"
    };

    public EventPanel(Runnable onChangeCallback) {
        this.onChangeCallback = onChangeCallback;
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        add(buildSearchBar(),   BorderLayout.NORTH);
        add(buildTablePanel(),  BorderLayout.CENTER);
        add(buildFormPanel(),   BorderLayout.EAST);

        loadEvents(null, "All");
    }

    // ── Search bar ────────────────────────────────────────────

    private JPanel buildSearchBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        p.setBackground(BG_DARK);

        p.add(makeLabel("🔍 Search:", FONT_BODY, TEXT_SECONDARY));
        tfSearch = makeField(18);
        tfSearch.setToolTipText("Search by name or venue");
        p.add(tfSearch);

        cbSearchCat = makeCombo(prependAll(CATEGORIES));
        p.add(makeLabel("Category:", FONT_BODY, TEXT_SECONDARY));
        p.add(cbSearchCat);

        JButton btnSearch = makeButton("Search", ACCENT_PURPLE, Color.WHITE);
        btnSearch.addActionListener(e -> doSearch());
        p.add(btnSearch);

        JButton btnReset = makeButton("Reset", BG_CARD2, TEXT_SECONDARY);
        btnReset.addActionListener(e -> { tfSearch.setText(""); cbSearchCat.setSelectedIndex(0); loadEvents(null, "All"); });
        p.add(btnReset);

        return p;
    }

    // ── Table panel ───────────────────────────────────────────

    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_DARK);

        String[] cols = {"ID", "Name", "Date", "Time", "Venue", "Category", "Available", "Total"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (isRowSelected(row)) {
                    c.setBackground(ACCENT_PURPLE.darker());
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(row % 2 == 0 ? BG_CARD : BG_CARD2);
                    // Color-code category column
                    if (col == 5) {
                        String cat = (String) getValueAt(row, 5);
                        c.setForeground(categoryColor(cat));
                    } else {
                        c.setForeground(TEXT_PRIMARY);
                    }
                }
                return c;
            }
        };

        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_BODY);
        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 2));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setBackground(ACCENT_PURPLE);
        header.setForeground(Color.WHITE);
        header.setFont(FONT_HEADER);
        header.setReorderingAllowed(false);

        // Set column widths
        int[] widths = {40, 200, 90, 65, 160, 100, 75, 60};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateFormFromSelection();
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBackground(BG_DARK);
        sp.getViewport().setBackground(BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(ACCENT_PURPLE.darker(), 1));

        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    // ── Form panel ────────────────────────────────────────────

    private JPanel buildFormPanel() {
        JPanel outer = makeCard("Event Form");
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.setPreferredSize(new Dimension(300, 0));

        tfName  = makeField(20); addRow(outer, "Event Name *", tfName);
        tfDate  = makeField(20); tfDate.setText("2026-05-01"); addRow(outer, "Date (YYYY-MM-DD) *", tfDate);
        tfTime  = makeField(20); tfTime.setText("18:00");      addRow(outer, "Time (HH:MM) *", tfTime);
        tfVenue = makeField(20); addRow(outer, "Venue *", tfVenue);

        cbCategory = makeCombo(CATEGORIES); addRow(outer, "Category", cbCategory);

        spSeats = makeSpinner(1, 10000, 100); addRow(outer, "Total Seats *", spSeats);

        tfDesc = makeField(20); addRow(outer, "Description", tfDesc);

        chkFeatured = new JCheckBox("⭐ Featured Event");
        chkFeatured.setBackground(BG_CARD);
        chkFeatured.setForeground(ACCENT_YELLOW);
        chkFeatured.setFont(FONT_BODY);
        outer.add(chkFeatured);
        outer.add(Box.createVerticalStrut(12));

        // Buttons
        JPanel btnRow1 = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow1.setBackground(BG_CARD);
        JButton btnCreate = makeButton("➕ Create", SUCCESS,  Color.WHITE);
        JButton btnUpdate = makeButton("✏️ Update", WARNING, Color.WHITE);
        btnCreate.addActionListener(e -> createEvent());
        btnUpdate.addActionListener(e -> updateEvent());
        btnRow1.add(btnCreate);
        btnRow1.add(btnUpdate);
        outer.add(btnRow1);
        outer.add(Box.createVerticalStrut(8));

        JPanel btnRow2 = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow2.setBackground(BG_CARD);
        JButton btnDelete = makeButton("🗑 Delete", DANGER, Color.WHITE);
        JButton btnClear  = makeButton("🧹 Clear",  BG_CARD2, TEXT_SECONDARY);
        btnDelete.addActionListener(e -> deleteEvent());
        btnClear.addActionListener(e -> clearForm());
        btnRow2.add(btnDelete);
        btnRow2.add(btnClear);
        outer.add(btnRow2);

        outer.add(Box.createVerticalStrut(10));
        lblStatus = makeLabel(" ", FONT_SMALL, SUCCESS);
        lblStatus.setAlignmentX(LEFT_ALIGNMENT);
        outer.add(lblStatus);

        return outer;
    }

    // ── CRUD operations ───────────────────────────────────────

    private void createEvent() {
        try {
            Event e = buildEventFromForm();
            if (e == null) return;
            eventDAO.createEvent(e);
            showStatus("✅ Event created!", SUCCESS);
            clearForm();
            loadEvents(null, "All");
            if (onChangeCallback != null) onChangeCallback.run();
        } catch (SQLException ex) {
            showStatus("❌ DB Error: " + ex.getMessage(), DANGER);
        }
    }

    private void updateEvent() {
        if (selectedEventId < 0) { showStatus("⚠ Select an event to update.", WARNING); return; }
        try {
            Event e = buildEventFromForm();
            if (e == null) return;
            e.setId(selectedEventId);
            eventDAO.updateEvent(e);
            showStatus("✅ Event updated!", SUCCESS);
            loadEvents(null, "All");
            if (onChangeCallback != null) onChangeCallback.run();
        } catch (SQLException ex) {
            showStatus("❌ DB Error: " + ex.getMessage(), DANGER);
        }
    }

    private void deleteEvent() {
        if (selectedEventId < 0) { showStatus("⚠ Select an event to delete.", WARNING); return; }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete this event and all its bookings?", "Confirm Delete",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            eventDAO.deleteEvent(selectedEventId);
            showStatus("🗑 Event deleted.", DANGER);
            clearForm();
            loadEvents(null, "All");
            if (onChangeCallback != null) onChangeCallback.run();
        } catch (SQLException ex) {
            showStatus("❌ DB Error: " + ex.getMessage(), DANGER);
        }
    }

    // ── Load / Search ─────────────────────────────────────────

    private void doSearch() {
        String kw  = tfSearch.getText().trim();
        String cat = (String) cbSearchCat.getSelectedItem();
        loadEvents(kw.isEmpty() ? null : kw, cat);
    }

    public void loadEvents(String keyword, String category) {
        try {
            List<Event> events = (keyword == null && (category == null || category.equals("All")))
                ? eventDAO.getAllEvents()
                : eventDAO.searchEvents(keyword, category);

            tableModel.setRowCount(0);
            for (Event e : events) {
                tableModel.addRow(new Object[]{
                    e.getId(), e.getName(), e.getDate(), e.getTime(),
                    e.getVenue(), e.getCategory(), e.getAvailableSeats(), e.getTotalSeats()
                });
            }
        } catch (SQLException ex) {
            showStatus("❌ Load error: " + ex.getMessage(), DANGER);
        }
    }

    // ── Form helpers ──────────────────────────────────────────

    private Event buildEventFromForm() {
        String name  = tfName.getText().trim();
        String venue = tfVenue.getText().trim();
        if (name.isEmpty() || venue.isEmpty()) {
            showStatus("⚠ Name and Venue are required.", WARNING); return null;
        }
        try {
            LocalDate date   = LocalDate.parse(tfDate.getText().trim());
            LocalTime time   = LocalTime.parse(tfTime.getText().trim());
            int seats        = (int) spSeats.getValue();
            String category  = (String) cbCategory.getSelectedItem();
            String desc      = tfDesc.getText().trim();
            Event e = new Event(name, date, time, venue, category, seats, desc);
            e.setFeatured(chkFeatured.isSelected());
            return e;
        } catch (DateTimeParseException ex) {
            showStatus("⚠ Invalid date/time format.", WARNING); return null;
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedEventId = (int) tableModel.getValueAt(row, 0);
        try {
            Event e = eventDAO.getEventById(selectedEventId);
            if (e == null) return;
            tfName.setText(e.getName());
            tfDate.setText(e.getDate().toString());
            tfTime.setText(e.getTime().toString().substring(0, 5));
            tfVenue.setText(e.getVenue());
            cbCategory.setSelectedItem(e.getCategory());
            spSeats.setValue(e.getTotalSeats());
            tfDesc.setText(e.getDescription() == null ? "" : e.getDescription());
            chkFeatured.setSelected(e.isFeatured());
        } catch (SQLException ex) {
            showStatus("❌ Load error: " + ex.getMessage(), DANGER);
        }
    }

    private void clearForm() {
        selectedEventId = -1;
        tfName.setText(""); tfDate.setText("2026-05-01"); tfTime.setText("18:00");
        tfVenue.setText(""); tfDesc.setText(""); spSeats.setValue(100);
        cbCategory.setSelectedIndex(0); chkFeatured.setSelected(false);
        table.clearSelection();
        lblStatus.setText(" ");
    }

    private void showStatus(String msg, Color color) {
        lblStatus.setText(msg);
        lblStatus.setForeground(color);
    }

    // ── Layout helper ─────────────────────────────────────────

    private void addRow(JPanel panel, String label, JComponent field) {
        panel.add(makeLabel(label, FONT_SMALL, TEXT_SECONDARY));
        panel.add(Box.createVerticalStrut(2));
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(field);
        panel.add(Box.createVerticalStrut(8));
    }

    private String[] prependAll(String[] arr) {
        String[] res = new String[arr.length + 1];
        res[0] = "All";
        System.arraycopy(arr, 0, res, 1, arr.length);
        return res;
    }
}
