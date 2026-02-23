import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class PopClient {
    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Usage: java PopClient <host> <port> <user>");
            System.err.println("Example: java PopClient localhost 110 cesar");
            return;
        }

        String host = args[0];
        int port = Integer.parseInt(args[1]);
        String user = args[2];

        Console console = System.console();
        if (console == null) {
            System.err.println("No console available (password input). Run from a real terminal.");
            return;
        }
        char[] pwdChars = console.readPassword("PASS: ");
        String pass = new String(pwdChars);

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000);

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));

            // Banner
            String banner = in.readLine();
            System.out.println("S: " + banner);
            if (banner == null || !banner.startsWith("+OK")) {
                throw new IOException("POP server not ready: " + banner);
            }

            // USER / PASS
            send(out, "USER " + user);
            expectOk(in);

            send(out, "PASS " + pass);
            expectOk(in);

            // STAT
            send(out, "STAT");
            String stat = expectOk(in);
            System.out.println("STAT: " + stat);

            // LIST (multi-ligne)
            send(out, "LIST");
            String listHeader = expectOk(in);
            System.out.println("LIST: " + listHeader);
            String line;
            while ((line = in.readLine()) != null) {
                if (line.equals(".")) break;
                System.out.println("  " + line);
            }

            // Re-lire STAT pour connaître le nb de messages
            // Format typique: "+OK <count> <size>"
            int count = parseCountFromStat(stat);

            // RETR + DELE
            for (int i = 1; i <= count; i++) {
                System.out.println("\n==================== RETR " + i + " ====================");
                send(out, "RETR " + i);
                expectOk(in);
                while ((line = in.readLine()) != null) {
                    if (line.equals(".")) break;
                    System.out.println(line);
                }

                send(out, "DELE " + i);
                expectOk(in);
            }

            // QUIT (commit des suppressions)
            send(out, "QUIT");
            String quit = in.readLine();
            System.out.println("S: " + quit);

        } catch (IOException e) {
            System.err.println("PopClient error: " + e.getMessage());
        }
    }

    private static void send(BufferedWriter out, String cmd) throws IOException {
        System.out.println("C: " + cmd);
        out.write(cmd);
        out.write("\r\n");
        out.flush();
    }

    private static String expectOk(BufferedReader in) throws IOException {
        String resp = in.readLine();
        System.out.println("S: " + resp);
        if (resp == null) throw new IOException("Server closed connection");
        if (!resp.startsWith("+OK")) throw new IOException("POP error: " + resp);
        return resp;
    }

    private static int parseCountFromStat(String statLine) {
        // statLine exemple: "+OK 3 1234"
        String[] parts = statLine.split("\\s+");
        if (parts.length >= 2) {
            try { return Integer.parseInt(parts[1]); } catch (NumberFormatException ignored) {}
        }
        return 0;
    }
}