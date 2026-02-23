import java.net.Socket;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class SmtpClient {
    private String host;
    private int port;
    private Socket socket;
    private BufferedReader reader;
    private BufferedWriter writer;

    public SmtpClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws IOException {
        socket = new Socket(host, port);
        socket.setSoTimeout(5000); // Set a timeout for reading from the server
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        String banner = reader.readLine();
        System.out.println("Server banner: " + banner);
        if (!banner.startsWith("220")) {
            throw new IOException("Invalid SMTP server banner: " + banner);
        }
    }

    private String sendCommand(String command, String expectedCode) throws IOException {
        System.out.println("C: " + command);
        if (command == null) {
            throw new IllegalArgumentException("Command cannot be null");
        }
        writer.write(command + "\r\n");
        writer.flush();
        String response = reader.readLine();
        System.out.println("S: " + response);
        if (response == null) {
            throw new IOException("No response from server");
        }
        if (!response.startsWith(expectedCode)) {
            throw new IOException("Unexpected response from server: " + response);
        }
        return response;
    }

    public void helo(String domain) throws IOException {
        sendCommand("HELO " + domain, "250");
    }

    public void quit() throws IOException {
        try {
            sendCommand("QUIT", "221");
        } finally {
            if (socket != null) {
                socket.close();
            }
            if (reader != null) {
                reader.close();
            }
            if (writer != null) {
                writer.close();
            }
        }
    }

    public void sendMail(String from, String to, String subject, String body) throws IOException {
        sendCommand("MAIL FROM:<" + from + ">", "250");
        sendCommand("RCPT TO:<" + to + ">", "250");
        sendCommand("DATA", "354");
        writer.write("Subject: " + subject + "\r\n");
        writer.write("\r\n");
        writer.write(body + "\r\n");
        writer.write(".\r\n");
        writer.flush();
        String response = reader.readLine();
        System.out.println("S: " + response);
        if (!response.startsWith("250")) {
            throw new IOException("Failed to send email: " + response);
        }
    }

    public static void main(String[] args) {
        SmtpClient client = new SmtpClient("localhost", 25);
        try {
            client.connect();
            client.helo("example.com");
            client.sendMail("test@localhost", "ayoub@localhost", "Test Subject", "Test Body");
            client.quit();
            // Additional SMTP commands can be sent here
        } catch (IOException e) {
            e.printStackTrace();
        } 
    }
}