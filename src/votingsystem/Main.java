package votingsystem;

import votingsystem.db.DBConnection;
import votingsystem.ui.HomeFrame;

import javax.swing.*;
import java.awt.*;

/**
 * Application entry point.
 *
 * Run from the project root:
 *   javac -cp "lib/*" -d out  src/votingsystem/**&#47;*.java src/votingsystem/*.java
 *   java  -cp "out;lib/*"  votingsystem.Main
 *
 * (Use colon ':' instead of semicolon ';' on Linux/macOS)
 */
public class Main {

    public static void main(String[] args) {

        // ── Apply system look-and-feel for native widgets ─────────────────────
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Falls back to cross-platform L&F — no problem
        }

        // ── Verify DB connection before opening the UI ────────────────────────
        if (DBConnection.getConnection() == null) {
            JOptionPane.showMessageDialog(null,
                "Cannot connect to the MySQL database.\n\n"
                + "Please check:\n"
                + "  1. MySQL server is running.\n"
                + "  2. Database 'voting_system' exists (run sql/schema.sql first).\n"
                + "  3. Credentials in DBConnection.java are correct.\n"
                + "  4. mysql-connector-j-*.jar is in the lib/ folder.",
                "Database Connection Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // ── Launch home screen on the Event Dispatch Thread ───────────────────
        SwingUtilities.invokeLater(() -> {
            HomeFrame home = new HomeFrame();
            home.setVisible(true);
        });

        // ── Shut down DB connection on JVM exit ───────────────────────────────
        Runtime.getRuntime().addShutdownHook(new Thread(DBConnection::closeConnection));
    }
}
