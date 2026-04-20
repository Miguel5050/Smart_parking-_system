package SmartParkingSystem.main;

import SmartParkingSystem.socket.ParkingServer;

public class ServerMain {
    public static void main(String[] args) {
        System.out.println("Starting Smart Parking Server...");
        ParkingServer server = new ParkingServer();
        server.startServer();
    }
}
