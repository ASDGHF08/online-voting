package votingsystem.ui;

import votingsystem.ui.admin.AdminLoginFrame;
import votingsystem.ui.voter.VoterLoginFrame;
import votingsystem.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Landing screen — user chooses to log in as Admin or as Voter.
 */
public class HomeFrame extends JFrame {

    public HomeFrame() {
        setTitle("Online Voting Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(520, 560);
        setLocationRelativeTo(null);

        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);
        setContentPane(root);

        root.add(buildBanner(), BorderLayout.NORTH);
        root.add(buildCards(),  BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);
    }

    // ── Top banner ────────────────────────────────────────────────────────────

    private JPanel buildBanner() {
        JPanel p = new JPanel(new GridLayout(4, 1, 0, 4));
        p.setBackground(UITheme.HEADER_BG);
        p.setBorder(new EmptyBorder(28, 30, 24, 30));

        JLabel flagIcon = new JLabel("\uD83C\uDFF3\uFE0F", SwingConstants.CENTER);
        flagIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 44));
        flagIcon.setForeground(Color.WHITE);

        JLabel title = new JLabel("Online Voting Management System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Secure  •  Fast  •  Transparent", SwingConstants.CENTER);
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(new Color(187, 222, 251));

        JLabel prompt = new JLabel("Please select your role to continue", SwingConstants.CENTER);
        prompt.setFont(UITheme.FONT_SMALL);
        prompt.setForeground(new Color(144, 202, 249));

        p.add(flagIcon);
        p.add(title);
        p.add(sub);
        p.add(prompt);
        return p;
    }

    // ── Role cards ────────────────────────────────────────────────────────────

    private JPanel buildCards() {
        JPanel p = new JPanel(new GridLayout(1, 2, 20, 0));
        p.setBackground(UITheme.BG_LIGHT);
        p.setBorder(new EmptyBorder(30, 40, 20, 40));

        p.add(buildRoleCard(
            "\uD83D\uDEE1",          // shield
            "Administrator",
            "Manage candidates,\nvoters and elections",
            UITheme.PRIMARY,
            e -> openAdminLogin()
        ));

        p.add(buildRoleCard(
            "\uD83D\uDDF3",          // ballot box
            "Voter",
            "Cast your vote\nsecurely",
            UITheme.ACCENT,
            e -> openVoterLogin()
        ));

        return p;
    }

    private JPanel buildRoleCard(String emoji, String roleTitle,
                                  String description, Color color,
                                  java.awt.event.ActionListener action) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(UITheme.BG_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224), 1, true),
            new EmptyBorder(24, 16, 24, 16)
        ));

        // Icon
        JLabel iconLbl = new JLabel(emoji, SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));

        // Title
        JLabel titleLbl = new JLabel(roleTitle, SwingConstants.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLbl.setForeground(color);

        // Description
        JLabel descLbl = new JLabel(
            "<html><center>" + description.replace("\n", "<br>") + "</center></html>",
            SwingConstants.CENTER);
        descLbl.setFont(UITheme.FONT_SMALL);
        descLbl.setForeground(UITheme.TEXT_SECONDARY);

        // Login button
        JButton btn = new JButton("Login as " + roleTitle);
        btn.setFont(UITheme.FONT_BUTTON);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 38));
        btn.addActionListener(action);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        textPanel.setOpaque(false);
        textPanel.add(titleLbl);
        textPanel.add(descLbl);

        card.add(iconLbl,   BorderLayout.NORTH);
        card.add(textPanel, BorderLayout.CENTER);
        card.add(btn,       BorderLayout.SOUTH);

        return card;
    }

    // ── Footer ────────────────────────────────────────────────────────────────

    private JPanel buildFooter() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_LIGHT);
        p.setBorder(new EmptyBorder(0, 40, 20, 40));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(224, 224, 224));

        JLabel copy = new JLabel(
            "\u00A9 2024 Online Voting Management System  |  Java + MySQL",
            SwingConstants.CENTER);
        copy.setFont(UITheme.FONT_SMALL);
        copy.setForeground(UITheme.TEXT_SECONDARY);
        copy.setBorder(new EmptyBorder(8, 0, 0, 0));

        JButton exitBtn = UITheme.dangerButton("Exit");
        exitBtn.setPreferredSize(new Dimension(90, 32));
        exitBtn.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit?", "Exit",
                JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) System.exit(0);
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(copy, BorderLayout.CENTER);
        bottom.add(exitBtn, BorderLayout.EAST);

        p.add(sep,    BorderLayout.NORTH);
        p.add(bottom, BorderLayout.CENTER);
        return p;
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void openAdminLogin() {
        new AdminLoginFrame().setVisible(true);
    }

    private void openVoterLogin() {
        new VoterLoginFrame().setVisible(true);
    }
}
