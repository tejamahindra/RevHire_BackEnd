package org.example.revhire.service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import java.net.UnknownHostException;
@Service
public class EmailService {
    private final JavaMailSender mailSender;
    @Value("${spring.mail.username}")
    private String fromEmail;
    @Value("${spring.mail.password:}")
    private String mailPassword;
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }
    public void sendOtpEmail(String toEmail, String otp) {
        if (fromEmail == null || fromEmail.trim().isEmpty() || mailPassword == null || mailPassword.trim().isEmpty()) {
            throw new RuntimeException("SMTP is not configured. Set MAIL_USERNAME and MAIL_APP_PASSWORD.");
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Your RevHire Verification Code");
            helper.setText(buildEmailBody(otp), true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException(buildMailErrorMessage(e), e);
        } catch (RuntimeException e) {
            throw new RuntimeException(buildMailErrorMessage(e), e);
        }
    }
    private String buildMailErrorMessage(Exception exception) {
        Throwable root = getRootCause(exception);
        if (root instanceof UnknownHostException) {
            return "Cannot resolve SMTP host (" + root.getMessage()
                    + "). Check internet/DNS or firewall settings, or enable app.otp.fallback-enabled for local testing.";
        }
        String rootMessage = root.getMessage();
        if (rootMessage == null || rootMessage.isBlank()) {
            return "Mail server connection or authentication failed.";
        }
        return "Mail server connection failed. " + rootMessage;
    }
    private Throwable getRootCause(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current;
    }
    private String buildEmailBody(String otp) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                  <meta charset="UTF-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                </head>
                <body style="margin:0;padding:0;background:#f4f6fb;font-family:'Segoe UI',Arial,sans-serif;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="background:#f4f6fb;padding:40px 0;">
                    <tr>
                      <td align="center">
                        <table width="500" cellpadding="0" cellspacing="0"
                               style="background:#ffffff;border-radius:12px;overflow:hidden;
                                      box-shadow:0 4px 24px rgba(0,0,0,0.08);">
                          <tr>
                            <td style="background:linear-gradient(135deg,#4f46e5,#7c3aed);
                                        padding:36px 40px;text-align:center;">
                              <h1 style="margin:0;color:#ffffff;font-size:28px;font-weight:700;
                                          letter-spacing:-0.5px;">RevHire</h1>
                              <p style="margin:8px 0 0;color:rgba(255,255,255,0.85);font-size:14px;">
                                Email Verification
                              </p>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:40px;">
                              <p style="margin:0 0 16px;color:#374151;font-size:16px;">Hello,</p>
                              <p style="margin:0 0 28px;color:#374151;font-size:15px;line-height:1.6;">
                                Use the verification code below to complete your RevHire registration.
                                This code expires in <strong>5 minutes</strong>.
                              </p>
                              <div style="background:#f0f0ff;border:2px dashed #6366f1;border-radius:10px;
                                           padding:24px;text-align:center;margin-bottom:28px;">
                                <span style="font-size:40px;font-weight:800;letter-spacing:12px;
                                              color:#4f46e5;font-family:monospace;">%s</span>
                              </div>
                              <p style="margin:0 0 8px;color:#6b7280;font-size:13px;">
                                If you didn't request this code, please ignore this email.
                                Your account is safe.
                              </p>
                            </td>
                          </tr>
                          <tr>
                            <td style="background:#f9fafb;padding:20px 40px;text-align:center;
                                        border-top:1px solid #e5e7eb;">
                              <p style="margin:0;color:#9ca3af;font-size:12px;">
                                © 2024 RevHire · All rights reserved
                              </p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(otp);
    }
    public void sendNotificationEmail(String toEmail, String subject, String heading, String bodyText) {
        if (fromEmail == null || fromEmail.trim().isEmpty() || mailPassword == null || mailPassword.trim().isEmpty()) {
            System.err.println("CRITICAL: SMTP is not configured. Cannot send notification email to " + toEmail);
            return;
        }
        try {
            System.out.println("DEBUG: Attempting to send notification email to: " + toEmail + " | Subject: " + subject);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(buildNotificationBody(heading, bodyText), true);
            mailSender.send(message);
            System.out.println("SUCCESS: Notification email sent successfully to " + toEmail);
        } catch (MessagingException e) {
            System.err.println("ERROR: Failed to send notification email to " + toEmail + ": " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("ERROR: Runtime exception while sending email to " + toEmail + ": " + e.getMessage());
        }
    }
    public void sendNotificationEmailQuietly(String toEmail, String subject, String heading, String bodyText) {
        try {
            sendNotificationEmail(toEmail, subject, heading, bodyText);
        } catch (Exception e) {
            System.err.println("QUIET ERROR: Failed to send notification email to " + toEmail + ": " + e.getMessage());
        }
    }
    private String buildNotificationBody(String heading, String bodyText) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                  <meta charset="UTF-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                </head>
                <body style="margin:0;padding:0;background:#f4f6fb;font-family:'Segoe UI',Arial,sans-serif;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="background:#f4f6fb;padding:40px 0;">
                    <tr>
                      <td align="center">
                        <table width="520" cellpadding="0" cellspacing="0"
                               style="background:#ffffff;border-radius:12px;overflow:hidden;
                                      box-shadow:0 4px 24px rgba(0,0,0,0.08);">
                          <tr>
                            <td style="background:linear-gradient(135deg,#064e3b,#065F46);
                                        padding:32px 40px;text-align:center;">
                              <h1 style="margin:0;color:#ffffff;font-size:26px;font-weight:700;
                                          letter-spacing:-0.5px;">RevHire</h1>
                              <p style="margin:8px 0 0;color:rgba(255,255,255,0.85);font-size:14px;">%s</p>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:36px 40px;">
                              <p style="margin:0 0 20px;color:#374151;font-size:15px;line-height:1.7;">%s</p>
                              <p style="margin:0;color:#6b7280;font-size:13px;">
                                This is an automated message from RevHire. Please do not reply to this email.
                              </p>
                            </td>
                          </tr>
                          <tr>
                            <td style="background:#f9fafb;padding:18px 40px;text-align:center;
                                        border-top:1px solid #e5e7eb;">
                              <p style="margin:0;color:#9ca3af;font-size:12px;">
                                &copy; 2026 RevHire Inc. &middot; All rights reserved
                              </p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(heading, bodyText);
    }
}
