package votingsystem.ui.admin;

import votingsystem.dao.VoterDAO;
import votingsystem.model.Voter;
import votingsystem.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Admin panel for registering, editing and deleting voters.
 */
public class ManageVotersPanel extends JPanel {

    private final VoterDAO voterDAO = new VoterDAO();

    // Form fields
    private JTextField     fullNameField;
    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JTextField     emailField;

    // Table
    private DefaultTableModel tableModel;
    private JTable            table;

    // State
    private int selectedVoterId = -1;

    public ManageVotersPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(buildHeader(),     BorderLayout.NORTH);
        add(buildFormPanel(),  BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel lbl = new JLabel("Voter Management");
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
        outer.setPreferredSize(new Dimension(280, 0));

        JLabel title = new JLabel("Voter Details");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 12, 0));

        JPanel fields = new JPanel(new GridLayout(0, 1, 4, 8));
        fields.setOpaque(false);

        fullNameField = UITheme.styledField(18);
        usernameField = UITheme.styledField(18);
        passwordField = UITheme.styledPasswordField(18);
        emailField    = UITheme.styledField(18);

        fields.add(UITheme.fieldLabel("Full Name:"));
        fields.add(fullNameField);
        fields.add(UITheme.fieldLabel("Username:"));
        fields.add(usernameField);
        fields.add(UITheme.fieldLabel("Password:"));
        fields.add(passwordField);
        fields.add(UITheme.fieldLabel("Email:"));
        fields.add(emailField);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(new EmptyBorder(14, 0, 0, 0));

        JButton saveBtn  = UITheme.primaryButton("Save");
        JButton clearBtn = UITheme.accentButton("Clear");

        saveBtn.addActionListener(e  -> saveVoter());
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

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setOpaque(false);

        JButton editBtn    = UITheme.accentButton("Edit Selected");
        JButton deleteBtn  = UITheme.dangerButton("Delete Selected");
        JButton refreshBtn = UITheme.primaryButton("Refresh");

        editBtn.addActionListener(e   -> loadSelectedIntoForm());
        deleteBtn.addActionListener(e -> deleteSelected());
        refreshBtn.addActionListener(e -> refreshTable());

        actions.add(editBtn);
        actions.add(deleteBtn);
        actions.add(refreshBtn);

        String[] cols = {"ID", "Full Name", "Username", "Email", "Voted?"};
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

    private void saveVoter() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String email    = emailField.getText().trim();

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Full Name, Username and Password are required.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Voter v = new Voter(selectedVoterId, fullName, username, password, email, false);

        if (selectedVoterId == -1) {
            int id = voterDAO.addVoter(v);
            if (id > 0) {
                JOptionPane.showMessageDialog(this, "Voter registered successfully. Voter ID: " + id,
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Failed to register voter. Username may already exist.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            if (voterDAO.updateVoter(v)) {
                JOptionPane.showMessageDialog(this, "Voter updated.", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update voter.",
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
            JOptionPane.showMessageDialog(this, "Select a voter first.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        selectedVoterId = (int) tableModel.getValueAt(row, 0);
        fullNameField.setText((String) tableModel.getValueAt(row, 1));
        usernameField.setText((String) tableModel.getValueAt(row, 2));
        emailField.setText((String) tableModel.getValueAt(row, 3));
        passwordField.setText("");   // don't pre-fill password
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a voter first.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int    id   = (int)    tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        int ok = JOptionPane.showConfirmDialog(this,
            "Delete voter: " + name + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            if (voterDAO.deleteVoter(id)) {
                refreshTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete voter.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        selectedVoterId = -1;
        fullNameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        emailField.setText("");
        table.clearSelection();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Voter> list = voterDAO.getAllVoters();
        for (Voter v : list) {
            tableModel.addRow(new Object[]{
                v.getVoterId(),
                v.getFullName(),
                v.getUsername(),
                v.getEmail() != null ? v.getEmail() : "",
                v.isHasVoted() ? "Yes" : "No"
            });
        }
    }
}
