package SmartParkingSystem.socket;

import java.io.Serializable;

public class NetworkRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String action; // e.g., "LOGIN", "REGISTER", "GET_SLOTS", "RESERVE"
    private Object payload; // Any object like User, Reservation, etc.

    public NetworkRequest(String action, Object payload) {
        this.action = action;
        this.payload = payload;
    }

    public String getAction() { return action; }
    public Object getPayload() { return payload; }
}
