package frontend.voter;

import backend.model.Candidate;
import backend.model.Election;
import backend.model.Voter;
import backend.util.UITheme;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * VoteConfirmationFrame.java
 * ---------------------------
 * Receipt screen shown after a voter successfully casts their vote.
 * Displays vote details and offers a "Download PDF Receipt" button.
 *
 * PDF generation uses iText 7 (itext7-core).
 * Download from: https://mvnrepository.com/artifact/com.itextpdf/itext7-core
 * Place all iText JARs in the lib/ folder.
 */
public class VoteConfirmationFrame extends JFrame {

    private final Voter     voter;
    private final Candidate candidate;
    private final Election  election;
    private final String    timestamp;

    public VoteConfirmationFrame(Voter voter, Candidate candidate, Election election) {
        this.voter     = voter;
        this.candidate = candidate;
        this.election  = election;
        this.timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm:ss"));

        setTitle("Vote Confirmation");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(500, 480);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_WHITE);
        setContentPane(root);

        root.add(buildBanner(),  BorderLayout.NORTH);
        root.add(buildDetails(), BorderLayout.CENTER);
        root.add(buildFooter(),  BorderLayout.SOUTH);
    }

    private JPanel buildBanner() {
        JPanel banner = new JPanel(new GridLayout(3, 1, 0, 6));
        banner.setBackground(UITheme.SUCCESS);
        banner.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel check = new JLabel("✔", SwingConstants.CENTER);
        check.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 44));
        check.setForeground(Color.WHITE);

        JLabel msg = new JLabel("Your Vote Has Been Cast!", SwingConstants.CENTER);
        msg.setFont(new Font("Segoe UI", Font.BOLD, 20));
        msg.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Thank you for participating — " + election.getElectionName(),
            SwingConstants.CENTER);
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(200, 230, 201));

        banner.add(check);
        banner.add(msg);
        banner.add(sub);
        return banner;
    }

    private JPanel buildDetails() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.BG_WHITE);
        card.setBorder(new EmptyBorder(20, 40, 10, 40));

        GridBagConstraints left  = new GridBagConstraints();
        left.anchor  = GridBagConstraints.WEST;
        left.insets  = new Insets(5, 0, 5, 16);

        GridBagConstraints right = new GridBagConstraints();
        right.anchor  = GridBagConstraints.WEST;
        right.fill    = GridBagConstraints.HORIZONTAL;
        right.weightx = 1.0;
        right.insets  = new Insets(5, 0, 5, 0);

        String[][] rows = {
            {"Election:",  election.getElectionName()},
            {"Voter:",     voter.getFullName() + "  (ID: " + voter.getVoterId() + ")"},
            {"Voted for:", candidate.getCandidateName()},
            {"Party:",     candidate.getParty()},
            {"Position:",  candidate.getPosition()},
            {"Time:",      timestamp}
        };

        for (int i = 0; i < rows.length; i++) {
            left.gridx  = 0; left.gridy  = i;
            right.gridx = 1; right.gridy = i;

            JLabel lbl = new JLabel(rows[i][0]);
            lbl.setFont(UITheme.FONT_HEADER);
            lbl.setForeground(UITheme.TEXT_SECONDARY);

            JLabel val = new JLabel(rows[i][1]);
            val.setFont(UITheme.FONT_BODY);
            val.setForeground(UITheme.TEXT_PRIMARY);

            card.add(lbl, left);
            card.add(val, right);
        }
        return card;
    }

    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 14));
        p.setBackground(UITheme.BG_WHITE);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(224, 224, 224)));

        JButton pdfBtn  = UITheme.successButton("⬇  Download PDF Receipt");
        JButton homeBtn = UITheme.primaryButton("Exit to Home");
        pdfBtn.setPreferredSize(new Dimension(200, 38));
        homeBtn.setPreferredSize(new Dimension(150, 38));

        pdfBtn.addActionListener(e  -> downloadPdfReceipt());
        homeBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new frontend.HomeFrame().setVisible(true));
        });

        p.add(pdfBtn);
        p.add(homeBtn);
        return p;
    }

    /**
     * downloadPdfReceipt() — Generate and save a PDF vote receipt using iText 7
     * ---------------------------------------------------------------------------
     * Opens a JFileChooser so the voter can choose where to save the PDF.
     * Creates a styled receipt with:
     *   - Header with election name
     *   - Vote details table (voter, candidate, party, position, time)
     *   - Footer disclaimer
     *
     * Requires iText 7 JARs in lib/:
     *   kernel-x.x.x.jar, layout-x.x.x.jar, commons-x.x.x.jar, io-x.x.x.jar
     * Download: https://mvnrepository.com/artifact/com.itextpdf/itext7-core
     */
    private void downloadPdfReceipt() {
        // Ask user where to save the PDF
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Vote Receipt as PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File("VoteReceipt_" + voter.getVoterId() + ".pdf"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        String filePath = chooser.getSelectedFile().getAbsolutePath();
        if (!filePath.toLowerCase().endsWith(".pdf")) filePath += ".pdf";

        try {
            // Create PDF document with iText 7
            PdfWriter   writer  = new PdfWriter(filePath);
            PdfDocument pdf     = new PdfDocument(writer);
            Document    doc     = new Document(pdf);

            // ── Title ─────────────────────────────────────────────────────────
            doc.add(new Paragraph("OFFICIAL VOTE RECEIPT")
                .setTextAlignment(TextAlignment.CENTER)
                .setBold()
                .setFontSize(20)
                .setFontColor(ColorConstants.DARK_GRAY)
                .setMarginBottom(4));

            doc.add(new Paragraph(election.getElectionName())
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(14)
                .setFontColor(ColorConstants.GRAY)
                .setMarginBottom(20));

            // ── Details table ─────────────────────────────────────────────────
            Table table = new Table(UnitValue.createPercentArray(new float[]{35, 65}))
                .setWidth(UnitValue.createPercentValue(100));

            // Helper to add a row
            String[][] rows = {
                {"Voter Name",     voter.getFullName()},
                {"Voter ID",       String.valueOf(voter.getVoterId())},
                {"Voted For",      candidate.getCandidateName()},
                {"Party",          candidate.getParty()},
                {"Position",       candidate.getPosition()},
                {"Election",       election.getElectionName()},
                {"Date & Time",    timestamp}
            };

            for (int i = 0; i < rows.length; i++) {
                com.itextpdf.kernel.colors.Color bg = (i % 2 == 0)
                    ? new com.itextpdf.kernel.colors.DeviceRgb(245, 245, 245)
                    : new com.itextpdf.kernel.colors.DeviceRgb(255, 255, 255);

                table.addCell(new Cell()
                    .add(new Paragraph(rows[i][0]).setBold())
                    .setBackgroundColor(bg)
                    .setPadding(8));
                table.addCell(new Cell()
                    .add(new Paragraph(rows[i][1]))
                    .setBackgroundColor(bg)
                    .setPadding(8));
            }
            doc.add(table);

            // ── Footer disclaimer ─────────────────────────────────────────────
            doc.add(new Paragraph(
                "\nThis receipt confirms that your vote was recorded successfully.\n" +
                "Keep this document for your records.\n" +
                "Online Voting Management System — " + timestamp)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(9)
                .setFontColor(ColorConstants.GRAY)
                .setMarginTop(24));

            doc.close();

            JOptionPane.showMessageDialog(this,
                "PDF receipt saved successfully!\n" + filePath,
                "PDF Saved", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "<html>Failed to generate PDF.<br><br>" +
                "Make sure iText 7 JARs are in the lib/ folder.<br>" +
                "Download: https://mvnrepository.com/artifact/com.itextpdf/itext7-core<br><br>" +
                "Error: " + e.getMessage() + "</html>",
                "PDF Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
