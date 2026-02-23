import java.util.List;
import java.io.IOException;

public class BulkMailer {
    private final String filePath = "../test/recipients.txt";
    private final String smtpServer = "localhost";
    private final int smtpPort = 25;
    private final String senderEmail = "sender@example.com";

    public void sendBulkEmails() {
        try {
            List<Recipient> recipients = RecipientsLoader.load(filePath);
            SmtpClient client = new SmtpClient(smtpServer, smtpPort);
            client.connect();
            client.helo("example.com");
            for (Recipient recipient : recipients) {
                String subject = "Hello " + recipient.getName() + "!";
                String body = "This is a test email sent to " + recipient.getEmail();
                client.sendMail(senderEmail, recipient.getEmail(), subject, body);
            }
            client.quit();
        } catch (IOException e) {
            System.err.println("Error sending bulk emails: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        BulkMailer bulkMailer = new BulkMailer();
        bulkMailer.sendBulkEmails();
    }
}
