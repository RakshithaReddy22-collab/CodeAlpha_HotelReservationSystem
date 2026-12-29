import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

// Console version. Uses the same rooms, rules and bookings.csv as the window version.
public class HotelConsole extends HotelReservationSystem {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        addRooms();
        loadBookings();

        while (true) {
            System.out.println("\n===== HOTEL RESERVATION SYSTEM =====");
            System.out.println("1. Search available rooms");
            System.out.println("2. Book a room");
            System.out.println("3. Cancel a reservation");
            System.out.println("4. View booking details");
            System.out.println("5. Exit");

            String choice = read("Enter choice: ");
            if (choice.equals("1")) search();
            else if (choice.equals("2")) book();
            else if (choice.equals("3")) cancel();
            else if (choice.equals("4")) view();
            else if (choice.equals("5")) return;
            else System.out.println("Please choose 1 to 5.");
        }
    }

    static String read(String text) {
        System.out.print(text);
        if (!sc.hasNextLine()) System.exit(0);
        return sc.nextLine().trim();
    }

    static int readNumber(String text) {
        while (true) {
            try {
                return Integer.parseInt(read(text));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    // Returns {check-in, check-out}, or null if the dates are not valid.
    static LocalDate[] readDates() {
        try {
            LocalDate from = LocalDate.parse(read("Check-in (YYYY-MM-DD): "), INPUT_DATE);
            LocalDate to = LocalDate.parse(read("Check-out (YYYY-MM-DD): "), INPUT_DATE);
            long nights = ChronoUnit.DAYS.between(from, to);
            if (!from.isBefore(LocalDate.now()) && nights >= 1 && nights <= 30)
                return new LocalDate[]{from, to};
            System.out.println("Check-in cannot be in the past, and the stay must be 1 to 30 nights.");
        } catch (DateTimeParseException e) {
            System.out.println("Enter dates like 2027-01-05.");
        }
        return null;
    }

    static void search() {
        String type = read("Category (1. All  2. Standard  3. Deluxe  4. Suite): ");
        String[] types = {"All", "Standard", "Deluxe", "Suite"};
        boolean valid = false;
        for (int i = 0; i < types.length; i++) {
            if (type.equals(String.valueOf(i + 1)) || type.equalsIgnoreCase(types[i])) {
                type = types[i];
                valid = true;
                break;
            }
        }
        if (!valid) {
            System.out.println("Please choose 1 to 4.");
            return;
        }
        LocalDate[] d = readDates();
        if (d == null) return;
        boolean found = false;
        for (Room r : rooms) {
            boolean match = type.equals("All") || r.category.equals(type);
            if (match && !isBooked(r.number, d[0], d[1])) {
                System.out.printf("%d  %-9s Rs.%.0f per night%n", r.number, r.category, r.price);
                found = true;
            }
        }
        if (!found) System.out.println("No rooms available.");
    }

    static void book() {
        String name = read("Guest name: ").replace(",", " ").trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        Room room = findRoom(readNumber("Room number: "));
        if (room == null) {
            System.out.println("Room does not exist.");
            return;
        }
        LocalDate[] d = readDates();
        if (d == null) return;
        if (isBooked(room.number, d[0], d[1])) {
            System.out.println("Room is already booked for these dates.");
            return;
        }

        int nights = (int) ChronoUnit.DAYS.between(d[0], d[1]);
        double amount = room.price * nights;

        // Payment simulation only. No real money or card details are used.
        System.out.printf("Amount to pay: Rs.%.0f%n", amount);
        int c = readNumber("1. UPI  2. Card  3. Cash  0. Cancel: ");
        if (c < 1 || c > 3) {
            System.out.println("Payment cancelled. Room not booked.");
            return;
        }
        String[] methods = {"UPI", "Card", "Cash"};

        int id = 1001;
        for (Booking b : bookings)
            if (b.id >= id) id = b.id + 1;

        bookings.add(new Booking(id, name, room.number, nights, amount, methods[c - 1], d[0]));
        saveBookings();
        System.out.println("Payment successful! Your booking ID is " + id);
    }

    static void cancel() {
        int id = readNumber("Booking ID to cancel: ");
        if (bookings.removeIf(b -> b.id == id)) {
            saveBookings();
            System.out.println("Reservation cancelled.");
        } else {
            System.out.println("Booking ID not found.");
        }
    }

    static void view() {
        if (bookings.isEmpty()) System.out.println("No bookings yet.");
        for (Booking b : bookings) {
            System.out.println("\nBooking ID : " + b.id);
            System.out.println("Guest      : " + b.guest);
            System.out.println("Room       : " + b.roomNumber + " (" + findRoom(b.roomNumber).category + ")");
            System.out.println("Check-in   : " + b.checkIn);
            System.out.println("Check-out  : " + b.checkOut());
            System.out.printf("Amount     : Rs.%.0f (%s)%n", b.amount, b.payment);
        }
    }
}