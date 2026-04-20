package SmartParkingSystem.model;

import java.io.Serializable;

public class ParkingSlot implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int slotId;
    private String slotNumber;
    private String status; // "available" or "occupied"

    public ParkingSlot() {}

    public ParkingSlot(int slotId, String slotNumber, String status) {
        this.slotId = slotId;
        this.slotNumber = slotNumber;
        this.status = status;
    }

    public int getSlotId() { return slotId; }
    public void setSlotId(int slotId) { this.slotId = slotId; }
    
    public String getSlotNumber() { return slotNumber; }
    public void setSlotNumber(String slotNumber) { this.slotNumber = slotNumber; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
