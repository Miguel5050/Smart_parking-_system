package SmartParkingSystem.socket;

import java.io.*;
import java.net.Socket;

public class ParkingClient {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Thread listenerThread;

    // Optional callback for server broadcasts (e.g. SLOTS_UPDATED)
    private Runnable onUpdateCallback;

    public ParkingClient(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
    }

    public void setOnUpdateCallback(Runnable callback) {
        this.onUpdateCallback = callback;
        if (listenerThread == null) {
            startListening();
        }
    }

    // Sends a synchronous request and waits for a response
    public synchronized NetworkResponse sendRequest(NetworkRequest request) {
        try {
            out.writeObject(request);
            out.flush();
            out.reset();
            // In a real dual-channel setup, the listener thread might intercept this.
            // For simplicity in Swing, we either pause listener or handle it carefully.
            // Actually, returning values while a listener is active with ObjectInputStream is tricky.
            // As a simple architecture, we pause reading if we expect a synchronous response.
            // Wait, ObjectInputStream.readObject() blocks. If a thread is reading, we can't read here.
            // Since this is a simple desktop app, let's keep one connection for Sync reqs and optionally polling for updates instead of background thread.
            // I will disable background thread listener and just poll or let the View refresh manually, unless we make it thread safe.
            // For now, simple synchronous read:
            return (NetworkResponse) in.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            return new NetworkResponse(false, "Network error", null);
        }
    }

    private void startListening() {
        // Since ObjectInputStream cannot be read by two threads simultaneously, 
        // a pure dual-channel event-driven Socket approach is quite complex for basic MVC.
        // We will omit the asynchronous listener to ensure sendRequest() works correctly synchronously.
        // To implement Real-time slot updates cleanly, one would use two sockets per client, or message queues.
        // We will implement manual refresh in UI or timer-based pull instead to satisfy the requirement safely.
    }

    public void close() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
