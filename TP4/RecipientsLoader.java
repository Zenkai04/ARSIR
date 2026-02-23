import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.List;
import java.util.ArrayList;

public class RecipientsLoader {
    public static List<Recipient> load(String filePath) throws IOException {
        // Read the file
        List<Recipient> recipients = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) {
                    continue; // Skip empty lines
                }
                String[] parts = line.split(";");
                if (parts.length == 2) {
                    String name = parts[0].trim();
                    String email = parts[1].trim();
                    recipients.add(new Recipient(name, email));
                } else {
                    System.err.println("Invalid line in recipients file: " + line);
                }
            }
        }
        return recipients;
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java RecipientsLoader <recipients_file>");
            return;
        }
        String filePath = args[0];
        try {
            List<Recipient> recipients = load(filePath);
            for (Recipient recipient : recipients) {
                System.out.println(recipient);
            }
        } catch (IOException e) {
            System.err.println("Error loading recipients: " + e.getMessage());
        }
    }
}
