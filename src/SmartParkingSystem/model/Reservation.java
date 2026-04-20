package SmartParkingSystem.model;

import java.io.Serializable;
import java.util.Date;

public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int reservationId;
    private int userId;
    private int slotId;
    private Date timeIn;
    private Date timeOut;

    public Reservation() {}

    public Reservation(int reservationId, int userId, int slotId, Date timeIn, Date timeOut) {
        this.reservationId = reservationId;
        this.userId = userId;
        this.slotId = slotId;
        this.timeIn = timeIn;
        this.timeOut = timeOut;
    }

    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getSlotId() { return slotId; }
    public void setSlotId(int slotId) { this.slotId = slotId; }

    public Date getTimeIn() { return timeIn; }
    public void setTimeIn(Date timeIn) { this.timeIn = timeIn; }

    public Date getTimeOut() { return timeOut; }
    public void setTimeOut(Date timeOut) { this.timeOut = timeOut; }
}
