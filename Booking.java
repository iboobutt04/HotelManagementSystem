import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking {
    private final Customer customer;
    private Room room;
    private LocalDate start;
    private LocalDate end;

    private boolean checkedIn = false;
    private boolean checkedOut = false;
    private boolean paid = false;

    public Booking(Customer customer, Room room, LocalDate start, LocalDate end) {
        this.customer = customer;
        this.room = room;
        this.start = start;
        this.end = end;
    }
    public Booking(Customer customer,LocalDate start, LocalDate end) {
        this.customer = customer;
        this.start = start;
        this.end = end;
    }

    // ---------- getters ----------
    public Customer getCustomer() { return customer; }
    public Room getRoom() { return room; }
    public LocalDate getStart() { return start; }
    public LocalDate getEnd() { return end; }

    public boolean isCheckedIn() { return checkedIn; }
    public boolean isCheckedOut() { return checkedOut; }
    public boolean isPaid() { return paid; }

    // ---------- status handling ----------
    public void checkIn() {
        this.checkedIn = true;
        this.checkedOut = false;
        room.setOccupied(true);
    }

    public void checkOut() {
        this.checkedOut = true;
        this.checkedIn = false;
        room.setOccupied(false);
    }

    public void pay() {
        this.paid = true;
    }

    public String getStatus() {
        if (checkedOut) return "Checked-Out";
        if (checkedIn) return "Checked-In";
        return "Awaiting Arrival";
    }

    public String getPaymentStatus() {
        return paid ? "Paid" : "Not Paid";
    }

    // ---------- editing ----------
    public void setEnd(LocalDate newEnd) { this.end = newEnd; }
    public void setRoom(Room newRoom) { this.room = newRoom; }

    // ---------- billing ----------
    public long getNights() {
        return ChronoUnit.DAYS.between(start, end);
    }

    public double getTotalBill() {
        return getNights() * room.getType().getPricePerNight();
    }

    @Override
    public String toString() {
        return "Booking[" +
                "Customer: " + customer.getName() +
                ", Phone: " + customer.getPhone() +
                ", Room " + room.getRoomNumber() +
                ", " + start + " to " + end +
                ", Nights: " + getNights() +
                ", Status: " + getStatus() +
                ", Payment: " + getPaymentStatus() +
                ", Total Bill: $" + String.format("%.2f", getTotalBill()) +
                "]";
    }
}
