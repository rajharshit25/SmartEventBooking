package com.smartevent.ui;

import com.smartevent.dao.UserDAO;
import com.smartevent.model.User;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

import static com.smartevent.ui.UIConstants.*;

/**
 * Panel for registering participants and viewing the user list.
 */
public class ParticipantPanel extends JPanel {

    private final UserDAO userDAO = new UserDAO();
    private Runnable onChangeCallback;

    private DefaultTableModel tableModel;
    private JTextField tfName, tfEmail, tfPhone;
    private JLabel lblStatus;

    public ParticipantPanel(Runnable onChangeCallback) {
        this.onChangeCallback = onChangeCallback;
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        add(buildFormPanel(),  BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);

        loadUsers();
    }

    // ── Form ─────────────────────────────────────────────────

    private JPanel buildFormPanel() {
        JPanel outer = makeCard("Register Participant 👤");
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.setPreferredSize(new Dimension(280, 0));

        tfName  = makeField(20); addRow(outer, "Full Name *",    tfName);
        tfEmail = makeField(20); addRow(outer, "Email *",        tfEmail);
        tfPhone = makeField(20); addRow(outer, "Phone",          tfPhone);

        outer.add(Box.createVerticalStrut(12));

        JButton btnRegister = makeButton("✅ Register", SUCCESS, Color.WHITE);
        btnRegister.setAlignmentX(LEFT_ALIGNMENT);
        btnRegister.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnRegister.addActionListener(e -> registerUser());
        outer.add(btnRegister);

        outer.add(Box.createVerticalStrut(8));

        JButton btnClear = makeButton("🧹 Clear", BG_CARD2, TEXT_SECONDARY);
        btnClear.setAlignmentX(LEFT_ALIGNMENT);
        btnClear.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnClear.addActionListener(e -> clearForm());
        outer.add(btnClear);

        outer.add(Box.createVerticalStrut(10));

        lblStatus = makeLabel(" ", FONT_SMALL, SUCCESS);
        lblStatus.setAlignmentX(LEFT_ALIGNMENT);
        outer.add(lblStatus);

        return outer;
    }

    // ── Table ─────────────────────────────────────────────────

    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(BG_DARK);

        p.add(makeLabel("👥 Registered Participants", FONT_HEADER, TEXT_PRIMARY), BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Email", "Phone"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(row % 2 == 0 ? BG_CARD : BG_CARD2);
                c.setForeground(col == 1 ? ACCENT_CYAN : TEXT_PRIMARY);
                if (isRowSelected(row)) c.setBackground(ACCENT_PURPLE.darker());
                return c;
            }
        };

        table.setBackground(BG_CARD); table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_BODY); table.setRowHeight(26);
        table.setShowGrid(false); table.setIntercellSpacing(new Dimension(0, 2));

        JTableHeader header = table.getTableHeader();
        header.setBackground(ACCENT_CYAN.darker()); header.setForeground(Color.WHITE); header.setFont(FONT_HEADER);

        int[] widths = {50, 180, 220, 130};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(ACCENT_CYAN.darker(), 1));
        p.add(sp, BorderLayout.CENTER);

        return p;
    }

    // ── Register ──────────────────────────────────────────────

    private void registerUser() {
        String name  = tfName.getText().trim();
        String email = tfEmail.getText().trim();
        String phone = tfPhone.getText().trim();

        if (name.isEmpty() || email.isEmpty()) {
            showStatus("⚠ Name and Email are required.", WARNING); return;
        }
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            showStatus("⚠ Invalid email format.", WARNING); return;
        }

        try {
            User user = new User(name, email, phone.isEmpty() ? null : phone);
            boolean ok = userDAO.registerUser(user);
            if (ok) {
                showStatus("✅ Registered: " + name, SUCCESS);
                clearForm();
                loadUsers();
                if (onChangeCallback != null) onChangeCallback.run();
            } else {
                showStatus("❌ Registration failed.", DANGER);
            }
        } catch (SQLException ex) {
            if (ex.getMessage().contains("Duplicate")) {
                showStatus("⚠ Email already registered.", WARNING);
            } else {
                showStatus("❌ DB Error: " + ex.getMessage(), DANGER);
            }
        }
    }

    public void loadUsers() {
        try {
            List<User> users = userDAO.getAllUsers();
            tableModel.setRowCount(0);
            for (User u : users) {
                tableModel.addRow(new Object[]{
                    u.getId(), u.getName(), u.getEmail(),
                    u.getPhone() == null ? "—" : u.getPhone()
                });
            }
        } catch (SQLException ex) {
            showStatus("❌ Load error: " + ex.getMessage(), DANGER);
        }
    }

    private void clearForm() {
        tfName.setText(""); tfEmail.setText(""); tfPhone.setText("");
        lblStatus.setText(" ");
    }

    private void showStatus(String msg, Color color) {
        lblStatus.setText(msg); lblStatus.setForeground(color);
    }

    private void addRow(JPanel panel, String label, JComponent field) {
        panel.add(makeLabel(label, FONT_SMALL, TEXT_SECONDARY));
        panel.add(Box.createVerticalStrut(2));
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(field);
        panel.add(Box.createVerticalStrut(10));
    }
}
