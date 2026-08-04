package votingsystem.ui.admin;

import votingsystem.dao.ElectionStatusDAO;
import votingsystem.model.Admin;
import votingsystem.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Main admin dashboard with a sidebar for navigation and a content area
 * that swaps panels (Candidates / Voters / Results / Election Control).
 */
public class AdminDashboardFrame extends JFrame {

    private final Admin              admin;
    private final ElectionStatusDAO  statusDAO = new ElectionStatusDAO();

    private JLabel  statusLabel;
    private JPanel  contentArea;
    private CardLayout cardLayout;

    // Panel keys
    private static final String CARD_CANDIDATES = "CANDIDATES";
    private static final String CARD_VOTERS      = "VOTERS";
    private static final String CARD_RESULTS     = "RESULTS";

    public AdminDashboardFrame(Admin admin) {
        this.admin = admin;
        setTitle("Admin Dashboard — Online Voting System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 580));

        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        setContentPane(root);

        root.add(buildTopBar(),  BorderLayout.NORTH);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);
    }

    // ── Top bar ───────────────────────────────────────────────────────────────

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.HEADER_BG);
        bar.setBorder(new EmptyBorder(10, 20, 10, 20));
        bar.setPreferredSize(new Dimension(0, 60));

        JLabel title = UITheme.titleLabel("\uD83D\uDDF3  Online Voting Management System");
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        statusLabel = new JLabel(getStatusText());
        statusLabel.setFont(UITheme.FONT_HEADER);
        statusLabel.setForeground(Color.WHITE);

        JButton logoutBtn = UITheme.dangerButton("Logout");
        logoutBtn.addActionListener(e -> logout());

        right.add(statusLabel);
        right.add(logoutBtn);
        bar.add(right, BorderLayout.EAST);

        return bar;
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(UITheme.PRIMARY_DARK);
        side.setPreferredSize(new Dimension(200, 0));
        side.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel welcome = new JLabel("  Welcome, " + admin.getUsername());
        welcome.setFont(UITheme.FONT_SMALL);
        welcome.setForeground(new Color(187, 222, 251));
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(welcome);
        side.add(Box.createVerticalStrut(20));

        side.add(sidebarButton("👤  Manage Candidates", CARD_CANDIDATES));
        side.add(sidebarButton("📋  Manage Voters",     CARD_VOTERS));
        side.add(sidebarButton("📊  Election Results",  CARD_RESULTS));
        side.add(Box.createVerticalStrut(20));
        side.add(buildElectionControlPanel());

        return side;
    }

    private JButton sidebarButton(String text, String card) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(Color.WHITE);
        btn.setBackground(UITheme.PRIMARY_DARK);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setBorder(new EmptyBorder(8, 16, 8, 8));
        btn.addActionListener(e -> cardLayout.show(contentArea, card));
        return btn;
    }

    private JPanel buildElectionControlPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel lbl = new JLabel("Election Control");
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(new Color(187, 222, 251));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(6));

        JButton startBtn = UITheme.successButton("▶  Start Election");
        JButton endBtn   = UITheme.dangerButton("■  End Election");
        JButton resetBtn = UITheme.accentButton("↺  Reset Election");

        startBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        endBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        resetBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        startBtn.addActionListener(e -> startElection());
        endBtn.addActionListener(e   -> endElection());
        resetBtn.addActionListener(e -> resetElection());

        p.add(startBtn);
        p.add(Box.createVerticalStrut(6));
        p.add(endBtn);
        p.add(Box.createVerticalStrut(6));
        p.add(resetBtn);

        return p;
    }

    // ── Content area ──────────────────────────────────────────────────────────

    private JPanel buildContent() {
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UITheme.BG_LIGHT);

        contentArea.add(new ManageCandidatesPanel(), CARD_CANDIDATES);
        contentArea.add(new ManageVotersPanel(),     CARD_VOTERS);
        contentArea.add(new ResultsPanel(),          CARD_RESULTS);

        cardLayout.show(contentArea, CARD_CANDIDATES);
        return contentArea;
    }

    // ── Election control ──────────────────────────────────────────────────────

    private void startElection() {
        if (statusDAO.isOngoing()) {
            JOptionPane.showMessageDialog(this,
                "Election is already ongoing.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "Start the election? Voters will be able to cast votes.",
            "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            statusDAO.setStatus(ElectionStatusDAO.ONGOING);
            refreshStatus();
            JOptionPane.showMessageDialog(this, "Election has started!", "Success",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void endElection() {
        if (!statusDAO.isOngoing()) {
            JOptionPane.showMessageDialog(this,
                "No election is currently ongoing.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "End the election? Voting will be closed.",
            "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            statusDAO.setStatus(ElectionStatusDAO.ENDED);
            refreshStatus();
            // Reload results panel
            contentArea.remove(contentArea.getComponentCount() - 1);
            contentArea.add(new ResultsPanel(), CARD_RESULTS);
            cardLayout.show(contentArea, CARD_RESULTS);
            JOptionPane.showMessageDialog(this, "Election has ended. Results are now available.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void resetElection() {
        int ok = JOptionPane.showConfirmDialog(this,
            "Reset election?\nThis will clear ALL votes and reset voter records.\nThis action cannot be undone.",
            "Confirm Reset", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;

        votingsystem.dao.VoteDAO      voteDAO  = new votingsystem.dao.VoteDAO();
        votingsystem.dao.CandidateDAO candDAO  = new votingsystem.dao.CandidateDAO();
        votingsystem.dao.VoterDAO     voterDAO = new votingsystem.dao.VoterDAO();

        voteDAO.clearAllVotes();
        candDAO.resetAllVotes();
        voterDAO.resetAllVotes();
        statusDAO.setStatus(ElectionStatusDAO.NOT_STARTED);
        refreshStatus();

        // Refresh all panels
        contentArea.removeAll();
        contentArea.add(new ManageCandidatesPanel(), CARD_CANDIDATES);
        contentArea.add(new ManageVotersPanel(),     CARD_VOTERS);
        contentArea.add(new ResultsPanel(),          CARD_RESULTS);
        cardLayout.show(contentArea, CARD_CANDIDATES);

        JOptionPane.showMessageDialog(this, "Election data has been reset.",
            "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void refreshStatus() {
        statusLabel.setText(getStatusText());
    }

    private String getStatusText() {
        return "Status: " + statusDAO.getStatus().replace("_", " ");
    }

    private void logout() {
        int ok = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            dispose();
            // Return to home
            SwingUtilities.invokeLater(() -> {
                try {
                    Class<?> homeClass = Class.forName("votingsystem.ui.HomeFrame");
                    JFrame home = (JFrame) homeClass.getDeclaredConstructor().newInstance();
                    home.setVisible(true);
                } catch (Exception ex) {
                    System.exit(0);
                }
            });
        }
    }
}
