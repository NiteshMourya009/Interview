//import java.sql.*;
//import java.util.*;
//
//public class FoodDelivery {
//
//    public static void main(String[] args) {
//        // ✅ Change URL, user, and password for MySQL
//        DatabaseManager dbManager = new DatabaseManager(
//                "jdbc:mysql://localhost:3306/fooddelivery",
//                "root",       // your MySQL username
//                "Nitesh009@" // your MySQL password
//        );
//        dbManager.initializeDatabase();
//
//        Scanner scanner = new Scanner(System.in);
//
//        // Example input: "6,2"
//        String nmLine = scanner.nextLine();
//        String[] nm = nmLine.split(",");
//        int N = Integer.parseInt(nm[0].trim());
//        int M = Integer.parseInt(nm[1].trim());
//
//        dbManager.setupDrivers(M);
//
//        for (int i = 0; i < N; i++) {
//            String orderLine = scanner.nextLine(); // Example: "1,10"
//            String[] orderDetails = orderLine.split(",");
//            int orderTime = Integer.parseInt(orderDetails[0].trim());
//            int travelTime = Integer.parseInt(orderDetails[1].trim());
//
//            dbManager.processCustomerOrder(i + 1, orderTime, travelTime);
//        }
//
//        scanner.close();
//        dbManager.closeConnection();
//    }
//}
//
//class DatabaseManager {
//    private String url;
//    private String username;
//    private String password;
//    private Connection connection;
//
//    public DatabaseManager(String url, String username, String password) {
//        this.url = url;
//        this.username = username;
//        this.password = password;
//    }
//
//    public void initializeDatabase() {
//        try {
//            Class.forName("com.mysql.cj.jdbc.Driver"); // Load MySQL JDBC driver
//            connection = DriverManager.getConnection(url, username, password);
//            createTables();
//            System.out.println("✅ Connected to MySQL database successfully.");
//        } catch (Exception e) {
//            System.err.println("❌ Database connection failed: " + e.getMessage());
//        }
//    }
//
//    private void createTables() throws SQLException {
//        Statement statement = connection.createStatement();
//
//        String createDriversTableSQL = "CREATE TABLE IF NOT EXISTS Drivers (" +
//                "driver_id INT PRIMARY KEY," +
//                "next_available_time INT DEFAULT 0)";
//
//        String createCustomersTableSQL = "CREATE TABLE IF NOT EXISTS Customers (" +
//                "customer_id INT PRIMARY KEY," +
//                "order_time INT," +
//                "travel_time INT)";
//
//        String createDeliveriesTableSQL = "CREATE TABLE IF NOT EXISTS Deliveries (" +
//                "delivery_id INT AUTO_INCREMENT PRIMARY KEY," +
//                "customer_id INT," +
//                "driver_id INT," +
//                "status VARCHAR(50)," +
//                "assignment_time INT," +
//                "delivery_completion_time INT," +
//                "FOREIGN KEY (customer_id) REFERENCES Customers(customer_id)," +
//                "FOREIGN KEY (driver_id) REFERENCES Drivers(driver_id))";
//
//        statement.execute(createDriversTableSQL);
//        statement.execute(createCustomersTableSQL);
//        statement.execute(createDeliveriesTableSQL);
//
//        statement.close();
//    }
//
//    public void setupDrivers(int numberOfDrivers) {
//        try (Statement stmt = connection.createStatement()) {
//            stmt.execute("DELETE FROM Deliveries");
//            stmt.execute("DELETE FROM Customers");
//            stmt.execute("DELETE FROM Drivers");
//
//            String insertDriverSQL = "INSERT INTO Drivers (driver_id, next_available_time) VALUES (?, 0)";
//            try (PreparedStatement pstmt = connection.prepareStatement(insertDriverSQL)) {
//                for (int i = 1; i <= numberOfDrivers; i++) {
//                    pstmt.setInt(1, i);
//                    pstmt.executeUpdate();
//                }
//            }
//            System.out.println("✅ " + numberOfDrivers + " drivers initialized in MySQL.");
//        } catch (SQLException e) {
//            System.err.println("❌ Error setting up drivers: " + e.getMessage());
//        }
//    }
//
//    public void processCustomerOrder(int customerId, int orderTime, int travelTime) {
//        insertCustomer(customerId, orderTime, travelTime);
//
//        int assignedDriverId = -1;
//        try {
//            String selectDriverSQL = "SELECT driver_id, next_available_time FROM Drivers " +
//                    "WHERE next_available_time <= ? ORDER BY driver_id ASC LIMIT 1";
//            PreparedStatement selectDriverStmt = connection.prepareStatement(selectDriverSQL);
//            selectDriverStmt.setInt(1, orderTime);
//            ResultSet rs = selectDriverStmt.executeQuery();
//
//            if (rs.next()) {
//                assignedDriverId = rs.getInt("driver_id");
//                int newAvailabilityTime = orderTime + travelTime;
//
//                String updateDriverSQL = "UPDATE Drivers SET next_available_time = ? WHERE driver_id = ?";
//                PreparedStatement updateDriverStmt = connection.prepareStatement(updateDriverSQL);
//                updateDriverStmt.setInt(1, newAvailabilityTime);
//                updateDriverStmt.setInt(2, assignedDriverId);
//                updateDriverStmt.executeUpdate();
//                updateDriverStmt.close();
//
//                insertDelivery(customerId, assignedDriverId, "ASSIGNED", orderTime, newAvailabilityTime);
//                System.out.println("C" + customerId + " - D" + assignedDriverId);
//            } else {
//                insertDelivery(customerId, null, "NO_DRIVER", orderTime, null);
//                System.out.println("C" + customerId + " - No Food :-(");
//            }
//
//            rs.close();
//            selectDriverStmt.close();
//        } catch (SQLException e) {
//            System.err.println("❌ Error processing order C" + customerId + ": " + e.getMessage());
//        }
//    }
//
//    private void insertCustomer(int customerId, int orderTime, int travelTime) {
//        String insertCustomerSQL = "INSERT INTO Customers (customer_id, order_time, travel_time) VALUES (?, ?, ?)";
//        try (PreparedStatement pstmt = connection.prepareStatement(insertCustomerSQL)) {
//            pstmt.setInt(1, customerId);
//            pstmt.setInt(2, orderTime);
//            pstmt.setInt(3, travelTime);
//            pstmt.executeUpdate();
//        } catch (SQLException e) {
//            System.err.println("❌ Error inserting customer " + customerId + ": " + e.getMessage());
//        }
//    }
//
//    private void insertDelivery(Integer customerId, Integer driverId, String status, int assignmentTime, Integer completionTime) {
//        String insertDeliverySQL = "INSERT INTO Deliveries (customer_id, driver_id, status, assignment_time, delivery_completion_time) VALUES (?, ?, ?, ?, ?)";
//        try (PreparedStatement pstmt = connection.prepareStatement(insertDeliverySQL)) {
//            pstmt.setInt(1, customerId);
//            if (driverId != null) {
//                pstmt.setInt(2, driverId);
//            } else {
//                pstmt.setNull(2, java.sql.Types.INTEGER);
//            }
//            pstmt.setString(3, status);
//            pstmt.setInt(4, assignmentTime);
//            if (completionTime != null) {
//                pstmt.setInt(5, completionTime);
//            } else {
//                pstmt.setNull(5, java.sql.Types.INTEGER);
//            }
//            pstmt.executeUpdate();
//        } catch (SQLException e) {
//            System.err.println("❌ Error inserting delivery for customer " + customerId + ": " + e.getMessage());
//        }
//    }
//
//    public void closeConnection() {
//        try {
//            if (connection != null) {
//                connection.close();
//                System.out.println("✅ MySQL connection closed.");
//            }
//        } catch (SQLException e) {
//            System.err.println("❌ Error closing connection: " + e.getMessage());
//        }
//    }
//}

