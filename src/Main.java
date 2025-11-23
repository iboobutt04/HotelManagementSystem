import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final HotelManagementService hotel = new HotelManagementService("Sunset Resort");

    public static void main(String[] args) {
        while (true) {
            showMenu();
            String choice = scanner.nextLine();
            switch (choice) {
                case "1": booking(); break;
                case "2": checkIn(); break;
                case "3": checkOut(); break;
                case "4": viewAvailable(); break;
                case "5": changes(); break;
                case "6": hotel.reportAll(); break;
                case "7": cancelBooking(); break;
                case "0": System.out.println("Bye."); return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n=== Hotel Menu ===");
        System.out.println("1. Booking");
        System.out.println("2. Check-in");
        System.out.println("3. Check-out");
        System.out.println("4. View available rooms");
        System.out.println("5. Changes to stay (extend/leave early/change room)");
        System.out.println("6. List all bookings");
        System.out.println("7. Cancel booking");
        System.out.println("0. Exit");
        System.out.print("Choice: ");
    }

    private static RoomType chooseType() {
        System.out.println("Room types:");
        System.out.println("1. Standard 1BR ($100)");
        System.out.println("2. Standard 2BR ($200)");
        System.out.println("3. Standard 3BR ($300)");
        System.out.print("Choose: ");
        String t = scanner.nextLine().trim();
        switch (t) {
            case "1": return RoomType.Standard_1_Bed;
            case "2": return RoomType.Standard_2_Bed;
            case "3": return RoomType.Standard_3_Bed;
            default: System.out.println("Invalid."); return null;
        }
    }

    private static void booking() {
        RoomType type = chooseType();
        if (type == null) return;
        LocalDate in = LocalDate.of(2025,1,1);
        readFutureDate(in);
        int nights = readInt("Enter number of nights: ");
        LocalDate out = in.plusDays(nights);

        System.out.print("Enter customer name: ");
        String name = scanner.nextLine();
        String phone;
        do {
            phone = readPhone("Enter phone (10 digits only ): ");
            if (!(phone.length()== 10)){
                System.out.println("Enter phone number again");
            }
        }while (!(phone.length() == 10));
        // if multiple same name bookings exist, phone required at check-in; here we require phone for uniqueness
        Customer cust = new Customer(name, phone);
        Booking a = new Booking(cust,in, out);
        Optional<Booking> ob = hotel.add(a, type);
        if (ob.isPresent()) {
            Booking b = ob.get();
            System.out.println("Booked: " + b);
        } else {
            System.out.println("No available rooms for that type/dates.");
        }
    }
    public static LocalDate readFutureDate(LocalDate d) {
        d = readDate("Enter check-in date (yyyy-MM-dd): ");
        if (!isValidFutureDate(d)) {
            System.out.println("Invalid. Try again.");
            return readFutureDate(d);  // recursion instead of loop
        }
        return d;
    }

    private static boolean isValidFutureDate(LocalDate date) {
        return date.isAfter(LocalDate.now());
    }


    private static void checkIn() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        LocalDate checkInDate = readDate("Enter check-in date (yyyy-MM-dd): ");

        boolean ok = hotel.checkIn(name, phone, checkInDate); // simplified
        if (!ok) {
            // message already printed in Hotel.checkIn
        }
    }


    private static void checkOut() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        LocalDate checkOutDate = readDate("Enter check-out date (yyyy-MM-dd): "); // <-- added
        if (checkOutDate.isBefore(hotel.getStart(name, phone))) {
            System.out.println("Invalid date. Check-out cannot be before check-in.");
            return;
        }
        LocalTime t = readTime("Enter actual checkout time (HH:mm) or press Enter for current time: ");
        if (t == null) t = LocalTime.now();

        boolean ok = hotel.checkOut(name, phone, checkOutDate, t); // <-- pass checkOutDate
        if (!ok) System.out.println("Check-out failed.");
    }


    private static void cancelBooking(){
        System.out.print("Name on booking: ");
        String name = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        Booking b = hotel.contains(name, phone);
        hotel.remove(b);
    }

    private static void viewAvailable() {
        RoomType type = chooseType();
        if (type == null) return;
        LocalDate in = readDate("Enter check-in date (yyyy-MM-dd): ");
        int nights = readInt("Enter number of nights: ");
        LocalDate out = in.plusDays(nights);
        List<Room> avail = hotel.availableRooms(type, in, out);
        if (avail.isEmpty()) System.out.println("No available rooms.");
        else {
            System.out.println("Available rooms:");
            avail.forEach(r -> System.out.println(r));
        }
    }

    private static void changes() {
        System.out.print("Name on booking: ");
        String name = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        Optional<Booking> ob = hotel.findBooking(name, phone);
        if (!ob.isPresent()) { System.out.println("Booking not found."); return; }
        Booking b = ob.get();
        System.out.println("Found: " + b);
        System.out.println("1. Extend stay");
        System.out.println("2. Leave early (shorten)");
        System.out.println("3. Change room type");
        System.out.print("Choice: ");
        String opt = scanner.nextLine().trim();
        switch (opt) {
            case "1":
                int extra = readInt("Extra nights to add: ");
                hotel.extendBooking(b, extra);
                break;
            case "2":
                int reduce = readInt("Nights to reduce: ");
                hotel.reduceBooking(b, reduce);
                break;
            case "3":
                RoomType newType = chooseType();
                if (newType != null) hotel.changeRoomType(b, newType);
                break;
            default:
                System.out.println("Invalid.");
        }
    }

    // ---------- helpers ----------
    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            try {
                return LocalDate.parse(s);
            } catch (Exception e) {
                System.out.println("Invalid date format. Use yyyy-MM-dd.");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v <= 0) { System.out.println("Enter a positive number."); continue; }
                return v;
            } catch (Exception e) {
                System.out.println("Invalid number.");
            }
        }
    }

    private static String readPhone(String prompt) {
        while (true) {
            System.out.print(prompt);
            String p = scanner.nextLine().trim();
            if (p.matches("\\d{7,15}")) return p; // allow 7-15 digits
            System.out.println("Phone must be digits only (7-15 digits).");
        }
    }

    // returns null if user presses Enter
    private static LocalTime readTime(String prompt) {
        System.out.print(prompt);
        String s = scanner.nextLine().trim();
        if (s.isEmpty()) return null;
        try {
            return LocalTime.parse(s);
        } catch (Exception e) {
            System.out.println("Invalid time format. Use HH:mm.");
            return readTime(prompt);
        }
    }
}
