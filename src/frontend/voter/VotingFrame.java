package frontend.voter;

import backend.dao.CandidateDAO;
import backend.dao.VoteDAO;
import backend.model.Candidate;
import backend.model.Election;
import backend.model.Voter;
import backend.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * VotingFrame.java
 * ----------------
 * Ballot screen where a voter selects a candidate and casts their vote.
 * Shows candidate photos as thumbnails in the ballot table.
 * Vote is scoped to the active election passed in from VoterLoginFrame.
 */
public class VotingFrame extends JFrame {

    private final Voter        voter;
    private final Election     election;
    private final CandidateDAO candidateDAO = new CandidateDAO();
    private final VoteDAO      voteDAO      = new VoteDAO();

    private DefaultTableModel tableModel;
    private JTable            table;
    private List<Candidate>   candidates;

    public VotingFrame(Voter voter, Election election) {
        this.voter    = voter;
        this.election = election;
        setTitle("Cast Your Vote — " + voter.getFullName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(780, 580);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        setContentPane(root);
        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildBallot(),  BorderLayout.CENTER);
        root.add(buildFooter(),  BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.ACCENT);
        p.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = UITheme.titleLabel("\uD83D\uDDF3  Official Ballot — " + election.getElectionName());
        JLabel sub   = new JLabel("Voter: " + voter.getFullName() + "  (ID: " + voter.getVoterId() + ")");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(178, 235, 242));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        left.add(title);
        left.add(sub);
        p.add(left, BorderLayout.WEST);
        return p;
    }

    private JPanel buildBallot() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(UITheme.BG_LIGHT);
        p.setBorder(new EmptyBorder(16, 20, 8, 20));

        JLabel instruction = new JLabel("Select ONE candidate below and click  \"Cast Vote\".");
        instruction.setFont(UITheme.FONT_HEADER);
        instruction.setForeground(UITheme.TEXT_PRIMARY);
        instruction.setBorder(new EmptyBorder(0, 0, 8, 0));

        // Table columns include Photo
        String[] cols = {"", "#", "Photo", "Candidate Name", "Party", "Position"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return c == 2 ? ImageIcon.class : Object.class;
            }
        };

        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(70);  // taller rows to show photo thumbnails

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(30);
        table.getColumnModel().getColumn(1).setPreferredWidth(35);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);  // photo column
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);
        table.getColumnModel().getColumn(5).setPreferredWidth(140);

        // Center-align the photo column
        table.getColumnModel().getColumn(2).setCellRenderer(new PhotoRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UITheme.BG_WHITE);

        p.add(instruction, BorderLayout.NORTH);
        p.add(scroll,      BorderLayout.CENTER);
        loadCandidates();
        return p;
    }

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

    private void loadCandidates() {
        tableModel.setRowCount(0);
        candidates = candidateDAO.getCandidatesByElection(election.getElectionId());
        int num = 1;
        for (Candidate c : candidates) {
            // Load photo thumbnail (60x60)
            ImageIcon photo = loadThumbnail(c.getPhotoPath(), 60, 60);
            tableModel.addRow(new Object[]{
                "", num++, photo,
                c.getCandidateName(), c.getParty(), c.getPosition()
            });
        }
    }

    /** loadThumbnail() — Load and scale a candidate photo for display in the table */
    private ImageIcon loadThumbnail(String path, int w, int h) {
        if (path == null || path.isEmpty()) return createDefaultIcon(w, h);
        File f = new File(path);
        if (!f.exists()) return createDefaultIcon(w, h);
        try {
            ImageIcon icon = new ImageIcon(path);
            Image scaled  = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            return createDefaultIcon(w, h);
        }
    }

    /** createDefaultIcon() — Placeholder icon when no photo is available */
    private ImageIcon createDefaultIcon(int w, int h) {
        // Create a simple grey placeholder with a person emoji
        JLabel lbl = new JLabel("\uD83D\uDC64", SwingConstants.CENTER);
        lbl.setSize(w, h);
        lbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        lbl.setBackground(new Color(240, 240, 240));
        lbl.setOpaque(true);
        java.awt.image.BufferedImage img =
            new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(new Color(230, 230, 230));
        g2.fillRoundRect(0, 0, w, h, 8, 8);
        g2.setColor(new Color(150, 150, 150));
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        FontMetrics fm = g2.getFontMetrics();
        String txt = "\uD83D\uDC64";
        g2.drawString(txt, (w - fm.stringWidth(txt)) / 2, (h + fm.getAscent()) / 2 - 4);
        g2.dispose();
        return new ImageIcon(img);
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

        // Build confirmation dialog with photo
        ImageIcon photo = loadThumbnail(chosen.getPhotoPath(), 80, 80);
        Object[] confirmMsg = {
            photo,
            "<html><b>Confirm your vote for:</b><br><br>" +
            "<b>" + chosen.getCandidateName() + "</b><br>" +
            "Party: " + chosen.getParty() + "<br>" +
            "Position: " + chosen.getPosition() + "<br><br>" +
            "<i>This action cannot be undone.</i></html>"
        };

        int confirm = JOptionPane.showConfirmDialog(this,
            confirmMsg, "Confirm Vote",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean success = voteDAO.castVote(
            election.getElectionId(), voter.getVoterId(), chosen.getCandidateId());

        if (success) {
            dispose();
            SwingUtilities.invokeLater(() ->
                new VoteConfirmationFrame(voter, chosen, election).setVisible(true));
        } else {
            JOptionPane.showMessageDialog(this,
                "Failed to cast vote. You may have already voted or the election has closed.",
                "Vote Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout without voting?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new frontend.HomeFrame().setVisible(true));
        }
    }

    // ── Inner class: Photo cell renderer ─────────────────────────────────────

    private static class PhotoRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = new JLabel();
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setBackground(isSelected
                ? table.getSelectionBackground() : UITheme.BG_WHITE);
            if (value instanceof ImageIcon) lbl.setIcon((ImageIcon) value);
            return lbl;
        }
    }
}
