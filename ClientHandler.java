import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class ClientHandler implements Runnable {
    private final Socket socket;
    private final int clientId;
    private final CommandProcessor commandProcessor;

    public ClientHandler(Socket socket, int clientId, CommandProcessor commandProcessor) {
        this.socket = socket;
        this.clientId = clientId;
        this.commandProcessor = commandProcessor;
    }

    @Override
    public void run() {
        String clientName = "Client-" + clientId;
        System.out.println(clientName + " connected; handled by " + Thread.currentThread().getName() + ".");

        try (Socket clientSocket = socket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(
                     clientSocket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                     clientSocket.getOutputStream(), StandardCharsets.UTF_8))) {
            String request;
            while ((request = reader.readLine()) != null) {
                System.out.println(clientName + ": " + request);
                boolean exit = "EXIT".equalsIgnoreCase(request.trim());
                writer.write(commandProcessor.process(request));
                writer.newLine();
                writer.flush();
                if (exit) {
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println(clientName + " network error: " + e.getMessage());
        } finally {
            System.out.println(clientName + " disconnected.");
        }
    }
}
