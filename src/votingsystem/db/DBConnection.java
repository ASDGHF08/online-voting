package votingsystem.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages a single shared JDBC connection to the PostgreSQL database.
 * Call DBConnection.getConnection() from any DAO class.
 */
public class DBConnection {

    // ── Change these three values to match your PostgreSQL setup ─────────────
    private static final String URL      = "jdbc:postgresql://localhost:5432/voting_system";
    private static final String USER     = "postgres";
    private static final String PASSWORD = "AASD";          // your PostgreSQL password
    // ─────────────────────────────────────────────────────────────────────────

    private static Connection connection = null;

    /** Returns the shared Connection, creating it if needed. */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[DBConnection] PostgreSQL JDBC driver not found: " + e.getMessage());
            System.err.println("  → Make sure postgresql-*.jar is in the classpath (lib/ folder).");
        } catch (SQLException e) {
            System.err.println("[DBConnection] Cannot connect to database: " + e.getMessage());
            System.err.println("  → Check that PostgreSQL is running and credentials are correct.");
        }
        return connection;
    }

    /** Closes the shared connection (call on application exit). */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException e) {
                System.err.println("[DBConnection] Error closing connection: " + e.getMessage());
            }
        }
    }

    // Prevent instantiation
    private DBConnection() {}
}
