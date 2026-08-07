package backend.dao;

import backend.db.DBConnection;

import java.sql.*;

/**
 * OtpDAO.java
 * -----------
 * Data Access Object for the `otp_codes` table.
 * Stores, verifies and cleans up OTP codes for voter email verification.
 *
 * Flow:
 *   1. OtpUtil generates a 6-digit code and calls saveOtp()
 *   2. JavaMail sends the code to the voter's email
 *   3. Voter enters the code in the UI
 *   4. verifyOtp() checks if code matches, is not expired, and not used
 *   5. markUsed() flags the code so it cannot be reused
 */
public class OtpDAO {

    /**
     * saveOtp() — Store a New OTP Code
     * ----------------------------------
     * Deletes any existing unused OTPs for this voter first (cleanup),
     * then inserts the new OTP code with a 5-minute expiry window.
     *
     * @param voterId  the voter this OTP is for
     * @param otpCode  the 6-digit OTP code string
     */
    public void saveOtp(int voterId, String otpCode) {
        // First delete any old unused OTPs for this voter
        String deleteSql = "DELETE FROM otp_codes WHERE voter_id = ? AND is_used = FALSE";
        try (PreparedStatement del = DBConnection.getConnection().prepareStatement(deleteSql)) {
            del.setInt(1, voterId);
            del.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[OtpDAO.saveOtp - delete] " + e.getMessage());
        }

        // Insert the new OTP (expires_at = NOW() + 5 minutes defined in DB default)
        String insertSql = "INSERT INTO otp_codes (voter_id, otp_code, created_at, expires_at, is_used) " +
                           "VALUES (?, ?, NOW(), NOW() + INTERVAL '5 minutes', FALSE)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(insertSql)) {
            ps.setInt(1, voterId);
            ps.setString(2, otpCode);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[OtpDAO.saveOtp] " + e.getMessage());
        }
    }

    /**
     * verifyOtp() — Validate an OTP Code
     * -------------------------------------
     * Checks that:
     *   1. The code exists for this voter
     *   2. The code has NOT expired (expires_at > NOW())
     *   3. The code has NOT already been used (is_used = FALSE)
     *
     * @param voterId  the voter attempting verification
     * @param otpCode  the code entered by the voter
     * @return         true if OTP is valid, false otherwise
     */
    public boolean verifyOtp(int voterId, String otpCode) {
        String sql = "SELECT otp_id FROM otp_codes " +
                     "WHERE voter_id = ? AND otp_code = ? " +
                     "AND expires_at > NOW() AND is_used = FALSE";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, voterId);
            ps.setString(2, otpCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true = valid OTP found
            }
        } catch (SQLException e) {
            System.err.println("[OtpDAO.verifyOtp] " + e.getMessage());
        }
        return false;
    }

    /**
     * markUsed() — Invalidate an OTP After Use
     * ------------------------------------------
     * Sets is_used = TRUE for the OTP so it cannot be reused.
     * Called immediately after successful OTP verification.
     *
     * @param voterId  the voter whose OTP is being consumed
     * @param otpCode  the code to mark as used
     */
    public void markUsed(int voterId, String otpCode) {
        String sql = "UPDATE otp_codes SET is_used = TRUE " +
                     "WHERE voter_id = ? AND otp_code = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, voterId);
            ps.setString(2, otpCode);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[OtpDAO.markUsed] " + e.getMessage());
        }
    }
}
