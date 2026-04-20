package SmartParkingSystem.controller;

import SmartParkingSystem.model.ParkingSlot;
import SmartParkingSystem.socket.NetworkRequest;
import SmartParkingSystem.socket.NetworkResponse;
import SmartParkingSystem.socket.ParkingClient;

import java.util.ArrayList;
import java.util.List;

public class ParkingController {
    private ParkingClient client;

    public ParkingController(ParkingClient client) {
        this.client = client;
    }

    @SuppressWarnings("unchecked")
    public List<ParkingSlot> getAllSlots() {
        NetworkRequest request = new NetworkRequest("GET_ALL_SLOTS", null);
        NetworkResponse response = client.sendRequest(request);

        if (response.isSuccess()) {
            return (List<ParkingSlot>) response.getData();
        }
        return new ArrayList<>();
    }

    public boolean addSlot(String slotNumber) {
        NetworkRequest request = new NetworkRequest("ADD_SLOT", slotNumber);
        NetworkResponse response = client.sendRequest(request);
        return response.isSuccess();
    }

    public boolean deleteSlot(int slotId) {
        NetworkRequest request = new NetworkRequest("DELETE_SLOT", slotId);
        NetworkResponse response = client.sendRequest(request);
        return response.isSuccess();
    }
}
