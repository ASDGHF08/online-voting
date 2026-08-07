package backend.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Centralised colour palette and factory helpers used by all UI screens.
 */
public class UITheme {

    // ── Palette ───────────────────────────────────────────────────────────────
    public static final Color PRIMARY        = new Color(25,  118, 210);
    public static final Color PRIMARY_DARK   = new Color(13,   71, 161);
    public static final Color ACCENT         = new Color(0,  150, 136);
    public static final Color DANGER         = new Color(211,  47,  47);
    public static final Color SUCCESS        = new Color(46,  125,  50);
    public static final Color BG_LIGHT       = new Color(245, 245, 245);
    public static final Color BG_WHITE       = Color.WHITE;
    public static final Color TEXT_PRIMARY   = new Color(33,  33,  33);
    public static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    public static final Color HEADER_BG      = new Color(21,  101, 192);
    public static final Color TABLE_HEADER   = new Color(187, 222, 251);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD,  14);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD,  13);

    // ── Factory helpers ───────────────────────────────────────────────────────

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 36));
        return btn;
    }

    public static JButton dangerButton(String text)  { JButton b = primaryButton(text); b.setBackground(DANGER);  return b; }
    public static JButton successButton(String text) { JButton b = primaryButton(text); b.setBackground(SUCCESS); return b; }
    public static JButton accentButton(String text)  { JButton b = primaryButton(text); b.setBackground(ACCENT);  return b; }

    public static JLabel titleLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE);
        l.setForeground(Color.WHITE);
        return l;
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_HEADER);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    public static JTextField styledField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 189, 189)),
            new EmptyBorder(4, 6, 4, 6)));
        return tf;
    }

    public static JPasswordField styledPasswordField(int cols) {
        JPasswordField pf = new JPasswordField(cols);
        pf.setFont(FONT_BODY);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 189, 189)),
            new EmptyBorder(4, 6, 4, 6)));
        return pf;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(26);
        table.setSelectionBackground(new Color(187, 222, 251));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(224, 224, 224));
        table.getTableHeader().setFont(FONT_HEADER);
        table.getTableHeader().setBackground(TABLE_HEADER);
        table.getTableHeader().setForeground(TEXT_PRIMARY);
        table.getTableHeader().setReorderingAllowed(false);
    }

    private UITheme() {}
}
