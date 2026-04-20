package SmartParkingSystem.controller;

import SmartParkingSystem.model.User;
import SmartParkingSystem.socket.NetworkRequest;
import SmartParkingSystem.socket.NetworkResponse;
import SmartParkingSystem.socket.ParkingClient;

public class LoginController {
    private ParkingClient client;

    public LoginController(ParkingClient client) {
        this.client = client;
    }

    public User login(String email, String password) {
        User loginUser = new User();
        loginUser.setEmail(email);
        loginUser.setPassword(password);

        NetworkRequest request = new NetworkRequest("LOGIN", loginUser);
        NetworkResponse response = client.sendRequest(request);

        if (response.isSuccess()) {
            return (User) response.getData();
        }
        return null;
    }

    public boolean register(String name, String email, String password) {
        User newUser = new User();
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setPassword(password);

        NetworkRequest request = new NetworkRequest("REGISTER", newUser);
        NetworkResponse response = client.sendRequest(request);

        return response.isSuccess();
    }
}
