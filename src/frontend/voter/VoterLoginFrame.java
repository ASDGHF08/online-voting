package frontend.voter;

import backend.dao.ElectionDAO;
import backend.dao.VoterDAO;
import backend.model.Election;
import backend.model.Voter;
import backend.util.OtpUtil;
import backend.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * VoterLoginFrame.java
 * ---------------------
 * Login screen for registered voters.
 *
 * Login flow:
 *   1. Voter enters username + password
 *   2. System checks election is ONGOING
 *   3. System verifies credentials
 *   4. If voter has an email → OTP is generated and emailed
 *   5. Voter enters the OTP in a dialog
 *   6. OTP verified → VotingFrame opens
 *
 * If no email is on file, OTP step is skipped (backwards compatible).
 */
public class VoterLoginFrame extends JFrame {

    private final JTextField     usernameField;
    private final JPasswordField passwordField;

    private final VoterDAO    voterDAO    = new VoterDAO();
    private final ElectionDAO electionDAO = new ElectionDAO();

    public VoterLoginFrame() {
        setTitle("Voter Login — Online Voting System");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setSize(420, 480);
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

        JLabel otpNote = new JLabel("An OTP will be sent to your registered email", SwingConstants.CENTER);
        otpNote.setFont(UITheme.FONT_SMALL);
        otpNote.setForeground(new Color(200, 245, 245));

        JPanel headerText = new JPanel(new GridLayout(3, 1, 0, 3));
        headerText.setOpaque(false);
        headerText.add(title);
        headerText.add(sub);
        headerText.add(otpNote);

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

    /**
     * attemptLogin() — Full login flow with OTP verification
     * --------------------------------------------------------
     * Step 1: Validate input fields are not empty
     * Step 2: Check election is currently ONGOING
     * Step 3: Verify voter credentials in database
     * Step 4: Check voter hasn't already voted
     * Step 5: If voter has email → send OTP and verify
     * Step 6: Open VotingFrame with active election
     */
    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Step 1: Input validation
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter your username and password.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Step 2: Check election status
        Election activeElection = electionDAO.getActiveElection();
        if (activeElection == null) {
            JOptionPane.showMessageDialog(this,
                "No election is currently ongoing.\nPlease wait for the administrator to start the election.",
                "Voting Closed", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Step 3: Verify voter credentials
        Voter voter = voterDAO.login(username, password);
        if (voter == null) {
            JOptionPane.showMessageDialog(this,
                "Invalid username or password.",
                "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }

        // Step 4: Check if voter already voted in this election
        if (voter.isHasVoted()) {
            JOptionPane.showMessageDialog(this,
                "You have already cast your vote.\nEach voter may only vote once per election.",
                "Already Voted", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Step 5: OTP verification (only if voter has an email on file)
        if (voter.getEmail() != null && !voter.getEmail().trim().isEmpty()) {
            boolean otpVerified = handleOtpVerification(voter);
            if (!otpVerified) return; // OTP failed — stop login
        } else {
            // No email on file — skip OTP and warn admin to add email
            int proceed = JOptionPane.showConfirmDialog(this,
                "No email on file for this voter.\nOTP verification will be skipped.\nProceed to vote?",
                "No Email", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (proceed != JOptionPane.YES_OPTION) return;
        }

        // Step 6: All checks passed — open the ballot screen
        dispose();
        final Election election = activeElection;
        SwingUtilities.invokeLater(() -> new VotingFrame(voter, election).setVisible(true));
    }

    /**
     * handleOtpVerification() — Send OTP and show verification dialog
     * -----------------------------------------------------------------
     * Sends the OTP email, then shows a dialog for the voter to enter the code.
     * Gives the voter 3 attempts before locking them out.
     *
     * @param voter  the authenticated voter
     * @return       true if OTP verified successfully, false otherwise
     */
    private boolean handleOtpVerification(Voter voter) {

        // Show sending message
        JOptionPane.showMessageDialog(this,
            "<html>An OTP code is being sent to:<br><b>" + voter.getEmail() + "</b><br><br>" +
            "Please check your email. The code expires in <b>5 minutes</b>.</html>",
            "Sending OTP...", JOptionPane.INFORMATION_MESSAGE);

        // Send OTP in background thread to avoid freezing the UI
        final boolean[] sendSuccess = {false};
        try {
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            String result = OtpUtil.generateAndSend(voter.getVoterId(), voter.getEmail());
            sendSuccess[0] = (result != null);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }

        if (!sendSuccess[0]) {
            int skip = JOptionPane.showConfirmDialog(this,
                "<html>Failed to send OTP email.<br>Check your internet connection or email config.<br><br>" +
                "Proceed without OTP verification?</html>",
                "Email Error", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            return skip == JOptionPane.YES_OPTION;
        }

        // Give voter 3 attempts to enter the correct OTP
        for (int attempt = 1; attempt <= 3; attempt++) {
            String entered = JOptionPane.showInputDialog(this,
                "<html><b>Enter the 6-digit OTP</b> sent to:<br>" + voter.getEmail() +
                "<br><br><small>Attempt " + attempt + " of 3 &nbsp;|&nbsp; Code expires in 5 minutes</small></html>",
                "OTP Verification", JOptionPane.PLAIN_MESSAGE);

            // Voter cancelled the dialog
            if (entered == null) {
                JOptionPane.showMessageDialog(this, "OTP verification cancelled.",
                    "Cancelled", JOptionPane.WARNING_MESSAGE);
                return false;
            }

            entered = entered.trim();

            // Verify the entered code
            if (OtpUtil.verifyOtp(voter.getVoterId(), entered)) {
                JOptionPane.showMessageDialog(this,
                    "OTP verified successfully!", "Verified",
                    JOptionPane.INFORMATION_MESSAGE);
                return true; // OTP correct
            } else {
                int remaining = 3 - attempt;
                if (remaining > 0) {
                    JOptionPane.showMessageDialog(this,
                        "Incorrect or expired OTP.\n" + remaining + " attempt(s) remaining.",
                        "Invalid OTP", JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        // All 3 attempts exhausted
        JOptionPane.showMessageDialog(this,
            "Too many incorrect OTP attempts.\nPlease try logging in again.",
            "Verification Failed", JOptionPane.ERROR_MESSAGE);
        return false;
    }
}
