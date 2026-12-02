import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class Client {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8887;

    private Client() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 2) {
            throw new IllegalArgumentException("Usage: java Client [host] [port]");
        }

        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = args.length > 1 ? parsePort(args[1]) : DEFAULT_PORT;

        try (Socket socket = new Socket(host, port);
             BufferedReader serverReader = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter serverWriter = new BufferedWriter(new OutputStreamWriter(
                     socket.getOutputStream(), StandardCharsets.UTF_8));
             BufferedReader consoleReader = new BufferedReader(new InputStreamReader(
                     System.in, StandardCharsets.UTF_8))) {
            System.out.println("Connected to " + host + ":" + port + ".");
            System.out.println("Commands: UPPER text, LOWER text, REVERSE text, LENGTH text, TIME, EXIT");

            String command;
            while (true) {
                System.out.print("Enter command: ");
                command = consoleReader.readLine();
                if (command == null) {
                    break;
                }

                serverWriter.write(command);
                serverWriter.newLine();
                serverWriter.flush();
                String response = serverReader.readLine();
                if (response == null) {
                    System.out.println("Server closed the connection.");
                    break;
                }

                System.out.println("Server: " + response);
                if ("EXIT".equalsIgnoreCase(command.trim())) {
                    break;
                }
            }
        }
        System.out.println("Connection closed.");
    }

    private static int parsePort(String value) {
        try {
            int port = Integer.parseInt(value);
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("Port must be between 1 and 65535.");
            }
            return port;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Port must be a number between 1 and 65535.", e);
        }
    }
}
