package frontend.admin;

import backend.dao.AuditDAO;
import backend.dao.CandidateDAO;
import backend.dao.ElectionDAO;
import backend.model.Candidate;
import backend.model.Election;
import backend.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;

/**
 * ManageCandidatesPanel.java
 * ---------------------------
 * Admin panel for adding, editing and deleting candidates.
 * Features:
 *   - Election selector (JComboBox) — candidates are scoped per election
 *   - Photo upload via JFileChooser — copies photo to photos/ folder
 *   - Photo preview thumbnail in the form
 *   - Audit logging for every add/update/delete action
 */
public class ManageCandidatesPanel extends JPanel {

    private final CandidateDAO candidateDAO = new CandidateDAO();
    private final ElectionDAO  electionDAO  = new ElectionDAO();
    private final AuditDAO     auditDAO     = new AuditDAO();

    // Form fields
    private JTextField     nameField, partyField, positionField;
    private JLabel         photoPreviewLabel;
    private JLabel         photoPathLabel;
    private String         selectedPhotoPath = null;

    // Election selector
    private JComboBox<Election> electionCombo;

    // Table
    private DefaultTableModel tableModel;
    private JTable            table;

    // State
    private int selectedCandidateId = -1;
    private int currentAdminId      = 1;  // default admin ID

    // Photos storage folder
    private static final String PHOTOS_DIR = "photos/candidates/";

    public ManageCandidatesPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        // Ensure photos directory exists
        new File(PHOTOS_DIR).mkdirs();