import java.sql.*;
import java.util.*;

public class FoodDelivery {

    public static void main(String[] args) {
        // ✅ Change URL, user, and password for MySQL
        DatabaseManager dbManager = new DatabaseManager(
                "jdbc:mysql://localhost:3306/fooddelivery",
                "root",       // your MySQL username
                "Nitesh009@" // your MySQL password
        );

        Scanner scanner = new Scanner(System.in);

        try {
            dbManager.initializeDatabase();

            // Example input: "6,2"
            String nmLine = scanner.nextLine();
            String[] nm = nmLine.split(",");
            int N = Integer.parseInt(nm[0].trim());
            int M = Integer.parseInt(nm[1].trim());

            dbManager.setupDrivers(M);

            for (int i = 0; i < N; i++) {
                String orderLine = scanner.nextLine(); // Example: "1,10"
                String[] orderDetails = orderLine.split(",");
                int orderTime = Integer.parseInt(orderDetails[0].trim());
                int travelTime = Integer.parseInt(orderDetails[1].trim());

                dbManager.processCustomerOrder(i + 1, orderTime, travelTime);
            }
        } catch (Exception e) {
            System.err.println("❌ An error occurred during program execution: " + e.getMessage());
        } finally {
            scanner.close();
            dbManager.closeConnection();
        }
    }
}

class DatabaseManager {
    private String url;
    private String username;
    private String password;
    private Connection connection;

