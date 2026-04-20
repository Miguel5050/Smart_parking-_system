package SmartParkingSystem.model;

import java.io.Serializable;
import java.util.Date;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int paymentId;
    private int reservationId;
    private double amount;
    private Date paymentDate;

    public Payment() {}

    public Payment(int paymentId, int reservationId, double amount, Date paymentDate) {
        this.paymentId = paymentId;
        this.reservationId = reservationId;
        this.amount = amount;
        this.paymentDate = paymentDate;
    }

    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }

    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public Date getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }
}