        add(buildHeader(),     BorderLayout.NORTH);
        add(buildFormPanel(),  BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);
    }

    public void setAdminId(int adminId) { this.currentAdminId = adminId; }

    // ── Header ────────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JLabel lbl = new JLabel("Candidate Management");
        lbl.setFont(UITheme.FONT_TITLE);
        lbl.setForeground(UITheme.PRIMARY);

        // Election selector
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(new JLabel("Election:"));

        electionCombo = new JComboBox<>();
        electionCombo.setFont(UITheme.FONT_BODY);
        electionCombo.setPreferredSize(new Dimension(250, 32));
        loadElections();
        electionCombo.addActionListener(e -> refreshTable());

        right.add(electionCombo);
        p.add(lbl,   BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ── Form Panel ────────────────────────────────────────────────────────────

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UITheme.BG_WHITE);
        outer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224)),
            new EmptyBorder(16, 16, 16, 16)));
        outer.setPreferredSize(new Dimension(280, 0));

        JLabel title = new JLabel("Candidate Details");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 12, 0));

        JPanel fields = new JPanel(new GridLayout(0, 1, 4, 6));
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

        // ── Photo upload section ──────────────────────────────────────────────
        fields.add(UITheme.fieldLabel("Photo:"));

        JPanel photoRow = new JPanel(new BorderLayout(6, 0));
        photoRow.setOpaque(false);

        photoPathLabel = new JLabel("No photo selected");
        photoPathLabel.setFont(UITheme.FONT_SMALL);
        photoPathLabel.setForeground(UITheme.TEXT_SECONDARY);

        JButton choosePhotoBtn = UITheme.accentButton("Choose");
        choosePhotoBtn.setPreferredSize(new Dimension(80, 28));
        choosePhotoBtn.addActionListener(e -> choosePhoto());

        JButton clearPhotoBtn = UITheme.dangerButton("Clear");
        clearPhotoBtn.setPreferredSize(new Dimension(70, 28));
        clearPhotoBtn.addActionListener(e -> clearPhoto());

        JPanel photoBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        photoBtns.setOpaque(false);
        photoBtns.add(choosePhotoBtn);
        photoBtns.add(clearPhotoBtn);

        photoRow.add(photoPathLabel, BorderLayout.CENTER);
        photoRow.add(photoBtns,      BorderLayout.EAST);
        fields.add(photoRow);

        // Photo preview thumbnail
        photoPreviewLabel = new JLabel("", SwingConstants.CENTER);
        photoPreviewLabel.setPreferredSize(new Dimension(200, 120));
        photoPreviewLabel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        photoPreviewLabel.setBackground(new Color(245, 245, 245));
        photoPreviewLabel.setOpaque(true);
        photoPreviewLabel.setText("No Photo");
        photoPreviewLabel.setFont(UITheme.FONT_SMALL);
        photoPreviewLabel.setForeground(UITheme.TEXT_SECONDARY);
        fields.add(photoPreviewLabel);

        // ── Save / Clear buttons ──────────────────────────────────────────────
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton saveBtn  = UITheme.primaryButton("Save");
        JButton clearBtn = UITheme.accentButton("Clear");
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

    // ── Table Panel ───────────────────────────────────────────────────────────

    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setOpaque(false);

        JButton editBtn    = UITheme.accentButton("Edit Selected");
        JButton deleteBtn  = UITheme.dangerButton("Delete Selected");
        JButton refreshBtn = UITheme.primaryButton("Refresh");

        editBtn.addActionListener(e    -> loadSelectedIntoForm());
        deleteBtn.addActionListener(e  -> deleteSelected());
        refreshBtn.addActionListener(e -> refreshTable());

        actions.add(editBtn);
        actions.add(deleteBtn);
        actions.add(refreshBtn);

        // Table columns now include Photo column
        String[] cols = {"ID", "Name", "Party", "Position", "Photo", "Votes"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setPreferredWidth(60);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UITheme.BG_WHITE);

        p.add(actions, BorderLayout.NORTH);
        p.add(scroll,  BorderLayout.CENTER);

        refreshTable();
        return p;
    }

    // ── Photo Handling ────────────────────────────────────────────────────────

    /**
     * choosePhoto() — Open file chooser to select a candidate photo.
     * Copies the selected image to the photos/candidates/ folder.
     */
    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Candidate Photo");
        chooser.setFileFilter(new FileNameExtensionFilter(
            "Image Files (*.jpg, *.jpeg, *.png)", "jpg", "jpeg", "png"));
        chooser.setAcceptAllFileFilterUsed(false);

        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File srcFile = chooser.getSelectedFile();

        // Copy the photo to the project's photos folder
        try {
            String destName = System.currentTimeMillis() + "_" + srcFile.getName();
            Path destPath   = Paths.get(PHOTOS_DIR + destName);
            Files.copy(srcFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
            selectedPhotoPath = destPath.toString();

            // Update the label
            photoPathLabel.setText(destName);
            photoPathLabel.setForeground(UITheme.SUCCESS);

            // Show thumbnail preview
            showPhotoPreview(selectedPhotoPath);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Failed to copy photo: " + e.getMessage(),
                "Photo Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** showPhotoPreview() — Scale and display selected photo as thumbnail */
    private void showPhotoPreview(String path) {
        try {
            ImageIcon original = new ImageIcon(path);
            Image scaled = original.getImage()
                .getScaledInstance(200, 120, Image.SCALE_SMOOTH);
            photoPreviewLabel.setIcon(new ImageIcon(scaled));
            photoPreviewLabel.setText("");
        } catch (Exception e) {
            photoPreviewLabel.setIcon(null);
            photoPreviewLabel.setText("Preview error");
        }
    }

    /** clearPhoto() — Remove the selected photo from the form */
    private void clearPhoto() {
        selectedPhotoPath = null;
        photoPathLabel.setText("No photo selected");
        photoPathLabel.setForeground(UITheme.TEXT_SECONDARY);
        photoPreviewLabel.setIcon(null);
        photoPreviewLabel.setText("No Photo");
    }

    // ── CRUD Logic ────────────────────────────────────────────────────────────

    private void saveCandidate() {
        String name     = nameField.getText().trim();
        String party    = partyField.getText().trim();
        String position = positionField.getText().trim();

        if (name.isEmpty() || party.isEmpty() || position.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, Party and Position are required.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Election selectedElection = (Election) electionCombo.getSelectedItem();
        if (selectedElection == null) {
            JOptionPane.showMessageDialog(this, "Please select an election first.",
                "No Election", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Candidate c = new Candidate(
            selectedCandidateId,
            selectedElection.getElectionId(),
            name, party, position,
            selectedPhotoPath,
            0
        );

        if (selectedCandidateId == -1) {
            // Add new candidate
            int id = candidateDAO.addCandidate(c);
            if (id > 0) {
                auditDAO.log(currentAdminId, AuditDAO.ADD_CANDIDATE,
                    "Added candidate: " + name + " (" + party + ") for election ID " + selectedElection.getElectionId());
                JOptionPane.showMessageDialog(this, "Candidate added successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add candidate.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            // Update existing candidate
            if (candidateDAO.updateCandidate(c)) {
                auditDAO.log(currentAdminId, AuditDAO.UPDATE_CANDIDATE,
                    "Updated candidate ID " + selectedCandidateId + ": " + name);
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

        // Load existing photo path
        String existingPhoto = (String) tableModel.getValueAt(row, 4);
        if (existingPhoto != null && !existingPhoto.isEmpty()) {
            selectedPhotoPath = existingPhoto;
            photoPathLabel.setText(new File(existingPhoto).getName());
            photoPathLabel.setForeground(UITheme.SUCCESS);
            showPhotoPreview(existingPhoto);
        } else {
            clearPhoto();
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a candidate first.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int    id   = (int)    tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        int ok = JOptionPane.showConfirmDialog(this,
            "Delete candidate: " + name + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            if (candidateDAO.deleteCandidate(id)) {
                auditDAO.log(currentAdminId, AuditDAO.DELETE_CANDIDATE,
                    "Deleted candidate ID " + id + ": " + name);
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
        clearPhoto();
        table.clearSelection();
    }

    private void loadElections() {
        electionCombo.removeAllItems();
        List<Election> elections = electionDAO.getAllElections();
        for (Election e : elections) electionCombo.addItem(e);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        Election selected = (Election) electionCombo.getSelectedItem();
        if (selected == null) return;

        List<Candidate> list = candidateDAO.getCandidatesByElection(selected.getElectionId());
        for (Candidate c : list) {
            tableModel.addRow(new Object[]{
                c.getCandidateId(),
                c.getCandidateName(),
                c.getParty(),
                c.getPosition(),
                c.getPhotoPath() != null ? c.getPhotoPath() : "",
                c.getVotes()
            });
        }
    }
}
