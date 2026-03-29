package com.smartevent.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Centralized UI constants and factory methods for consistent styling.
 */
public class UIConstants {

    // ── Palette ───────────────────────────────────────────────

    public static final Color BG_DARK        = new Color(18,  18,  35);
    public static final Color BG_CARD        = new Color(30,  30,  55);
    public static final Color BG_CARD2       = new Color(40,  40,  70);
    public static final Color ACCENT_PURPLE  = new Color(130,  80, 255);
    public static final Color ACCENT_PINK    = new Color(255,  70, 140);
    public static final Color ACCENT_CYAN    = new Color(0,   200, 210);
    public static final Color ACCENT_YELLOW  = new Color(255, 200,  50);
    public static final Color TEXT_PRIMARY   = new Color(240, 240, 255);
    public static final Color TEXT_SECONDARY = new Color(160, 160, 200);
    public static final Color SUCCESS        = new Color(50,  210, 130);
    public static final Color DANGER         = new Color(255,  80,  80);
    public static final Color WARNING        = new Color(255, 165,  50);

    // ── Category Colors ───────────────────────────────────────

    public static final Map<String, Color> CATEGORY_COLORS = new HashMap<>();
    static {
        CATEGORY_COLORS.put("Music",         new Color(70,  130, 255));
        CATEGORY_COLORS.put("Technology",    new Color(50,  210, 130));
        CATEGORY_COLORS.put("Sports",        new Color(255, 165,  50));
        CATEGORY_COLORS.put("Entertainment", new Color(255,  70, 140));
        CATEGORY_COLORS.put("Arts",          new Color(200, 100, 255));
        CATEGORY_COLORS.put("Business",      new Color(0,   200, 210));
        CATEGORY_COLORS.put("Education",     new Color(255, 200,  50));
        CATEGORY_COLORS.put("Other",         new Color(160, 160, 200));
    }

    public static Color categoryColor(String cat) {
        return CATEGORY_COLORS.getOrDefault(cat, TEXT_SECONDARY);
    }

    // ── Fonts ─────────────────────────────────────────────────

    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO   = new Font("Consolas",  Font.BOLD,  13);

    // ── Button Factory ────────────────────────────────────────

    public static JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(bg.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bg.brighter());
                } else {
                    g2.setColor(bg);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(fg);
        btn.setFont(FONT_HEADER);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        return btn;
    }

    // ── Label Factory ─────────────────────────────────────────

    public static JLabel makeLabel(String text, Font font, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(font);
        lbl.setForeground(color);
        return lbl;
    }

    // ── Field Factory ─────────────────────────────────────────

    public static JTextField makeField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setBackground(BG_CARD2);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(TEXT_PRIMARY);
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ACCENT_PURPLE, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    // ── ComboBox Factory ──────────────────────────────────────

    public static JComboBox<String> makeCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG_CARD2);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(FONT_BODY);
        ((JLabel) cb.getRenderer()).setHorizontalAlignment(JLabel.LEFT);
        return cb;
    }

    // ── Card Panel ────────────────────────────────────────────

    public static JPanel makeCard(String title) {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ACCENT_PURPLE.darker(), 1, true),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        if (title != null && !title.isEmpty()) {
            p.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(ACCENT_PURPLE, 1, true),
                " " + title + " ",
                TitledBorder.LEFT, TitledBorder.TOP,
                FONT_HEADER, ACCENT_CYAN
            ));
        }
        return p;
    }

    // ── Separator ─────────────────────────────────────────────

    public static JSeparator makeSep() {
        JSeparator sep = new JSeparator();
        sep.setForeground(ACCENT_PURPLE.darker());
        sep.setBackground(BG_DARK);
        return sep;
    }

    // ── Spinner Factory ───────────────────────────────────────

    public static JSpinner makeSpinner(int min, int max, int val) {
        JSpinner sp = new JSpinner(new SpinnerNumberModel(val, min, max, 1));
        sp.setBackground(BG_CARD2);
        sp.setForeground(TEXT_PRIMARY);
        sp.setFont(FONT_BODY);
        JComponent editor = sp.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setBackground(BG_CARD2);
            tf.setForeground(TEXT_PRIMARY);
            tf.setFont(FONT_BODY);
        }
        return sp;
    }
}
