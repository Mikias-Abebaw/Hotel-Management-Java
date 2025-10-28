import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.InputMismatchException;

// --- 3. Main Class and Execution ---
public class HotelManagementSystem {

    // --- 1. Room Class (Nested) ---
    // Represents a single hotel room. Made static to be independent of outer class instance.
    private static class Room implements Serializable {
        private static final long serialVersionUID = 1L;
        private int roomNumber;
        private String roomType; // e.g., "Single", "Double", "Suite"
        private double price;
        private boolean isBooked;
        private String guestName;

        public Room(int number, String type, double price) {
            this.roomNumber = number;
            this.roomType = type;
            this.price = price;
            this.isBooked = false;
            this.guestName = "N/A";
        }

        // Getters
        public int getRoomNumber() { return roomNumber; }
        public double getPrice() { return price; }
        public boolean isBooked() { return isBooked; }

        // Setters / Actions
        public void book(String guestName) {
            this.isBooked = true;
            this.guestName = guestName;
        }

        public void checkOut() {
            this.isBooked = false;
            this.guestName = "N/A";
        }
        
        // Custom method to format room data for display
        public String getDisplayString() {
            return String.format("%-10s %-15s %-10.2f %-10s %-20s",
                roomNumber,
                roomType,
                price,
                isBooked ? "YES" : "NO",
                guestName
            );
        }

        @Override
        public String toString() {
            return roomNumber + "," + roomType + "," + price + "," + isBooked + "," + guestName;
        }

        // Static factory method to create a Room from a CSV string
        public static Room fromString(String line) {
            try {
                String[] parts = line.split(",");
                if (parts.length != 5) return null;

                int number = Integer.parseInt(parts[0].trim());
                String type = parts[1].trim();
                double price = Double.parseDouble(parts[2].trim());
                boolean booked = Boolean.parseBoolean(parts[3].trim());
                String guest = parts[4].trim();

                Room room = new Room(number, type, price);
                if (booked) {
                    room.book(guest);
                } else {
                    room.checkOut();
                }
                return room;

            } catch (Exception e) {
                System.err.println("Error parsing room data line: " + line);
                return null;
            }
        }
    }

    // --- 2. HotelManager Class (Nested) ---
    // Manages the collection of rooms and system operations. Made static and private.
    private static class HotelManager {
        private List<Room> rooms;
        private final String DATA_FILE = "hotel_rooms.txt";
        private Scanner scanner;

        public HotelManager() {
            this.rooms = new ArrayList<>();
            this.scanner = new Scanner(System.in);
            loadRooms(); // Load data on startup
        }

        // Helper to get a valid integer input
        private int getIntInput(String prompt) {
            while (true) {
                System.out.print(prompt);
                try {
                    int value = scanner.nextInt();
                    scanner.nextLine(); // Consume newline
                    return value;
                } catch (InputMismatchException e) {
                    System.out.println("❌ Invalid input. Please enter a number.");
                    scanner.nextLine(); // Consume invalid input
                }
            }
        }

        // Helper to get a valid double input
        private double getDoubleInput(String prompt) {
            while (true) {
                System.out.print(prompt);
                try {
                    double value = scanner.nextDouble();
                    scanner.nextLine(); // Consume newline
                    return value;
                } catch (InputMismatchException e) {
                    System.out.println("❌ Invalid input. Please enter a valid currency value.");
                    scanner.nextLine(); // Consume invalid input
                }
            }
        }

        // --- Core Functionality ---

        public void addRoom() {
            System.out.println("\n--- Add New Room ---");
            int number = getIntInput("Enter Room Number: ");

            // Check for duplicate room number
            if (findRoom(number) != null) {
                System.out.println("❌ Error: Room number " + number + " already exists.");
                return;
            }

            System.out.print("Enter Room Type (e.g., Single, Suite): ");
            String type = scanner.nextLine();
            
            double price = getDoubleInput("Enter Price per Night ($): ");

            rooms.add(new Room(number, type, price));
            System.out.println("\n✅ Room **" + number + "** added successfully.");
            saveRooms(); // Save immediately
        }

