package votingsystem.ui.voter;

import votingsystem.dao.CandidateDAO;
import votingsystem.dao.VoteDAO;
import votingsystem.model.Candidate;
import votingsystem.model.Voter;
import votingsystem.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * The ballot screen where a voter selects a candidate and submits their vote.
 */
public class VotingFrame extends JFrame {

    private final Voter         voter;
    private final CandidateDAO  candidateDAO = new CandidateDAO();
    private final VoteDAO       voteDAO      = new VoteDAO();

    private DefaultTableModel tableModel;
    private JTable            table;
    private List<Candidate>   candidates;

    public VotingFrame(Voter voter) {
        this.voter = voter;
        setTitle("Cast Your Vote — " + voter.getFullName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);   // prevent accidental close
        setSize(700, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        setContentPane(root);

        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildBallot(),  BorderLayout.CENTER);
        root.add(buildFooter(),  BorderLayout.SOUTH);
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.ACCENT);
        p.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = UITheme.titleLabel("\uD83D\uDDF3  Official Ballot");
        JLabel sub   = new JLabel("Logged in as: " + voter.getFullName()
                                  + "  (ID: " + voter.getVoterId() + ")");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(178, 235, 242));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        left.add(title);
        left.add(sub);

        p.add(left, BorderLayout.WEST);
        return p;
    }

    // ── Ballot table ──────────────────────────────────────────────────────────

    private JPanel buildBallot() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(UITheme.BG_LIGHT);
        p.setBorder(new EmptyBorder(16, 20, 8, 20));

        JLabel instruction = new JLabel(
            "Select ONE candidate and click  \"Cast Vote\"  to submit your ballot.");
        instruction.setFont(UITheme.FONT_HEADER);
        instruction.setForeground(UITheme.TEXT_PRIMARY);
        instruction.setBorder(new EmptyBorder(0, 0, 8, 0));

        String[] cols = {"#", "Candidate Name", "Party", "Position"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(32);
        table.getColumnModel().getColumn(0).setPreferredWidth(35);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UITheme.BG_WHITE);

        p.add(instruction, BorderLayout.NORTH);
        p.add(scroll,      BorderLayout.CENTER);

        loadCandidates();
        return p;
    }

    // ── Footer ────────────────────────────────────────────────────────────────

    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 12));
        p.setBackground(UITheme.BG_LIGHT);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(224, 224, 224)));

        JButton castBtn   = UITheme.successButton("✔  Cast Vote");
        JButton logoutBtn = UITheme.dangerButton("Logout");

        castBtn.setPreferredSize(new Dimension(160, 40));
        logoutBtn.setPreferredSize(new Dimension(120, 40));

        castBtn.addActionListener(e   -> castVote());
        logoutBtn.addActionListener(e -> logout());

        p.add(castBtn);
        p.add(logoutBtn);
        return p;
    }

    // ── Logic ─────────────────────────────────────────────────────────────────

    private void loadCandidates() {
        tableModel.setRowCount(0);
        candidates = candidateDAO.getAllCandidates();
        int num = 1;
        for (Candidate c : candidates) {
            tableModel.addRow(new Object[]{
                num++,
                c.getCandidateName(),
                c.getParty(),
                c.getPosition()
            });
        }
    }

    private void castVote() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a candidate before casting your vote.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Candidate chosen = candidates.get(selectedRow);

        // Confirmation dialog
        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Confirm your vote:</b><br><br>"
            + "Candidate: <b>" + chosen.getCandidateName() + "</b><br>"
            + "Party:     <b>" + chosen.getParty()         + "</b><br>"
            + "Position:  <b>" + chosen.getPosition()      + "</b><br><br>"
            + "<i>You cannot change your vote after submission.</i></html>",
            "Confirm Vote", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        boolean success = voteDAO.castVote(voter.getVoterId(), chosen.getCandidateId());

        if (success) {
            dispose();
            SwingUtilities.invokeLater(() ->
                new VoteConfirmationFrame(voter, chosen).setVisible(true));
        } else {
            JOptionPane.showMessageDialog(this,
                "Failed to cast vote. You may have already voted, or the election has closed.",
                "Vote Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        int ok = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout without voting?",
            "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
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
        }
    }
}
