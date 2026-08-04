package votingsystem.ui.voter;

import votingsystem.model.Candidate;
import votingsystem.model.Voter;
import votingsystem.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Confirmation screen shown after a voter successfully casts their vote.
 */
public class VoteConfirmationFrame extends JFrame {

    public VoteConfirmationFrame(Voter voter, Candidate candidate) {
        setTitle("Vote Confirmation");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(480, 420);
        setLocationRelativeTo(null);

        buildUI(voter, candidate);
    }

    private void buildUI(Voter voter, Candidate candidate) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_WHITE);
        setContentPane(root);

        // ── Top green banner ──────────────────────────────────────────────────
        JPanel banner = new JPanel(new GridLayout(3, 1, 0, 6));
        banner.setBackground(UITheme.SUCCESS);
        banner.setBorder(new EmptyBorder(24, 30, 24, 30));

        JLabel checkIcon = new JLabel("✔", SwingConstants.CENTER);
        checkIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        checkIcon.setForeground(Color.WHITE);

        JLabel mainMsg = new JLabel("Your Vote Has Been Cast!", SwingConstants.CENTER);
        mainMsg.setFont(new Font("Segoe UI", Font.BOLD, 20));
        mainMsg.setForeground(Color.WHITE);

        JLabel subMsg = new JLabel("Thank you for participating in this election.",
            SwingConstants.CENTER);
        subMsg.setFont(UITheme.FONT_BODY);
        subMsg.setForeground(new Color(200, 230, 201));

        banner.add(checkIcon);
        banner.add(mainMsg);
        banner.add(subMsg);
        root.add(banner, BorderLayout.NORTH);

        // ── Details card ──────────────────────────────────────────────────────
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.BG_WHITE);
        card.setBorder(new EmptyBorder(20, 40, 10, 40));

        GridBagConstraints left  = new GridBagConstraints();
        left.anchor  = GridBagConstraints.WEST;
        left.insets  = new Insets(5, 0, 5, 16);

        GridBagConstraints right = new GridBagConstraints();
        right.anchor  = GridBagConstraints.WEST;
        right.fill    = GridBagConstraints.HORIZONTAL;
        right.weightx = 1.0;
        right.insets  = new Insets(5, 0, 5, 0);

        String timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm:ss"));

        String[][] rows = {
            {"Voter:",      voter.getFullName() + "  (ID: " + voter.getVoterId() + ")"},
            {"Voted for:",  candidate.getCandidateName()},
            {"Party:",      candidate.getParty()},
            {"Position:",   candidate.getPosition()},
            {"Time:",       timestamp}
        };

        for (int i = 0; i < rows.length; i++) {
            left.gridx  = 0; left.gridy  = i;
            right.gridx = 1; right.gridy = i;

            JLabel lbl = new JLabel(rows[i][0]);
            lbl.setFont(UITheme.FONT_HEADER);
            lbl.setForeground(UITheme.TEXT_SECONDARY);

            JLabel val = new JLabel(rows[i][1]);
            val.setFont(UITheme.FONT_BODY);
            val.setForeground(UITheme.TEXT_PRIMARY);

            card.add(lbl, left);
            card.add(val, right);
        }

        root.add(card, BorderLayout.CENTER);

        // ── Footer ────────────────────────────────────────────────────────────
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 14));
        footer.setBackground(UITheme.BG_WHITE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0,
            new Color(224, 224, 224)));

        JButton exitBtn = UITheme.primaryButton("Exit to Home");
        exitBtn.setPreferredSize(new Dimension(160, 38));
        exitBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> {
                try {
                    Class<?> homeClass = Class.forName("votingsystem.ui.HomeFrame");
                    JFrame home = (JFrame) homeClass.getDeclaredConstructor().newInstance();
                    home.setVisible(true);
                } catch (Exception ex) {
                    System.exit(0);
                }
            });
        });

        footer.add(exitBtn);
        root.add(footer, BorderLayout.SOUTH);
    }
}
