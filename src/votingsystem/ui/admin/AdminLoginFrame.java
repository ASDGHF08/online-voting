package votingsystem.ui.admin;

import votingsystem.dao.AdminDAO;
import votingsystem.model.Admin;
import votingsystem.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Login screen for the Administrator.
 */
public class AdminLoginFrame extends JFrame {

    private final JTextField     usernameField;
    private final JPasswordField passwordField;
    private final AdminDAO       adminDAO = new AdminDAO();

    public AdminLoginFrame() {
        setTitle("Admin Login — Online Voting System");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setSize(420, 420);
        setLocationRelativeTo(null);

        // ── Root panel ────────────────────────────────────────────────────────
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);
        setContentPane(root);

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.HEADER_BG);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel icon  = new JLabel("\uD83D\uDEE1", SwingConstants.CENTER);  // shield emoji
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        icon.setForeground(Color.WHITE);

        JLabel title = UITheme.titleLabel("Administrator Login");
        title.setHorizontalAlignment(SwingConstants.CENTER);

        header.add(icon,  BorderLayout.NORTH);
        header.add(title, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // ── Form ──────────────────────────────────────────────────────────────
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_LIGHT);
        form.setBorder(new EmptyBorder(30, 40, 10, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.insets  = new Insets(8, 4, 8, 4);
        gbc.weightx = 1.0;

        usernameField = UITheme.styledField(20);
        passwordField = UITheme.styledPasswordField(20);

        addRow(form, gbc, 0, "Username:", usernameField);
        addRow(form, gbc, 1, "Password:", passwordField);

        root.add(form, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 16));
        btnPanel.setBackground(UITheme.BG_LIGHT);

        JButton loginBtn  = UITheme.primaryButton("Login");
        JButton cancelBtn = UITheme.dangerButton("Cancel");

        btnPanel.add(loginBtn);
        btnPanel.add(cancelBtn);
        root.add(btnPanel, BorderLayout.SOUTH);

        // ── Actions ───────────────────────────────────────────────────────────
        loginBtn.addActionListener(e -> attemptLogin());
        cancelBtn.addActionListener(e -> dispose());

        // Allow Enter key to submit
        getRootPane().setDefaultButton(loginBtn);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc,
                        int row, String labelText, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(UITheme.fieldLabel(labelText), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter both username and password.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Admin admin = adminDAO.login(username, password);
        if (admin != null) {
            dispose();
            SwingUtilities.invokeLater(() -> new AdminDashboardFrame(admin).setVisible(true));
        } else {
            JOptionPane.showMessageDialog(this,
                "Invalid username or password.",
                "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }
}