    public DatabaseManager(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public void initializeDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Load MySQL JDBC driver
            connection = DriverManager.getConnection(url, username, password);
            createTables();
            System.out.println("✅ Connected to MySQL database successfully.");
        } catch (Exception e) {
            System.err.println("❌ Database connection failed: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        Statement statement = connection.createStatement();

        String createDriversTableSQL = "CREATE TABLE IF NOT EXISTS Drivers (" +
                "driver_id INT PRIMARY KEY," +
                "next_available_time INT DEFAULT 0)";

        String createCustomersTableSQL = "CREATE TABLE IF NOT EXISTS Customers (" +
                "customer_id INT PRIMARY KEY," +
                "order_time INT," +
                "travel_time INT)";

        String createDeliveriesTableSQL = "CREATE TABLE IF NOT EXISTS Deliveries (" +
                "delivery_id INT AUTO_INCREMENT PRIMARY KEY," +
                "customer_id INT," +
                "driver_id INT," +
                "status VARCHAR(50)," +
                "assignment_time INT," +
                "delivery_completion_time INT," +
                "FOREIGN KEY (customer_id) REFERENCES Customers(customer_id)," +
                "FOREIGN KEY (driver_id) REFERENCES Drivers(driver_id))";

        statement.execute(createDriversTableSQL);
        statement.execute(createCustomersTableSQL);
        statement.execute(createDeliveriesTableSQL);

        statement.close();
    }

    public void setupDrivers(int numberOfDrivers) {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM Deliveries");
            stmt.execute("DELETE FROM Customers");
            stmt.execute("DELETE FROM Drivers");

            String insertDriverSQL = "INSERT INTO Drivers (driver_id, next_available_time) VALUES (?, 0)";
            try (PreparedStatement pstmt = connection.prepareStatement(insertDriverSQL)) {
                for (int i = 1; i <= numberOfDrivers; i++) {
                    pstmt.setInt(1, i);
                    pstmt.executeUpdate();
                }
            }
            System.out.println("✅ " + numberOfDrivers + " drivers initialized in MySQL.");
        } catch (SQLException e) {
            System.err.println("❌ Error setting up drivers: " + e.getMessage());
        }
    }

    public void processCustomerOrder(int customerId, int orderTime, int travelTime) {
        insertCustomer(customerId, orderTime, travelTime);

        int assignedDriverId = -1;
        try {
            // Find the driver with the earliest next_available_time, prioritizing lower driver_id in case of a tie.
            String selectDriverSQL = "SELECT driver_id, next_available_time FROM Drivers " +
                    "ORDER BY next_available_time ASC, driver_id ASC LIMIT 1";
            PreparedStatement selectDriverStmt = connection.prepareStatement(selectDriverSQL);
            ResultSet rs = selectDriverStmt.executeQuery();

            if (rs.next()) {
                assignedDriverId = rs.getInt("driver_id");
                int driverAvailableTime = rs.getInt("next_available_time");

                // The new availability time is the max of when the driver is free and when the order is ready, plus travel time.
                int newAvailabilityTime = Math.max(driverAvailableTime, orderTime) + travelTime;

                String updateDriverSQL = "UPDATE Drivers SET next_available_time = ? WHERE driver_id = ?";
                PreparedStatement updateDriverStmt = connection.prepareStatement(updateDriverSQL);
                updateDriverStmt.setInt(1, newAvailabilityTime);
                updateDriverStmt.setInt(2, assignedDriverId);
                updateDriverStmt.executeUpdate();
                updateDriverStmt.close();

                insertDelivery(customerId, assignedDriverId, "ASSIGNED", orderTime, newAvailabilityTime);
                System.out.println("C" + customerId + " - D" + assignedDriverId);
            } else {
                insertDelivery(customerId, null, "NO_DRIVER", orderTime, null);
                System.out.println("C" + customerId + " - No Food :-(");
            }

            rs.close();
            selectDriverStmt.close();
        } catch (SQLException e) {
            System.err.println("❌ Error processing order C" + customerId + ": " + e.getMessage());
        }
    }

    private void insertCustomer(int customerId, int orderTime, int travelTime) {
        String insertCustomerSQL = "INSERT INTO Customers (customer_id, order_time, travel_time) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(insertCustomerSQL)) {
            pstmt.setInt(1, customerId);
            pstmt.setInt(2, orderTime);
            pstmt.setInt(3, travelTime);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ Error inserting customer " + customerId + ": " + e.getMessage());
        }
    }

    private void insertDelivery(Integer customerId, Integer driverId, String status, int assignmentTime, Integer completionTime) {
        String insertDeliverySQL = "INSERT INTO Deliveries (customer_id, driver_id, status, assignment_time, delivery_completion_time) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(insertDeliverySQL)) {
            pstmt.setInt(1, customerId);
            if (driverId != null) {
                pstmt.setInt(2, driverId);
            } else {
                pstmt.setNull(2, java.sql.Types.INTEGER);
            }
            pstmt.setString(3, status);
            pstmt.setInt(4, assignmentTime);
            if (completionTime != null) {
                pstmt.setInt(5, completionTime);
            } else {
                pstmt.setNull(5, java.sql.Types.INTEGER);
            }
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ Error inserting delivery for customer " + customerId + ": " + e.getMessage());
        }
    }

    public void closeConnection() {
        try {
            if (connection != null) {
                connection.close();
                System.out.println("✅ MySQL connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error closing connection: " + e.getMessage());
        }
    }
}}