        public void viewAllRooms() {
            if (rooms.isEmpty()) {
                System.out.println("\n❌ No rooms registered yet.");
                return;
            }

            System.out.println("\n--- All Room Status ---\n");
            System.out.printf("%-10s %-15s %-10s %-10s %-20s\n", "Number", "Type", "Price", "Booked", "Guest Name");
            System.out.println("---------------------------------------------------------------");
            
            for (Room room : rooms) {
                System.out.println(room.getDisplayString());
            }
            System.out.println("---------------------------------------------------------------");
        }

        public void bookRoom() {
            int number = getIntInput("Enter Room Number to book: ");
            Room room = findRoom(number);

            if (room == null) {
                System.out.println("❌ Room " + number + " not found.");
                return;
            }

            if (room.isBooked()) {
                System.out.println("❌ Room " + number + " is already booked.");
                return;
            }

            System.out.print("Enter Guest Name for Room " + number + ": ");
            String guestName = scanner.nextLine();
            
            room.book(guestName);
            System.out.println("\n✅ Room **" + number + "** successfully booked for **" + guestName + "**.");
            saveRooms();
        }

        public void checkOutRoom() {
            int number = getIntInput("Enter Room Number to check out: ");
            Room room = findRoom(number);

            if (room == null) {
                System.out.println("❌ Room " + number + " not found.");
                return;
            }

            if (!room.isBooked()) {
                System.out.println("❌ Room " + number + " is already vacant.");
                return;
            }

            room.checkOut();
            System.out.println("\n✅ Room **" + number + "** successfully checked out. It is now vacant.");
            saveRooms();
        }

        // Helper method to find a room by number
        private Room findRoom(int number) {
            for (Room room : rooms) {
                if (room.getRoomNumber() == number) {
                    return room;
                }
            }
            return null;
        }

        // --- File Persistence ---

        // Save all rooms to a text file
        public void saveRooms() {
            try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
                for (Room room : rooms) {
                    writer.println(room.toString());
                }
            } catch (IOException e) {
                System.out.println("❌ Error saving data: " + e.getMessage());
            }
        }

        // Load rooms from the text file
        public void loadRooms() {
            rooms.clear();
            File file = new File(DATA_FILE);
            if (!file.exists()) {
                System.out.println("Info: Data file not found. Starting with empty hotel rooms list.");
                return;
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    Room room = Room.fromString(line);
                    if (room != null) {
                        rooms.add(room);
                    }
                }
                System.out.println("Info: Successfully loaded " + rooms.size() + " rooms from file.");
            } catch (IOException e) {
                System.out.println("❌ Error loading data: " + e.getMessage());
            }
        }
    }

    private static void displayMenu() {
        System.out.println("\n=======================================");
        System.out.println("  **HOTEL MANAGEMENT SYSTEM** MENU");
        System.out.println("=======================================");
        System.out.println("1. Add New Room");
        System.out.println("2. View All Rooms Status");
        System.out.println("3. Book a Room");
        System.out.println("4. Check Out a Room");
        System.out.println("5. Save & Exit");
        System.out.println("---------------------------------------");
        System.out.print("Enter your choice: ");
    }

    public static void main(String[] args) {
        HotelManager manager = new HotelManager();
        Scanner mainScanner = new Scanner(System.in);
        int choice = -1;

        do {
            displayMenu();

            try {
                choice = mainScanner.nextInt();
                mainScanner.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        manager.addRoom();
                        break;
                    case 2:
                        manager.viewAllRooms();
                        break;
                    case 3:
                        manager.bookRoom();
                        break;
                    case 4:
                        manager.checkOutRoom();
                        break;
                    case 5:
                        System.out.println("\nSaving data and exiting. Thank you! 👋");
                        manager.saveRooms(); // Ensure final save
                        break;
                    default:
                        System.out.println("\n❌ Invalid choice. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("\n❌ Invalid input. Please enter a number.");
                mainScanner.nextLine(); // Consume the bad input
                choice = -1; // Reset choice to stay in loop
            }

        } while (choice != 5);
        mainScanner.close();
    }
}