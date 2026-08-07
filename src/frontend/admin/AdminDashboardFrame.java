package frontend.admin;

import backend.dao.AuditDAO;
import backend.dao.CandidateDAO;
import backend.dao.ElectionDAO;
import backend.dao.VoteDAO;
import backend.dao.VoterDAO;
import backend.model.Admin;
import backend.model.AuditLog;
import backend.model.Election;
import backend.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * AdminDashboardFrame.java
 * -------------------------
 * Main admin dashboard with:
 *   - Sidebar navigation (Candidates / Voters / Results / Audit Log)
 *   - Election Manager panel (create, select, start, end, reset elections)
 *   - CardLayout content area that swaps panels
 *   - Audit log panel showing all admin actions
 */
public class AdminDashboardFrame extends JFrame {

    private final Admin       admin;
    private final ElectionDAO electionDAO = new ElectionDAO();
    private final AuditDAO    auditDAO    = new AuditDAO();

    // Current selected election
    private Election currentElection = null;

    // UI components
    private JLabel              statusLabel;
    private JLabel              electionNameLabel;
    private JComboBox<Election> electionCombo;
    private JPanel              contentArea;
    private CardLayout          cardLayout;

    // Card keys
    private static final String CARD_CANDIDATES = "CANDIDATES";
    private static final String CARD_VOTERS      = "VOTERS";
    private static final String CARD_RESULTS     = "RESULTS";
    private static final String CARD_AUDITLOG    = "AUDITLOG";

    public AdminDashboardFrame(Admin admin) {
        this.admin = admin;
        setTitle("Admin Dashboard — Online Voting System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(950, 600));

        // Load active or first election
        currentElection = electionDAO.getActiveElection();
        if (currentElection == null) {
            List<Election> all = electionDAO.getAllElections();
            if (!all.isEmpty()) currentElection = all.get(0);
        }

        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        setContentPane(root);
        root.add(buildTopBar(),  BorderLayout.NORTH);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);
    }

