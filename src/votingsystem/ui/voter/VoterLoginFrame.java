package votingsystem.ui.voter;

import votingsystem.dao.ElectionStatusDAO;
import votingsystem.dao.VoterDAO;
import votingsystem.model.Voter;
import votingsystem.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Login screen for registered voters.
 */
public class VoterLoginFrame extends JFrame {

    private final JTextField     usernameField;
    private final JPasswordField passwordField;

    private final VoterDAO          voterDAO  = new VoterDAO();
    private final ElectionStatusDAO statusDAO = new ElectionStatusDAO();

    public VoterLoginFrame() {
        setTitle("Voter Login — Online Voting System");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setSize(420, 440);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);
        setContentPane(root);

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.ACCENT);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel icon = new JLabel("\uD83D\uDDF3", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        icon.setForeground(Color.WHITE);

        JLabel title = new JLabel("Voter Login", SwingConstants.CENTER);
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Online Voting Management System", SwingConstants.CENTER);
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(178, 235, 242));

        JPanel headerText = new JPanel(new GridLayout(2, 1, 0, 4));
        headerText.setOpaque(false);
        headerText.add(title);
        headerText.add(sub);

        header.add(icon,       BorderLayout.NORTH);
        header.add(headerText, BorderLayout.CENTER);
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

        gbc.gridx = 0; gbc.gridy = 0; form.add(UITheme.fieldLabel("Voter Username:"), gbc);
        gbc.gridx = 1;                form.add(usernameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(UITheme.fieldLabel("Password:"), gbc);
        gbc.gridx = 1;                form.add(passwordField, gbc);

        root.add(form, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 16));
        btnPanel.setBackground(UITheme.BG_LIGHT);

        JButton loginBtn  = UITheme.accentButton("Login");
        JButton cancelBtn = UITheme.dangerButton("Cancel");

        loginBtn.addActionListener(e  -> attemptLogin());
        cancelBtn.addActionListener(e -> dispose());

        btnPanel.add(loginBtn);
        btnPanel.add(cancelBtn);
        root.add(btnPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginBtn);
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter your username and password.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check election is open
        String electionStatus = statusDAO.getStatus();
        if (!ElectionStatusDAO.ONGOING.equals(electionStatus)) {
            String msg = ElectionStatusDAO.NOT_STARTED.equals(electionStatus)
                ? "The election has not started yet. Please wait for the administrator to open voting."
                : "The election has ended. Voting is closed.";
            JOptionPane.showMessageDialog(this, msg, "Voting Closed",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Voter voter = voterDAO.login(username, password);
        if (voter == null) {
            JOptionPane.showMessageDialog(this,
                "Invalid username or password.",
                "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }

        if (voter.isHasVoted()) {
            JOptionPane.showMessageDialog(this,
                "You have already cast your vote.\nEach voter may only vote once.",
                "Already Voted", JOptionPane.WARNING_MESSAGE);
            return;
        }

        dispose();
        SwingUtilities.invokeLater(() -> new VotingFrame(voter).setVisible(true));
    }
}
