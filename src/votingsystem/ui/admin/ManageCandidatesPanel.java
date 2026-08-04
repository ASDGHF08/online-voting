package votingsystem.ui.admin;

import votingsystem.dao.CandidateDAO;
import votingsystem.model.Candidate;
import votingsystem.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Admin panel for adding, editing and deleting candidates.
 */
public class ManageCandidatesPanel extends JPanel {

    private final CandidateDAO candidateDAO = new CandidateDAO();

    // Form fields
    private JTextField nameField;
    private JTextField partyField;
    private JTextField positionField;

    // Table
    private DefaultTableModel tableModel;
    private JTable            table;

    // State
    private int selectedCandidateId = -1;

    public ManageCandidatesPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(buildHeader(),      BorderLayout.NORTH);
        add(buildFormPanel(),   BorderLayout.WEST);
        add(buildTablePanel(),  BorderLayout.CENTER);
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel lbl = new JLabel("Candidate Management");
        lbl.setFont(UITheme.FONT_TITLE);
        lbl.setForeground(UITheme.PRIMARY);
        p.add(lbl, BorderLayout.WEST);
        return p;
    }

    // ── Form ──────────────────────────────────────────────────────────────────

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UITheme.BG_WHITE);
        outer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224)),
            new EmptyBorder(16, 16, 16, 16)
        ));
        outer.setPreferredSize(new Dimension(260, 0));

        JLabel title = new JLabel("Candidate Details");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 12, 0));

        JPanel fields = new JPanel(new GridLayout(0, 1, 4, 8));
        fields.setOpaque(false);

        nameField     = UITheme.styledField(18);
        partyField    = UITheme.styledField(18);
        positionField = UITheme.styledField(18);

        fields.add(UITheme.fieldLabel("Full Name:"));
        fields.add(nameField);
        fields.add(UITheme.fieldLabel("Party:"));
        fields.add(partyField);
        fields.add(UITheme.fieldLabel("Position:"));
        fields.add(positionField);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(new EmptyBorder(14, 0, 0, 0));

        JButton saveBtn   = UITheme.primaryButton("Save");
        JButton clearBtn  = UITheme.accentButton("Clear");

        saveBtn.addActionListener(e  -> saveCandidate());
        clearBtn.addActionListener(e -> clearForm());

        btnRow.add(saveBtn);
        btnRow.add(clearBtn);

        JPanel inner = new JPanel(new BorderLayout(0, 6));
        inner.setOpaque(false);
        inner.add(title,  BorderLayout.NORTH);
        inner.add(fields, BorderLayout.CENTER);
        inner.add(btnRow, BorderLayout.SOUTH);

        outer.add(inner, BorderLayout.NORTH);
        return outer;
    }

    // ── Table ─────────────────────────────────────────────────────────────────

    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);

        // Action buttons above table
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setOpaque(false);

        JButton editBtn   = UITheme.accentButton("Edit Selected");
        JButton deleteBtn = UITheme.dangerButton("Delete Selected");
        JButton refreshBtn = UITheme.primaryButton("Refresh");

        editBtn.addActionListener(e   -> loadSelectedIntoForm());
        deleteBtn.addActionListener(e -> deleteSelected());
        refreshBtn.addActionListener(e -> refreshTable());

        actions.add(editBtn);
        actions.add(deleteBtn);
        actions.add(refreshBtn);

        // Table
        String[] cols = {"ID", "Name", "Party", "Position", "Votes"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UITheme.BG_WHITE);

        p.add(actions, BorderLayout.NORTH);
        p.add(scroll,  BorderLayout.CENTER);

        refreshTable();
        return p;
    }

    // ── Logic ─────────────────────────────────────────────────────────────────

    private void saveCandidate() {
        String name     = nameField.getText().trim();
        String party    = partyField.getText().trim();
        String position = positionField.getText().trim();

        if (name.isEmpty() || party.isEmpty() || position.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Candidate c = new Candidate(selectedCandidateId, name, party, position, 0);

        if (selectedCandidateId == -1) {
            int id = candidateDAO.addCandidate(c);
            if (id > 0) {
                JOptionPane.showMessageDialog(this, "Candidate added successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add candidate.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            if (candidateDAO.updateCandidate(c)) {
                JOptionPane.showMessageDialog(this, "Candidate updated.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update candidate.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        clearForm();
        refreshTable();
    }

    private void loadSelectedIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a candidate first.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        selectedCandidateId = (int) tableModel.getValueAt(row, 0);
        nameField.setText((String) tableModel.getValueAt(row, 1));
        partyField.setText((String) tableModel.getValueAt(row, 2));
        positionField.setText((String) tableModel.getValueAt(row, 3));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a candidate first.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id   = (int) tableModel.getValueAt(row, 0);
        String n = (String) tableModel.getValueAt(row, 1);

        int ok = JOptionPane.showConfirmDialog(this,
            "Delete candidate: " + n + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            if (candidateDAO.deleteCandidate(id)) {
                refreshTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete candidate.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        selectedCandidateId = -1;
        nameField.setText("");
        partyField.setText("");
        positionField.setText("");
        table.clearSelection();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Candidate> list = candidateDAO.getAllCandidates();
        for (Candidate c : list) {
            tableModel.addRow(new Object[]{
                c.getCandidateId(),
                c.getCandidateName(),
                c.getParty(),
                c.getPosition(),
                c.getVotes()
            });
        }
    }
}
