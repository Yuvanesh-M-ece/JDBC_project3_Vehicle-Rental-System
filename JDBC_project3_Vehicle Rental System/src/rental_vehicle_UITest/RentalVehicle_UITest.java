package rental_vehicle_UITest;

import java.sql.*;
import java.util.Scanner;

public class RentalVehicle_UITest {

	    static final String URL = "jdbc:mysql://localhost:3306/vehicle_rental_db";
	    static final String USER = "root";  // your MySQL username
	    static final String PASSWORD = "root";  // your MySQL password

	    static Connection conn;
	    static Scanner sc = new Scanner(System.in);

	    public static void main(String[] args) {
	        try {
	            // Load driver and connect
	            Class.forName("com.mysql.cj.jdbc.Driver");
	            conn = DriverManager.getConnection(URL, USER, PASSWORD);
	            System.out.println("✅ Connected to Database!");

	            while (true) {
	                System.out.println("\n===== VEHICLE RENTAL MANAGEMENT SYSTEM =====");
	                System.out.println("1. Add Vehicle");
	                System.out.println("2. View Vehicles");
	                System.out.println("3. Register Customer");
	                System.out.println("4. Rent Vehicle");
	                System.out.println("5. Return Vehicle");
	                System.out.println("6. View Rental Records");
	                System.out.println("7. Exit");
	                System.out.print("Enter choice: ");

	                int choice = sc.nextInt();
	                switch (choice) {
	                    case 1: addVehicle(); break;
	                    case 2: viewVehicles(); break;
	                    case 3: registerCustomer(); break;
	                    case 4: rentVehicle(); break;
	                    case 5: returnVehicle(); break;
	                    case 6: viewRentals(); break;
	                    case 7:
	                        System.out.println("👋 Exiting... Thank you!");
	                        conn.close();
	                        System.exit(0);
	                    default:
	                        System.out.println("❌ Invalid choice!");
	                }
	            }

	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 1️⃣ Add a new vehicle
	    static void addVehicle() {
	        try {
	            sc.nextLine(); // clear buffer
	            System.out.print("Enter model name: ");
	            String model = sc.nextLine();
	            System.out.print("Enter type (Car/Bike/Truck): ");
	            String type = sc.nextLine();
	            System.out.print("Enter rent per day: ");
	            double rent = sc.nextDouble();

	            String query = "INSERT INTO vehicles(model, type, rent_per_day, available) VALUES(?, ?, ?, TRUE)";
	            PreparedStatement pst = conn.prepareStatement(query);
	            pst.setString(1, model);
	            pst.setString(2, type);
	            pst.setDouble(3, rent);
	            pst.executeUpdate();

	            System.out.println("🚘 Vehicle added successfully!");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 2️⃣ View all vehicles
	    static void viewVehicles() {
	        try {
	            String query = "SELECT * FROM vehicles";
	            Statement st = conn.createStatement();
	            ResultSet rs = st.executeQuery(query);

	            System.out.println("\n--- Vehicle List ---");
	            while (rs.next()) {
	                System.out.println("ID: " + rs.getInt("vehicle_id") +
	                        " | Model: " + rs.getString("model") +
	                        " | Type: " + rs.getString("type") +
	                        " | Rent/Day: " + rs.getDouble("rent_per_day") +
	                        " | Available: " + (rs.getBoolean("available") ? "✅" : "❌"));
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 3️⃣ Register a customer
	    static void registerCustomer() {
	        try {
	            sc.nextLine(); // clear buffer
	            System.out.print("Enter customer name: ");
	            String name = sc.nextLine();
	            System.out.print("Enter phone number: ");
	            String phone = sc.nextLine();

	            String query = "INSERT INTO customers(name, phone) VALUES(?, ?)";
	            PreparedStatement pst = conn.prepareStatement(query);
	            pst.setString(1, name);
	            pst.setString(2, phone);
	            pst.executeUpdate();

	            System.out.println("🧾 Customer registered successfully!");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 4️⃣ Rent a vehicle
	    static void rentVehicle() {
	        try {
	            System.out.print("Enter customer ID: ");
	            int customerId = sc.nextInt();
	            System.out.print("Enter vehicle ID: ");
	            int vehicleId = sc.nextInt();
	            System.out.print("Enter number of days: ");
	            int days = sc.nextInt();

	            // Check if vehicle is available
	            String checkQuery = "SELECT rent_per_day, available FROM vehicles WHERE vehicle_id = ?";
	            PreparedStatement checkPst = conn.prepareStatement(checkQuery);
	            checkPst.setInt(1, vehicleId);
	            ResultSet rs = checkPst.executeQuery();

	            if (rs.next()) {
	                boolean available = rs.getBoolean("available");
	                double rentPerDay = rs.getDouble("rent_per_day");

	                if (available) {
	                    double totalRent = rentPerDay * days;

	                    // Insert rental record
	                    String rentQuery = "INSERT INTO rentals(customer_id, vehicle_id, days, total_rent) VALUES(?, ?, ?, ?)";
	                    PreparedStatement rentPst = conn.prepareStatement(rentQuery);
	                    rentPst.setInt(1, customerId);
	                    rentPst.setInt(2, vehicleId);
	                    rentPst.setInt(3, days);
	                    rentPst.setDouble(4, totalRent);
	                    rentPst.executeUpdate();

	                    // Mark vehicle as unavailable
	                    String updateVehicle = "UPDATE vehicles SET available = FALSE WHERE vehicle_id = ?";
	                    PreparedStatement updatePst = conn.prepareStatement(updateVehicle);
	                    updatePst.setInt(1, vehicleId);
	                    updatePst.executeUpdate();

	                    System.out.println("✅ Vehicle rented successfully! Total Rent: $" + totalRent);
	                } else {
	                    System.out.println("❌ Vehicle not available!");
	                }
	            } else {
	                System.out.println("❌ Vehicle not found!");
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 5️⃣ Return a vehicle
	    static void returnVehicle() {
	        try {
	            System.out.print("Enter rental ID: ");
	            int rentalId = sc.nextInt();

	            // Find rental and vehicle
	            String query = "SELECT vehicle_id FROM rentals WHERE rental_id = ?";
	            PreparedStatement pst = conn.prepareStatement(query);
	            pst.setInt(1, rentalId);
	            ResultSet rs = pst.executeQuery();

	            if (rs.next()) {
	                int vehicleId = rs.getInt("vehicle_id");

	                // Mark vehicle as available
	                String update = "UPDATE vehicles SET available = TRUE WHERE vehicle_id = ?";
	                PreparedStatement upst = conn.prepareStatement(update);
	                upst.setInt(1, vehicleId);
	                upst.executeUpdate();

	                System.out.println("🚗 Vehicle returned successfully!");
	            } else {
	                System.out.println("❌ Rental record not found!");
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 6️⃣ View rental records
	    static void viewRentals() {
	        try {
	            String query = """
	                    SELECT r.rental_id, c.name AS customer, v.model AS vehicle, r.days, r.total_rent, r.rental_date
	                    FROM rentals r
	                    JOIN customers c ON r.customer_id = c.customer_id
	                    JOIN vehicles v ON r.vehicle_id = v.vehicle_id
	                    """;
	            Statement st = conn.createStatement();
	            ResultSet rs = st.executeQuery(query);

	            System.out.println("\n--- Rental Records ---");
	            while (rs.next()) {
	                System.out.println("Rental ID: " + rs.getInt("rental_id") +
	                        " | Customer: " + rs.getString("customer") +
	                        " | Vehicle: " + rs.getString("vehicle") +
	                        " | Days: " + rs.getInt("days") +
	                        " | Total Rent: $" + rs.getDouble("total_rent") +
	                        " | Date: " + rs.getTimestamp("rental_date"));
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	}



