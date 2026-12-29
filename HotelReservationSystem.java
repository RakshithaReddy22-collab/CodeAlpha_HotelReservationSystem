import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;

public class HotelReservationSystem {

    static class Room {
        int number;
        String category;
        double price;

        Room(int number, String category, double price) {
            this.number = number;
            this.category = category;
            this.price = price;
        }
    }

    static class Booking {
        int id;
        String guest;
        int roomNumber;
        int nights;
        double amount;
        String payment;
        LocalDate checkIn;

        Booking(int id, String guest, int roomNumber, int nights, double amount, String payment,
                LocalDate checkIn) {
            this.id = id;
            this.guest = guest;
            this.roomNumber = roomNumber;
            this.nights = nights;
            this.amount = amount;
            this.payment = payment;
            this.checkIn = checkIn;
        }

        LocalDate checkOut() {
            return checkIn.plusDays(nights);
        }

        String toLine() {
            return id + "," + guest + "," + roomNumber + "," + nights + "," + amount + "," + payment + "," + checkIn;
        }

        static Booking fromLine(String line) {
            String[] p = line.split(",");
            return new Booking(Integer.parseInt(p[0]), p[1], Integer.parseInt(p[2]),
                    Integer.parseInt(p[3]), Double.parseDouble(p[4]), p[5],
                    p.length > 6 ? LocalDate.parse(p[6]) : LocalDate.now());
        }
    }

    static final String FILE = "bookings.csv";
    // Accepts both 2027-1-5 and 2027-01-05.
    static final DateTimeFormatter INPUT_DATE = DateTimeFormatter.ofPattern("yyyy-M-d");
    static List<Room> rooms = new ArrayList<>();
    static List<Booking> bookings = new ArrayList<>();

    static JFrame frame;
    static JPanel roomPanel;
    static JComboBox<String> filter;
    static DefaultTableModel model;
    static JTable table;
    static JLabel summary;

    static final Color NAVY = new Color(25, 42, 86);
    static final Color GREEN = new Color(212, 242, 219);
    static final Color RED = new Color(250, 218, 218);

    public static void main(String[] args) {
        addRooms();
        loadBookings();
        SwingUtilities.invokeLater(HotelReservationSystem::createWindow);
    }

