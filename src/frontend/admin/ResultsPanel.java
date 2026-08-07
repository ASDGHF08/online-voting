package frontend.admin;

import backend.dao.CandidateDAO;
import backend.dao.ElectionDAO;
import backend.model.Candidate;
import backend.model.Election;
import backend.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * ResultsPanel.java
 * ------------------
 * Displays ranked results for a specific election.
 * Shows vote counts, percentages, inline bar chart, winner or tie.
 */
public class ResultsPanel extends JPanel {

    private final CandidateDAO  candidateDAO = new CandidateDAO();
    private final ElectionDAO   electionDAO  = new ElectionDAO();

    private Election          election;
    private DefaultTableModel tableModel;
    private JLabel            winnerLabel, totalLabel, statusInfoLabel;
    private JComboBox<Election> electionSelector;

    /** Constructor with a pre-selected election */
    public ResultsPanel(Election election) {
        this.election = election;
        init();
    }

    /** Default constructor — loads first available election */
    public ResultsPanel() {
        List<Election> all = electionDAO.getAllElections();
        this.election = all.isEmpty() ? null : all.get(0);
        init();
    }

    private void init() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(16, 16, 16, 16));
        add(buildHeader(),  BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);
        add(buildSummary(), BorderLayout.SOUTH);
        loadResults();
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JLabel title = new JLabel("Election Results");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.PRIMARY);

        // Election selector in results panel
        electionSelector = new JComboBox<>();
        electionSelector.setFont(UITheme.FONT_BODY);
        electionSelector.setPreferredSize(new Dimension(240, 30));
        loadElectionSelector();
        electionSelector.addActionListener(e -> {
            Election sel = (Election) electionSelector.getSelectedItem();
            if (sel != null) { election = sel; loadResults(); }
        });

        statusInfoLabel = new JLabel(election != null
            ? election.getStatus().replace("_", " ") : "—");
        statusInfoLabel.setFont(UITheme.FONT_HEADER);
        statusInfoLabel.setForeground(UITheme.TEXT_SECONDARY);

        JButton refreshBtn = UITheme.primaryButton("Refresh");
        refreshBtn.addActionListener(e -> { loadElectionSelector(); loadResults(); });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(new JLabel("Election:") {{ setFont(UITheme.FONT_HEADER); }});
        right.add(electionSelector);
        right.add(statusInfoLabel);
        right.add(refreshBtn);

        p.add(title, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JScrollPane buildTable() {
        String[] cols = {"Rank", "Candidate", "Party", "Position", "Votes", "%", "Bar"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return c == 4 ? Integer.class : String.class;
            }
        };
        JTable table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);
        table.getColumnModel().getColumn(5).setPreferredWidth(60);
        table.getColumnModel().getColumn(6).setPreferredWidth(160);
        table.getColumnModel().getColumn(6).setCellRenderer(new BarRenderer());

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(
                    t, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row == 0
                        ? new Color(255, 253, 231) : UITheme.BG_WHITE);
                    c.setForeground(UITheme.TEXT_PRIMARY);
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UITheme.BG_WHITE);
        return scroll;
    }

    private JPanel buildSummary() {
        JPanel p = new JPanel(new GridLayout(1, 2, 20, 0));
        p.setBackground(UITheme.BG_WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224)),
            new EmptyBorder(12, 16, 12, 16)));
        p.setPreferredSize(new Dimension(0, 70));

        winnerLabel = new JLabel("Winner: —");
        winnerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        winnerLabel.setForeground(UITheme.SUCCESS);

        totalLabel = new JLabel("Total Votes: 0");
        totalLabel.setFont(UITheme.FONT_HEADER);
        totalLabel.setForeground(UITheme.TEXT_SECONDARY);

        p.add(winnerLabel);
        p.add(totalLabel);
        return p;
    }

    private void loadElectionSelector() {
        Election current = (Election) electionSelector.getSelectedItem();
        electionSelector.removeAllItems();
        for (Election e : electionDAO.getAllElections()) electionSelector.addItem(e);
        if (election != null) {
            for (int i = 0; i < electionSelector.getItemCount(); i++) {
                if (electionSelector.getItemAt(i).getElectionId() == election.getElectionId()) {
                    electionSelector.setSelectedIndex(i); break;
                }
            }
        }
    }

    private void loadResults() {
        tableModel.setRowCount(0);
        if (election == null) {
            winnerLabel.setText("No election selected.");
            totalLabel.setText("Total Votes: 0");
            return;
        }

        statusInfoLabel.setText(election.getStatus().replace("_", " "));
        List<Candidate> ranked = candidateDAO.getCandidatesRanked(election.getElectionId());
        int total = candidateDAO.getTotalVotes(election.getElectionId());
        totalLabel.setText("Total Votes Cast: " + total);

        if (ranked.isEmpty()) {
            winnerLabel.setText("No candidates found.");
            return;
        }

        int rank = 1;
        for (Candidate c : ranked) {
            double pct = total > 0 ? (c.getVotes() * 100.0 / total) : 0;
            tableModel.addRow(new Object[]{
                rank++, c.getCandidateName(), c.getParty(), c.getPosition(),
                c.getVotes(), String.format("%.1f%%", pct), pct
            });
        }

        int topVotes = ranked.get(0).getVotes();
        if (topVotes == 0) {
            winnerLabel.setText("No votes cast yet.");
            winnerLabel.setForeground(UITheme.TEXT_SECONDARY);
            return;
        }
        long ties = ranked.stream().filter(c -> c.getVotes() == topVotes).count();
        if (ties > 1) {
            winnerLabel.setText("TIE — " + ties + " candidates with " + topVotes + " votes");
            winnerLabel.setForeground(new Color(245, 124, 0));
        } else {
            winnerLabel.setText("Winner: " + ranked.get(0).getCandidateName()
                + "  (" + ranked.get(0).getParty() + ")  —  " + topVotes + " votes");
            winnerLabel.setForeground(UITheme.SUCCESS);
        }
    }

    // ── Bar chart renderer ────────────────────────────────────────────────────

    private static class BarRenderer extends DefaultTableCellRenderer {
        private double pct = 0;
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            pct = value instanceof Number ? ((Number) value).doubleValue() : 0;
            return this;
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(232, 245, 233));
            g2.fillRect(0, 0, getWidth(), getHeight());
            int bw = (int)(getWidth() * pct / 100.0);
            if (bw > 0) {
                g2.setColor(UITheme.SUCCESS);
                g2.fillRoundRect(2, 4, bw - 4, getHeight() - 8, 6, 6);
            }
        }
    }
}
