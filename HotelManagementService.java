
import java.time.temporal.ChronoUnit;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public class HotelManagementService implements ManagementSystem {
    private final String name;
    private final List<Room> rooms;
    private final LinkedList<Booking> bookings = new LinkedList<>();

    public HotelManagementService(String name) {
        this.name = name;
        this.rooms = RoomSetUp.createAllRooms();
    }

    // ------------------ Booking --------------------
    public Optional<Booking> add(Booking c, RoomType type) {
        List<Room> available = availableRooms(type, c.getStart(),c.getEnd());
        if (available.isEmpty()) return Optional.empty();

        Room selected = available.getFirst();
        Booking b = new Booking(c.getCustomer(), selected, c.getStart(), c.getEnd());
        bookings.add(b);
        return Optional.of(b);
    }

    public List<Room> availableRooms(RoomType type, LocalDate start, LocalDate end) {
        return rooms.stream()
                .filter(r -> r.getType() == type)
                .filter(r -> bookings.stream().noneMatch(b ->
                        b.getRoom().getRoomNumber() == r.getRoomNumber() &&
                                datesOverlap(start, end, b.getStart(), b.getEnd())
                ))
                .collect(Collectors.toList());
    }

    private boolean datesOverlap(LocalDate aStart, LocalDate aEnd,
                                 LocalDate bStart, LocalDate bEnd) {
        return !(aEnd.isBefore(bStart) || aStart.isAfter(bEnd));
    }

    public Optional<Booking> findBooking(String name, String phone) {
        return bookings.stream()
                .filter(b -> b.getCustomer().getName().equalsIgnoreCase(name)
                        && b.getCustomer().getPhone().equals(phone))
                .findFirst();
    }
public Booking contains(String name, String phone){
    Optional<Booking> ob = findBooking(name, phone);
    if (!ob.isPresent()) {
        System.out.println("Booking not found.");
    }
    return ob.get();
}
    public LocalDate getStart(String name, String phone) {
            Optional<Booking> ob = findBooking(name, phone);
            Booking b = ob.get();
            return b.getStart();
    }
    // ------------------ Check-in --------------------
    public boolean checkIn(String name, String phone, LocalDate checkInDate) {
        Optional<Booking> ob = findBooking(name, phone);
        if (!ob.isPresent()) {
            System.out.println("Booking not found.");
            return false;
        }

        Booking b = ob.get();

        if (!b.getStart().equals(checkInDate)) {
            System.out.println("Your check-in date does not match the booking.");
            return false;
        }

        b.checkIn();
        System.out.println("Checked in successfully: Room " + b.getRoom().getRoomNumber());
        return true;
    }

    // ------------------ Check-out --------------------
    public boolean checkOut(String name, String phone, LocalDate actualCheckoutDate, LocalTime actualTime) {
        Optional<Booking> ob = findBooking(name, phone);
        if (!ob.isPresent()) {
            System.out.println("Booking not found.");
            return false;
        }

        Booking b = ob.get();

        // Calculate actual nights stayed
        long actualNights = ChronoUnit.DAYS.between(b.getStart(), actualCheckoutDate);
        if (actualNights <= 0) actualNights = 1; // minimum 1 night
        b.setEnd(actualCheckoutDate);

        double totalBill = actualNights * b.getRoom().getType().getPricePerNight();

        System.out.println("You stayed " + actualNights + " nights.");
        if (!b.isPaid()) {
            System.out.println("Total amount due: $" + String.format("%.2f", totalBill));
            System.out.print("Has the customer paid? (y/n): ");
            String ans = new java.util.Scanner(System.in).nextLine().trim().toLowerCase();
            if (ans.equals("y")) {
                b.pay();
                System.out.println("Payment received. Thank you!");
            } else {
                System.out.println("Payment pending. Please pay before leaving.");
            }
        } else {
            System.out.println("Booking already paid.");
        }

        b.checkOut();  // mark as checked out and free room
        System.out.println("Checked out successfully: " + b);
        return true;
    }

    // ------------------ Cancel A Booking --------------------
    public void remove(Booking b) {
        bookings.remove(b);
        System.out.println("Booking cancelled.");
    }

    // ------------------ Display ALL --------------------
    public void reportAll() {
        bookings.forEach(System.out::println);
    }


    // ------------------ Changes --------------------
    public void extendBooking(Booking b, int extraNights) {
        b.setEnd(b.getEnd().plusDays(extraNights));
        System.out.println("Booking extended.");
    }

    public void reduceBooking(Booking b, int reduceNights) {
        b.setEnd(b.getEnd().minusDays(reduceNights));
        System.out.println("Booking shortened.");
    }

    public void changeRoomType(Booking b, RoomType newType) {
        List<Room> available = availableRooms(newType, b.getStart(), b.getEnd());
        if (available.isEmpty()) {
            System.out.println("No rooms of that type available.");
            return;
        }

        b.getRoom().setOccupied(false);
        Room newRoom = available.get(0);

        b.setRoom(newRoom);
        System.out.println("Room changed to " + newRoom.getRoomNumber());
    }
}
