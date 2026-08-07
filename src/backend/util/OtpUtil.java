package backend.util;

import backend.dao.OtpDAO;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import java.util.Random;

/**
 * OtpUtil.java
 * ------------
 * Utility class that generates a 6-digit OTP, saves it to the database,
 * and sends it to the voter's email using JavaMail (Gmail SMTP).
 *
 * ── Setup required ────────────────────────────────────────────────────────────
 * 1. Download javax.mail.jar (Jakarta Mail) from:
 *    https://eclipse-ee4j.github.io/mail/
 *    Place it in the lib/ folder.
 *
 * 2. Update SENDER_EMAIL and SENDER_PASSWORD below with a Gmail account.
 *
 * 3. In Gmail → Settings → Security → Enable "App Passwords"
 *    Use the 16-character App Password (not your normal Gmail password).
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class OtpUtil {

    // ── Configure your Gmail SMTP credentials here ───────────────────────────
    private static final String SENDER_EMAIL    = "youremail@gmail.com";
    private static final String SENDER_PASSWORD = "your_app_password";   // Gmail App Password
    // ─────────────────────────────────────────────────────────────────────────

    private static final OtpDAO otpDAO = new OtpDAO();

    /**
     * generateAndSend() — Create OTP, Save to DB, Send Email
     * --------------------------------------------------------
     * 1. Generates a random 6-digit numeric OTP code
     * 2. Saves it to the otp_codes table via OtpDAO
     * 3. Sends it to the voter's email via Gmail SMTP
     *
     * @param voterId     voter's database ID (used to save OTP)
     * @param voterEmail  voter's email address (where OTP is sent)
     * @return            the generated OTP code (so UI can verify it),
     *                    or null if email sending failed
     */
    public static String generateAndSend(int voterId, String voterEmail) {

        // Step 1: Generate a 6-digit OTP code
        String otp = generateCode();

        // Step 2: Save OTP to database (with 5-minute expiry)
        otpDAO.saveOtp(voterId, otp);

        // Step 3: Send OTP to voter's email
        boolean sent = sendEmail(voterEmail, otp);

        if (sent) {
            System.out.println("[OtpUtil] OTP sent to: " + voterEmail);
            return otp;
        } else {
            System.err.println("[OtpUtil] Failed to send OTP email to: " + voterEmail);
            return null;
        }
    }

    /**
     * verifyOtp() — Verify OTP entered by voter
     * -------------------------------------------
     * Checks the code against the database via OtpDAO.
     * If valid, marks it as used so it can't be reused.
     *
     * @param voterId  the voter attempting verification
     * @param code     the OTP code entered in the UI
     * @return         true if OTP is valid and not expired
     */
    public static boolean verifyOtp(int voterId, String code) {
        boolean valid = otpDAO.verifyOtp(voterId, code);
        if (valid) {
            otpDAO.markUsed(voterId, code); // consume the OTP immediately
        }
        return valid;
    }

    /**
     * generateCode() — Generate a Random 6-Digit OTP
     * --------------------------------------------------
     * Uses Random to produce a 6-digit number.
     * String.format pads with leading zeros if needed (e.g. "007834").
     */
    private static String generateCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000); // range: 100000–999999
        return String.valueOf(code);
    }

    /**
     * sendEmail() — Send OTP via Gmail SMTP
     * ----------------------------------------
     * Configures JavaMail with Gmail SMTP settings (TLS on port 587).
     * Creates a simple HTML email containing the OTP code.
     *
     * @param toEmail  recipient email address
     * @param otp      the 6-digit OTP code to include in the email
     * @return         true if email sent successfully
     */
    private static boolean sendEmail(String toEmail, String otp) {

        // Gmail SMTP configuration properties
        Properties props = new Properties();
        props.put("mail.smtp.auth",            "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host",            "smtp.gmail.com");
        props.put("mail.smtp.port",            "587");
        props.put("mail.smtp.ssl.trust",       "smtp.gmail.com");

        // Create an authenticated mail session
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        try {
            // Build the email message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Your Voting OTP Code");

            // HTML email body
            String htmlBody =
                "<html><body>" +
                "<h2 style='color:#1565C0;'>Online Voting System</h2>" +
                "<p>Your One-Time Password (OTP) for voting verification:</p>" +
                "<h1 style='letter-spacing:8px; color:#2E7D32;'>" + otp + "</h1>" +
                "<p style='color:gray;'>This code expires in <b>5 minutes</b>.</p>" +
                "<p style='color:gray;font-size:12px;'>If you did not request this, please contact your administrator.</p>" +
                "</body></html>";

            message.setContent(htmlBody, "text/html; charset=utf-8");

            // Send the email
            Transport.send(message);
            return true;

        } catch (MessagingException e) {
            System.err.println("[OtpUtil.sendEmail] " + e.getMessage());
            return false;
        }
    }
}
