package SmartParkingSystem.socket;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ParkingServer {
    private static final int PORT = 5000;
    private static List<ClientHandler> activeClients = new ArrayList<>();

    public void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Parking Server is running on port " + PORT + "...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress().getHostAddress());
                
                ClientHandler handler = new ClientHandler(clientSocket);
                activeClients.add(handler);
                
                Thread thread = new Thread(handler);
                thread.start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void broadcastUpdate(String action) {
        for (ClientHandler client : activeClients) {
            client.sendUpdate(new NetworkResponse(true, "BROADCAST", action));
        }
    }

    public static void removeClient(ClientHandler handler) {
        activeClients.remove(handler);
    }
}
