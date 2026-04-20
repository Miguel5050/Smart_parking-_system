package SmartParkingSystem.controller;

import SmartParkingSystem.model.Reservation;
import SmartParkingSystem.socket.NetworkRequest;
import SmartParkingSystem.socket.NetworkResponse;
import SmartParkingSystem.socket.ParkingClient;

import java.util.ArrayList;
import java.util.List;

public class ReservationController {
    private ParkingClient client;

    public ReservationController(ParkingClient client) {
        this.client = client;
    }

    public boolean reserveSlot(int userId, int slotId) {
        Reservation res = new Reservation();
        res.setUserId(userId);
        res.setSlotId(slotId);

        NetworkRequest request = new NetworkRequest("RESERVE_SLOT", res);
        NetworkResponse response = client.sendRequest(request);
        return response.isSuccess();
    }

    public boolean releaseSlot(int reservationId) {
        NetworkRequest request = new NetworkRequest("RELEASE_SLOT", reservationId);
        NetworkResponse response = client.sendRequest(request);
        return response.isSuccess();
    }

    @SuppressWarnings("unchecked")
    public List<Reservation> getAllReservations() {
        NetworkRequest request = new NetworkRequest("GET_ALL_RESERVATIONS", null);
        NetworkResponse response = client.sendRequest(request);
        if (response.isSuccess()) {
            return (List<Reservation>) response.getData();
        }
        return new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    public List<Reservation> getUserReservations(int userId) {
        NetworkRequest request = new NetworkRequest("GET_USER_RESERVATIONS", userId);
        NetworkResponse response = client.sendRequest(request);
        if (response.isSuccess()) {
            return (List<Reservation>) response.getData();
        }
        return new ArrayList<>();
    }
}
