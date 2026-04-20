package SmartParkingSystem.socket;

import java.io.*;
import java.net.Socket;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import SmartParkingSystem.database.DBConnection;
import SmartParkingSystem.model.ParkingSlot;
import SmartParkingSystem.model.Reservation;
import SmartParkingSystem.model.User;

public class ClientHandler implements Runnable {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            while (true) {
                NetworkRequest request = (NetworkRequest) in.readObject();
                NetworkResponse response = processRequest(request);
                out.writeObject(response);
                out.flush();
                out.reset(); // Prevent object caching over the stream!
            }
        } catch (EOFException e) {
            System.out.println("Client disconnected.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Connection error with client.");
        } finally {
            closeConnections();
        }
    }

    public void sendUpdate(NetworkResponse response) {
        try {
            if (out != null) {
                out.writeObject(response);
                out.flush();
                out.reset();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void closeConnections() {
        try {
            ParkingServer.removeClient(this);
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private NetworkResponse processRequest(NetworkRequest req) {
        String action = req.getAction();
        Object payload = req.getPayload();

        switch (action) {
            case "LOGIN":
                return handleLogin((User) payload);
            case "REGISTER":
                return handleRegister((User) payload);
            case "GET_ALL_SLOTS":
                return handleGetAllSlots();
            case "ADD_SLOT":
                return handleAddSlot((String) payload);
            case "DELETE_SLOT":
                return handleDeleteSlot((Integer) payload);
            case "RESERVE_SLOT":
                return handleReserveSlot((Reservation) payload);
            case "RELEASE_SLOT":
                return handleReleaseSlot((Integer) payload);
            case "GET_ALL_RESERVATIONS":
                return handleGetAllReservations();
            case "GET_ALL_USERS":
                return handleGetAllUsers();
            case "GET_USER_RESERVATIONS":
                return handleGetUserReservations((Integer) payload);
            default:
                return new NetworkResponse(false, "Unknown action", null);
        }
    }

    private NetworkResponse handleLogin(User loginUser) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE email=? AND password=?")) {
            ps.setString(1, loginUser.getEmail());
            ps.setString(2, loginUser.getPassword());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User(rs.getInt("id"), rs.getString("name"),
                        rs.getString("email"), rs.getString("password"), rs.getString("role"));
                return new NetworkResponse(true, "Login successful", user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new NetworkResponse(false, "Invalid credentials", null);
    }

    private NetworkResponse handleRegister(User user) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, "Driver"); // Registration defaults to Driver
            int rows = ps.executeUpdate();
            if (rows > 0) return new NetworkResponse(true, "Registration successful", null);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new NetworkResponse(false, "Registration failed, email might exist.", null);
    }

    private NetworkResponse handleGetAllSlots() {
        List<ParkingSlot> slots = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM parking_slots")) {
            while (rs.next()) {
                slots.add(new ParkingSlot(rs.getInt("slot_id"), rs.getString("slot_number"), rs.getString("status")));
            }
            return new NetworkResponse(true, "Slots fetched", slots);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new NetworkResponse(false, "Failed to fetch slots", null);
    }

    private NetworkResponse handleAddSlot(String slotNumber) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO parking_slots (slot_number, status) VALUES (?, 'available')")) {
            ps.setString(1, slotNumber);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ParkingServer.broadcastUpdate("SLOTS_UPDATED");
                return new NetworkResponse(true, "Slot added", null);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new NetworkResponse(false, "Failed to add slot", null);
    }

    private NetworkResponse handleDeleteSlot(int slotId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM parking_slots WHERE slot_id = ?")) {
            ps.setInt(1, slotId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ParkingServer.broadcastUpdate("SLOTS_UPDATED");
                return new NetworkResponse(true, "Slot deleted", null);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new NetworkResponse(false, "Failed to delete slot, might be in use", null);
    }

    private NetworkResponse handleReserveSlot(Reservation res) {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            // 1. Check if available
            try (PreparedStatement check = conn.prepareStatement("SELECT status FROM parking_slots WHERE slot_id = ? FOR UPDATE")) {
                check.setInt(1, res.getSlotId());
                ResultSet rs = check.executeQuery();
                if (rs.next() && "available".equals(rs.getString("status"))) {
                    // 2. Insert Reservation
                    try (PreparedStatement insert = conn.prepareStatement("INSERT INTO reservations (user_id, slot_id, time_in) VALUES (?, ?, NOW())")) {
                        insert.setInt(1, res.getUserId());
                        insert.setInt(2, res.getSlotId());
                        insert.executeUpdate();
                    }
                    // 3. Update Slot
                    try (PreparedStatement update = conn.prepareStatement("UPDATE parking_slots SET status = 'occupied' WHERE slot_id = ?")) {
                        update.setInt(1, res.getSlotId());
                        update.executeUpdate();
                    }
                    conn.commit();
                    ParkingServer.broadcastUpdate("SLOTS_UPDATED");
                    return new NetworkResponse(true, "Slot reserved successfully", null);
                } else {
                    conn.rollback();
                    return new NetworkResponse(false, "Slot is not available", null);
                }
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new NetworkResponse(false, "Reservation failed", null);
    }

    private NetworkResponse handleReleaseSlot(int reservationId) {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            int slotId = -1;
            // Get slot ID
            try (PreparedStatement getSlot = conn.prepareStatement("SELECT slot_id FROM reservations WHERE reservation_id = ? AND time_out IS NULL")) {
                getSlot.setInt(1, reservationId);
                ResultSet rs = getSlot.executeQuery();
                if (rs.next()) slotId = rs.getInt("slot_id");
            }
            if (slotId != -1) {
                // Set time out
                try (PreparedStatement updateRes = conn.prepareStatement("UPDATE reservations SET time_out = NOW() WHERE reservation_id = ?")) {
                    updateRes.setInt(1, reservationId);
                    updateRes.executeUpdate();
                }
                // Free slot
                try (PreparedStatement updateSlot = conn.prepareStatement("UPDATE parking_slots SET status = 'available' WHERE slot_id = ?")) {
                    updateSlot.setInt(1, slotId);
                    updateSlot.executeUpdate();
                }
                conn.commit();
                ParkingServer.broadcastUpdate("SLOTS_UPDATED");
                return new NetworkResponse(true, "Slot released", null);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new NetworkResponse(false, "Release failed", null);
    }

    private NetworkResponse handleGetAllReservations() {
        List<Reservation> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM reservations ORDER BY time_in DESC")) {
            while (rs.next()) {
                Reservation r = new Reservation();
                r.setReservationId(rs.getInt("reservation_id"));
                r.setUserId(rs.getInt("user_id"));
                r.setSlotId(rs.getInt("slot_id"));
                r.setTimeIn(rs.getTimestamp("time_in"));
                r.setTimeOut(rs.getTimestamp("time_out"));
                list.add(r);
            }
            return new NetworkResponse(true, "Fetched", list);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new NetworkResponse(false, "Failed", null);
    }

    private NetworkResponse handleGetUserReservations(int userId) {
        List<Reservation> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM reservations WHERE user_id = ? ORDER BY time_in DESC")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Reservation r = new Reservation();
                r.setReservationId(rs.getInt("reservation_id"));
                r.setUserId(rs.getInt("user_id"));
                r.setSlotId(rs.getInt("slot_id"));
                r.setTimeIn(rs.getTimestamp("time_in"));
                r.setTimeOut(rs.getTimestamp("time_out"));
                list.add(r);
            }
            return new NetworkResponse(true, "Fetched", list);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new NetworkResponse(false, "Failed", null);
    }

    private NetworkResponse handleGetAllUsers() {
        List<User> users = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {
            while (rs.next()) {
                users.add(new User(rs.getInt("id"), rs.getString("name"),
                        rs.getString("email"), null, rs.getString("role"))); // hide passwords
            }
            return new NetworkResponse(true, "Fetched users", users);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new NetworkResponse(false, "Failed", null);
    }
}
