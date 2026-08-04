package votingsystem.ui.admin;

import votingsystem.dao.CandidateDAO;
import votingsystem.dao.ElectionStatusDAO;
import votingsystem.model.Candidate;
import votingsystem.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Displays ranked election results with vote counts and percentages.
 * Also shows the winner (or a tie message when applicable).
 */
public class ResultsPanel extends JPanel {

    private final CandidateDAO    candidateDAO = new CandidateDAO();
    private final ElectionStatusDAO statusDAO  = new ElectionStatusDAO();

    private DefaultTableModel tableModel;
    private JLabel            winnerLabel;
    private JLabel            totalLabel;
    private JLabel            statusInfoLabel;

    public ResultsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);
        add(buildSummary(), BorderLayout.SOUTH);

        loadResults();
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JLabel title = new JLabel("Election Results");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.PRIMARY);

        statusInfoLabel = new JLabel("Status: " + statusDAO.getStatus().replace("_", " "));
        statusInfoLabel.setFont(UITheme.FONT_HEADER);
        statusInfoLabel.setForeground(UITheme.TEXT_SECONDARY);

        JButton refreshBtn = UITheme.primaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadResults());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(statusInfoLabel);
        right.add(refreshBtn);

        p.add(title, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ── Table ─────────────────────────────────────────────────────────────────

    private JScrollPane buildTable() {
        String[] cols = {"Rank", "Candidate", "Party", "Position", "Votes", "Percentage", "Bar"};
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
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(150);

        // Custom renderer for the bar column
        table.getColumnModel().getColumn(6).setCellRenderer(new BarRenderer());

        // Highlight rank 1 row
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row == 0 ? new Color(255, 253, 231) : UITheme.BG_WHITE);
                    c.setForeground(UITheme.TEXT_PRIMARY);
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UITheme.BG_WHITE);
        return scroll;
    }

    // ── Summary strip ─────────────────────────────────────────────────────────

    private JPanel buildSummary() {
        JPanel p = new JPanel(new GridLayout(1, 2, 20, 0));
        p.setBackground(UITheme.BG_WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224)),
            new EmptyBorder(12, 16, 12, 16)
        ));
        p.setPreferredSize(new Dimension(0, 80));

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

    // ── Data loading ──────────────────────────────────────────────────────────

    private void loadResults() {
        tableModel.setRowCount(0);
        statusInfoLabel.setText("Status: " + statusDAO.getStatus().replace("_", " "));

        List<Candidate> ranked = candidateDAO.getCandidatesRanked();
        int total = candidateDAO.getTotalVotes();
        totalLabel.setText("Total Votes Cast: " + total);

        if (ranked.isEmpty()) {
            winnerLabel.setText("No candidates found.");
            return;
        }

        int rank = 1;
        for (Candidate c : ranked) {
            double pct = total > 0 ? (c.getVotes() * 100.0 / total) : 0;
            tableModel.addRow(new Object[]{
                rank++,
                c.getCandidateName(),
                c.getParty(),
                c.getPosition(),
                c.getVotes(),
                String.format("%.1f%%", pct),
                pct   // raw double for bar renderer
            });
        }

        // Determine winner / tie
        int topVotes = ranked.get(0).getVotes();
        if (topVotes == 0) {
            winnerLabel.setText("No votes cast yet.");
            winnerLabel.setForeground(UITheme.TEXT_SECONDARY);
            return;
        }
        long tieCount = ranked.stream().filter(c -> c.getVotes() == topVotes).count();
        if (tieCount > 1) {
            winnerLabel.setText("Result: TIE (" + tieCount + " candidates with " + topVotes + " votes)");
            winnerLabel.setForeground(new Color(245, 124, 0));
        } else {
            winnerLabel.setText("Winner: " + ranked.get(0).getCandidateName()
                + "  (" + ranked.get(0).getParty() + ")  —  " + topVotes + " votes");
            winnerLabel.setForeground(UITheme.SUCCESS);
        }
    }

    // ── Inner: bar chart cell renderer ────────────────────────────────────────

    private static class BarRenderer extends DefaultTableCellRenderer {
        private double pct = 0;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            pct = value instanceof Number ? ((Number) value).doubleValue() : 0;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(232, 245, 233));
            g2.fillRect(0, 0, getWidth(), getHeight());

            int barWidth = (int) (getWidth() * pct / 100.0);
            if (barWidth > 0) {
                g2.setColor(UITheme.SUCCESS);
                g2.fillRoundRect(2, 4, barWidth - 4, getHeight() - 8, 6, 6);
            }
        }
    }
}
