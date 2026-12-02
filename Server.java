import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

public final class Server {
    private static final int DEFAULT_PORT = 8887;

    private Server() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: java Server [port]");
        }
        int port = args.length == 0 ? DEFAULT_PORT : parsePort(args[0]);
        AtomicInteger nextClientId = new AtomicInteger(1);
        CommandProcessor commandProcessor = new CommandProcessor();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started on port " + port + ".");
            while (true) {
                Socket clientSocket = serverSocket.accept();
                int clientId = nextClientId.getAndIncrement();
                Thread clientThread = new Thread(
                        new ClientHandler(clientSocket, clientId, commandProcessor),
                        "client-" + clientId);
                clientThread.start();
            }
        }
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