    static void createWindow() {
        frame = new JFrame("Hotel Reservation System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(850, 620);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(NAVY);
        top.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel title = new JLabel("Hotel Reservation System");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        summary = new JLabel();
        summary.setForeground(Color.WHITE);
        top.add(title, BorderLayout.WEST);
        top.add(summary, BorderLayout.EAST);
        frame.add(top, BorderLayout.NORTH);

        filter = new JComboBox<>(new String[]{"All", "Standard", "Deluxe", "Suite"});
        filter.addActionListener(e -> refresh());
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Category:"));
        search.add(filter);
        search.add(new JLabel("Click any room to book your dates"));

        JButton calendar = new JButton("14-Day Calendar");
        calendar.addActionListener(e -> showCalendar());
        search.add(calendar);

        roomPanel = new JPanel(new GridLayout(0, 5, 10, 10));
        JPanel middle = new JPanel(new BorderLayout(5, 5));
        middle.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        middle.add(search, BorderLayout.NORTH);
        middle.add(roomPanel, BorderLayout.CENTER);
        frame.add(middle, BorderLayout.CENTER);

        model = new DefaultTableModel(
                new String[]{"Booking ID", "Guest", "Room", "Check-in", "Check-out", "Nights", "Amount (Rs.)", "Payment"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(800, 170));

        JButton view = new JButton("View Details");
        view.addActionListener(e -> viewBooking());
        JButton cancel = new JButton("Cancel Reservation");
        cancel.addActionListener(e -> cancelBooking());
        JPanel buttons = new JPanel();
        buttons.add(view);
        JButton receipt = new JButton("Save Receipt");
        receipt.addActionListener(e -> saveReceipt());
        buttons.add(receipt);
        buttons.add(cancel);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createTitledBorder("Bookings"));
        bottom.add(scroll, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        frame.add(bottom, BorderLayout.SOUTH);

        refresh();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    static void addRooms() {
        for (int n = 101; n <= 104; n++) rooms.add(new Room(n, "Standard", 1500));
        for (int n = 201; n <= 203; n++) rooms.add(new Room(n, "Deluxe", 2500));
        for (int n = 301; n <= 302; n++) rooms.add(new Room(n, "Suite", 4500));
    }

    static Room findRoom(int number) {
        for (Room r : rooms)
            if (r.number == number) return r;
        return null;
    }

    // True if the room has a booking that overlaps these dates.
    static boolean isBooked(int roomNumber, LocalDate from, LocalDate to) {
        for (Booking b : bookings)
            if (b.roomNumber == roomNumber && from.isBefore(b.checkOut()) && to.isAfter(b.checkIn))
                return true;
        return false;
    }

    static void refresh() {
        roomPanel.removeAll();
        String type = (String) filter.getSelectedItem();
        for (Room r : rooms) {
            if (!type.equals("All") && !r.category.equals(type)) continue;
            boolean booked = isBooked(r.number, LocalDate.now(), LocalDate.now().plusDays(1));
            JButton card = new JButton("<html><center><b>Room " + r.number + "</b><br>" + r.category
                    + "<br>Rs." + (int) r.price + "<br>" + (booked ? "Booked today" : "Free today")
                    + "</center></html>");
            card.setBackground(booked ? RED : GREEN);
            card.setOpaque(true);
            card.setFocusPainted(false);
            card.addActionListener(e -> bookRoom(r));
            roomPanel.add(card);
        }
        roomPanel.revalidate();
        roomPanel.repaint();

        model.setRowCount(0);
        double total = 0;
        for (Booking b : bookings) {
            model.addRow(new Object[]{b.id, b.guest, b.roomNumber, b.checkIn, b.checkOut(), b.nights, (int) b.amount, b.payment});
            total += b.amount;
        }
        summary.setText("Bookings: " + bookings.size()
                + "   |   Earnings: Rs." + (int) total);
    }

    // Shows every room for the next 14 days: green = free, red = booked.
    static void showCalendar() {
        LocalDate today = LocalDate.now();
        JPanel grid = new JPanel(new GridLayout(rooms.size() + 1, 15, 2, 2));
        grid.add(new JLabel("Room"));
        for (int d = 0; d < 14; d++) {
            LocalDate day = today.plusDays(d);
            grid.add(new JLabel(day.getDayOfMonth() + "/" + day.getMonthValue(), SwingConstants.CENTER));
        }
        for (Room r : rooms) {
            String type = r.category.equals("Standard") ? "Std" : r.category.equals("Deluxe") ? "Dlx" : "Ste";
            grid.add(new JLabel(r.number + " " + type));
            for (int d = 0; d < 14; d++) {
                LocalDate day = today.plusDays(d);
                boolean booked = isBooked(r.number, day, day.plusDays(1));
                JLabel cell = new JLabel(booked ? "X" : "", SwingConstants.CENTER);
                cell.setOpaque(true);
                cell.setBackground(booked ? new Color(231, 111, 111) : new Color(168, 224, 180));
                cell.setToolTipText("Room " + r.number + " on " + day + (booked ? ": booked" : ": free"));
                grid.add(cell);
            }
        }
        grid.setPreferredSize(new Dimension(900, 320));
        JOptionPane.showMessageDialog(frame, grid, "Availability Calendar", JOptionPane.PLAIN_MESSAGE);
    }

    static void message(String text) {
        JOptionPane.showMessageDialog(frame, text);
    }

    static void bookRoom(Room room) {
        JTextField name = new JTextField();
        JTextField in = new JTextField(LocalDate.now().toString());
        JTextField out = new JTextField(LocalDate.now().plusDays(1).toString());
        JComboBox<String> method = new JComboBox<>(new String[]{"UPI", "Card", "Cash"});
        Object[] form = {"Guest name:", name, "Check-in (YYYY-MM-DD):", in, "Check-out (YYYY-MM-DD):", out, "Payment method:", method};

        int ok = JOptionPane.showConfirmDialog(frame, form, "Book Room " + room.number,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        String guest = name.getText().replace(",", " ").trim();
        if (guest.isEmpty()) {
            message("Name cannot be empty.");
            return;
        }

        LocalDate from;
        LocalDate to;
        try {
            from = LocalDate.parse(in.getText().trim(), INPUT_DATE);
            to = LocalDate.parse(out.getText().trim(), INPUT_DATE);
        } catch (DateTimeParseException e) {
            message("Enter dates like 2027-01-05.");
            return;
        }
        long days = ChronoUnit.DAYS.between(from, to);
        if (from.isBefore(LocalDate.now()) || days < 1 || days > 30) {
            message("Check-in cannot be in the past, and the stay must be 1 to 30 nights.");
            return;
        }
        if (isBooked(room.number, from, to)) {
            message("Room " + room.number + " is already booked for these dates.");
            return;
        }
        int count = (int) days;
        double amount = room.price * count;

        // Payment simulation only. No real money or card details are used.
        int pay = JOptionPane.showConfirmDialog(frame,
                "Pay Rs." + (int) amount + " by " + method.getSelectedItem() + "? (simulation)",
                "Payment", JOptionPane.YES_NO_OPTION);
        if (pay != JOptionPane.YES_OPTION) {
            message("Payment cancelled. Room not booked.");
            return;
        }

        int id = 1001;
        for (Booking b : bookings)
            if (b.id >= id) id = b.id + 1;

        bookings.add(new Booking(id, guest, room.number, count, amount, (String) method.getSelectedItem(), from));
        saveBookings();
        refresh();
        message("Booking confirmed! Your booking ID is " + id);
    }

    static Booking selectedBooking() {
        int row = table.getSelectedRow();
        if (row < 0) {
            message("Select a booking in the table first.");
            return null;
        }
        return bookings.get(row);
    }

    static void viewBooking() {
        Booking b = selectedBooking();
        if (b == null) return;
        message("Booking ID: " + b.id + "\nGuest: " + b.guest + "\nRoom: " + b.roomNumber
                + " (" + findRoom(b.roomNumber).category + ")\nCheck-in: " + b.checkIn + "\nCheck-out: " + b.checkOut()
                + "\nNights: " + b.nights
                + "\nAmount: Rs." + (int) b.amount + " (" + b.payment + ")");
    }

    static void cancelBooking() {
        Booking b = selectedBooking();
        if (b == null) return;
        int ok = JOptionPane.showConfirmDialog(frame, "Cancel booking " + b.id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        bookings.remove(b);
        saveBookings();
        refresh();
    }

    static void saveReceipt() {
        Booking b = selectedBooking();
        if (b == null) return;
        String file = "receipt_" + b.id + ".txt";
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.println("========== HOTEL RECEIPT ==========");
            out.println("Booking ID : " + b.id);
            out.println("Guest      : " + b.guest);
            out.println("Room       : " + b.roomNumber + " (" + findRoom(b.roomNumber).category + ")");
            out.println("Check-in   : " + b.checkIn);
            out.println("Check-out  : " + b.checkOut());
            out.println("Nights     : " + b.nights);
            out.println("Total      : Rs." + (int) b.amount);
            out.println("Payment    : " + b.payment + " (simulation)");
            out.println("===================================");
            message("Receipt saved as " + file);
        } catch (IOException e) {
            message("Could not save receipt: " + e.getMessage());
        }
    }

    static void saveBookings() {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE))) {
            for (Booking b : bookings) out.println(b.toLine());
        } catch (IOException e) {
            message("Could not save: " + e.getMessage());
        }
    }

    static void loadBookings() {
        File file = new File(FILE);
        if (!file.exists()) return;
        try (Scanner in = new Scanner(file)) {
            while (in.hasNextLine()) {
                String line = in.nextLine();
                if (!line.isEmpty()) bookings.add(Booking.fromLine(line));
            }
        } catch (IOException e) {
            System.out.println("Could not load: " + e.getMessage());
        }
    }
}