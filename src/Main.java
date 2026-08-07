import backend.db.DBConnection;
import frontend.HomeFrame;

import javax.swing.*;

/**
 * Application entry point.
 *
 * Compile (from project root):
 *   Windows:
 *     javac -cp "lib\*" -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
 *   Linux/macOS:
 *     find src -name "*.java" | xargs javac -cp "lib/*" -d out
 *
 * Run:
 *   Windows:  java -cp "out;lib\*" Main
 *   Linux:    java -cp "out:lib/*" Main
 */
public class Main {

    public static void main(String[] args) {

        // ── Apply system look-and-feel ────────────────────────────────────────
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Falls back to cross-platform L&F — no problem
        }

        // ── Verify DB connection before opening the UI ────────────────────────
        if (DBConnection.getConnection() == null) {
            JOptionPane.showMessageDialog(null,
                "Cannot connect to the PostgreSQL database.\n\n"
                + "Please check:\n"
                + "  1. PostgreSQL server is running.\n"
                + "  2. Database 'voting_system' exists (run sql/schema.sql first).\n"
                + "  3. Credentials in DBConnection.java are correct.\n"
                + "  4. postgresql-*.jar is in the lib/ folder.",
                "Database Connection Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // ── Launch home screen on the Event Dispatch Thread ───────────────────
        SwingUtilities.invokeLater(() -> new HomeFrame().setVisible(true));

        // ── Close DB connection on JVM exit ───────────────────────────────────
        Runtime.getRuntime().addShutdownHook(new Thread(DBConnection::closeConnection));
    }
}