    // ── Top Bar ───────────────────────────────────────────────────────────────

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.HEADER_BG);
        bar.setBorder(new EmptyBorder(10, 20, 10, 20));
        bar.setPreferredSize(new Dimension(0, 60));

        JLabel title = UITheme.titleLabel("\uD83D\uDDF3  Online Voting Management System");
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        electionNameLabel = new JLabel(currentElection != null
            ? currentElection.getElectionName() : "No Election");
        electionNameLabel.setFont(UITheme.FONT_SMALL);
        electionNameLabel.setForeground(new Color(187, 222, 251));

        statusLabel = new JLabel(getStatusText());
        statusLabel.setFont(UITheme.FONT_HEADER);
        statusLabel.setForeground(Color.WHITE);

        JButton logoutBtn = UITheme.dangerButton("Logout");
        logoutBtn.addActionListener(e -> logout());

        right.add(electionNameLabel);
        right.add(new JLabel("  |  ") {{ setForeground(Color.WHITE); }});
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
        side.setPreferredSize(new Dimension(210, 0));
        side.setBorder(new EmptyBorder(16, 0, 16, 0));

        // Welcome label
        JLabel welcome = new JLabel("  Welcome, " + admin.getUsername());
        welcome.setFont(UITheme.FONT_SMALL);
        welcome.setForeground(new Color(187, 222, 251));
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(welcome);
        side.add(Box.createVerticalStrut(16));

        // Nav buttons
        side.add(sidebarButton("👤  Candidates",      CARD_CANDIDATES));
        side.add(sidebarButton("📋  Voters",          CARD_VOTERS));
        side.add(sidebarButton("📊  Results",         CARD_RESULTS));
        side.add(sidebarButton("📜  Audit Log",       CARD_AUDITLOG));
        side.add(Box.createVerticalStrut(16));

        // Divider
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(63, 81, 181));
        side.add(sep);
        side.add(Box.createVerticalStrut(12));

        // Election manager section
        side.add(buildElectionManagerPanel());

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

    // ── Election Manager (inside sidebar) ─────────────────────────────────────

    private JPanel buildElectionManagerPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 10, 0, 10));

        JLabel lbl = new JLabel("Election Manager");
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(new Color(187, 222, 251));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(6));

        // Election selector combo
        electionCombo = new JComboBox<>();
        electionCombo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        electionCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        refreshElectionCombo();
        electionCombo.addActionListener(e -> {
            Election sel = (Election) electionCombo.getSelectedItem();
            if (sel != null) {
                currentElection = sel;
                refreshStatus();
                refreshContentPanels();
            }
        });
        p.add(electionCombo);
        p.add(Box.createVerticalStrut(6));

        // Create new election button
        JButton createBtn = UITheme.primaryButton("＋ New Election");
        createBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        createBtn.addActionListener(e -> createNewElection());
        p.add(createBtn);
        p.add(Box.createVerticalStrut(4));

        // Delete election button
        JButton deleteBtn = UITheme.dangerButton("✕ Delete Election");
        deleteBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        deleteBtn.addActionListener(e -> deleteCurrentElection());
        p.add(deleteBtn);
        p.add(Box.createVerticalStrut(10));

        // Election control buttons
        JLabel ctrlLbl = new JLabel("Election Control");
        ctrlLbl.setFont(UITheme.FONT_SMALL);
        ctrlLbl.setForeground(new Color(187, 222, 251));
        ctrlLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(ctrlLbl);
        p.add(Box.createVerticalStrut(6));

        JButton startBtn = UITheme.successButton("▶  Start");
        JButton endBtn   = UITheme.dangerButton("■  End");
        JButton resetBtn = UITheme.accentButton("↺  Reset");

        startBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        endBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        resetBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        startBtn.addActionListener(e -> startElection());
        endBtn.addActionListener(e   -> endElection());
        resetBtn.addActionListener(e -> resetElection());

        p.add(startBtn); p.add(Box.createVerticalStrut(4));
        p.add(endBtn);   p.add(Box.createVerticalStrut(4));
        p.add(resetBtn);

        return p;
    }

    // ── Content Area ──────────────────────────────────────────────────────────

    private JPanel buildContent() {
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UITheme.BG_LIGHT);

        ManageCandidatesPanel candidatesPanel = new ManageCandidatesPanel();
        candidatesPanel.setAdminId(admin.getAdminId());

        contentArea.add(candidatesPanel,      CARD_CANDIDATES);
        contentArea.add(new ManageVotersPanel(admin.getAdminId()), CARD_VOTERS);
        contentArea.add(buildResultsPanel(),  CARD_RESULTS);
        contentArea.add(buildAuditLogPanel(), CARD_AUDITLOG);

        cardLayout.show(contentArea, CARD_CANDIDATES);
        return contentArea;
    }

    // ── Results Panel ─────────────────────────────────────────────────────────

    private JPanel buildResultsPanel() {
        return currentElection != null
            ? new ResultsPanel(currentElection)
            : new ResultsPanel();
    }

    // ── Audit Log Panel ───────────────────────────────────────────────────────

    private JPanel buildAuditLogPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(UITheme.BG_LIGHT);
        p.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Audit Log — Admin Action History");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.PRIMARY);

        JButton refreshBtn = UITheme.primaryButton("Refresh");
        JButton clearBtn   = UITheme.dangerButton("Clear Logs");

        String[] cols = {"#", "Action", "Description", "Performed At"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable logTable = new JTable(model);
        UITheme.styleTable(logTable);
        logTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        logTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        logTable.getColumnModel().getColumn(2).setPreferredWidth(350);
        logTable.getColumnModel().getColumn(3).setPreferredWidth(160);

        // Load logs
        Runnable loadLogs = () -> {
            model.setRowCount(0);
            List<AuditLog> logs = auditDAO.getAllLogs();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");
            int i = 1;
            for (AuditLog log : logs) {
                model.addRow(new Object[]{
                    i++,
                    log.getAction(),
                    log.getDescription(),
                    log.getPerformedAt().format(fmt)
                });
            }
        };
        loadLogs.run();

        refreshBtn.addActionListener(e -> loadLogs.run());
        clearBtn.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this,
                "Clear all audit logs? This cannot be undone.",
                "Confirm", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                auditDAO.clearLogs();
                loadLogs.run();
            }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(refreshBtn);
        btnRow.add(clearBtn);

        header.add(title,  BorderLayout.WEST);
        header.add(btnRow, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(logTable);
        scroll.getViewport().setBackground(UITheme.BG_WHITE);

        p.add(header, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ── Election CRUD ─────────────────────────────────────────────────────────

    private void createNewElection() {
        String name = JOptionPane.showInputDialog(this,
            "Enter a name for the new election:",
            "Create New Election", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) return;

        int id = electionDAO.createElection(name.trim());
        if (id > 0) {
            auditDAO.log(admin.getAdminId(), AuditDAO.CREATE_ELECTION,
                "Created election: " + name.trim());
            refreshElectionCombo();
            // Select the newly created election
            for (int i = 0; i < electionCombo.getItemCount(); i++) {
                if (electionCombo.getItemAt(i).getElectionId() == id) {
                    electionCombo.setSelectedIndex(i);
                    break;
                }
            }
            JOptionPane.showMessageDialog(this,
                "Election \"" + name.trim() + "\" created successfully.",
                "Created", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to create election.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCurrentElection() {
        if (currentElection == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
            "<html>Delete election: <b>" + currentElection.getElectionName() + "</b>?<br>" +
            "All candidates and votes for this election will also be deleted.<br>" +
            "<b>This cannot be undone.</b></html>",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;

        if (electionDAO.deleteElection(currentElection.getElectionId())) {
            auditDAO.log(admin.getAdminId(), AuditDAO.DELETE_ELECTION,
                "Deleted election: " + currentElection.getElectionName());
            refreshElectionCombo();
            List<Election> all = electionDAO.getAllElections();
            currentElection = all.isEmpty() ? null : all.get(0);
            refreshStatus();
            refreshContentPanels();
            JOptionPane.showMessageDialog(this, "Election deleted.", "Done",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ── Election Control ──────────────────────────────────────────────────────

    private void startElection() {
        if (currentElection == null) {
            JOptionPane.showMessageDialog(this, "Please select or create an election first.",
                "No Election", JOptionPane.WARNING_MESSAGE); return;
        }
        if ("ONGOING".equals(currentElection.getStatus())) {
            JOptionPane.showMessageDialog(this, "This election is already ongoing.",
                "Info", JOptionPane.INFORMATION_MESSAGE); return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Start election: " + currentElection.getElectionName() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            electionDAO.setStatus(currentElection.getElectionId(), "ONGOING");
            currentElection = electionDAO.getElectionById(currentElection.getElectionId());
            auditDAO.log(admin.getAdminId(), AuditDAO.START_ELECTION,
                "Started election: " + currentElection.getElectionName());
            refreshStatus();
            refreshElectionCombo();
            JOptionPane.showMessageDialog(this, "Election started! Voters can now login.",
                "Started", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void endElection() {
        if (currentElection == null || !"ONGOING".equals(currentElection.getStatus())) {
            JOptionPane.showMessageDialog(this, "No ongoing election to end.",
                "Info", JOptionPane.INFORMATION_MESSAGE); return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "End election: " + currentElection.getElectionName() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            electionDAO.setStatus(currentElection.getElectionId(), "ENDED");
            currentElection = electionDAO.getElectionById(currentElection.getElectionId());
            auditDAO.log(admin.getAdminId(), AuditDAO.END_ELECTION,
                "Ended election: " + currentElection.getElectionName());
            refreshStatus();
            refreshElectionCombo();
            refreshContentPanels();
            cardLayout.show(contentArea, CARD_RESULTS);
            JOptionPane.showMessageDialog(this, "Election ended. Results are now available.",
                "Ended", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void resetElection() {
        if (currentElection == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
            "<html>Reset election: <b>" + currentElection.getElectionName() + "</b>?<br>" +
            "All votes will be cleared and voter status reset.<br>" +
            "<b>This cannot be undone.</b></html>",
            "Confirm Reset", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;

        int eid = currentElection.getElectionId();
        new VoteDAO().clearVotesByElection(eid);
        new CandidateDAO().resetAllVotes(eid);
        new VoterDAO().resetAllVotes();
        electionDAO.setStatus(eid, "NOT_STARTED");
        currentElection = electionDAO.getElectionById(eid);

        auditDAO.log(admin.getAdminId(), AuditDAO.RESET_ELECTION,
            "Reset election: " + currentElection.getElectionName());
        refreshStatus();
        refreshElectionCombo();
        refreshContentPanels();
        JOptionPane.showMessageDialog(this, "Election reset successfully.",
            "Reset", JOptionPane.INFORMATION_MESSAGE);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void refreshStatus() {
        String status = currentElection != null
            ? currentElection.getStatus().replace("_", " ") : "No Election";
        statusLabel.setText("Status: " + status);
        electionNameLabel.setText(currentElection != null
            ? currentElection.getElectionName() : "No Election");
    }

    private String getStatusText() {
        if (currentElection == null) return "Status: No Election";
        return "Status: " + currentElection.getStatus().replace("_", " ");
    }

    private void refreshElectionCombo() {
        Election prev = (Election) electionCombo.getSelectedItem();
        electionCombo.removeAllItems();
        List<Election> list = electionDAO.getAllElections();
        for (Election e : list) electionCombo.addItem(e);
        // Re-select the previously selected election if still exists
        if (prev != null) {
            for (int i = 0; i < electionCombo.getItemCount(); i++) {
                if (electionCombo.getItemAt(i).getElectionId() == prev.getElectionId()) {
                    electionCombo.setSelectedIndex(i); break;
                }
            }
        }
    }

    private void refreshContentPanels() {
        contentArea.removeAll();
        ManageCandidatesPanel cp = new ManageCandidatesPanel();
        cp.setAdminId(admin.getAdminId());
        contentArea.add(cp, CARD_CANDIDATES);
        contentArea.add(new ManageVotersPanel(admin.getAdminId()), CARD_VOTERS);
        contentArea.add(buildResultsPanel(),  CARD_RESULTS);
        contentArea.add(buildAuditLogPanel(), CARD_AUDITLOG);
        cardLayout.show(contentArea, CARD_CANDIDATES);
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new frontend.HomeFrame().setVisible(true));
        }
    }
}
