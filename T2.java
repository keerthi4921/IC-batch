import java.sql.*;
import java.util.Scanner;
public class T2 {
    static void displayBills(PreparedStatement ps)
            throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(
                    rs.getInt("bill_id") + " | " +
                    rs.getString("customer_name") + " | " +
                    rs.getInt("units_consumed") + " | " +
                    rs.getDouble("amount") + " | " +
                    rs.getString("payment_status")
                );
            }
            if (!found) {
                System.out.println("No bills found.");
            }
        }
    }
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/clg";
        String user = "root";
        String password = "mysql@123";
        try (Connection con = DriverManager.getConnection(
                url, user, password);
            Scanner sc = new Scanner(System.in)) {
            System.out.println("Database connected successfully");
            while (true) {
                System.out.println("\n--- ELECTRICITY BILL MENU ---");
                System.out.println("1. Insert bill");
                System.out.println("2. Display all bills");
                System.out.println("3. Search bill by ID");
                System.out.println("4. Display unpaid bills");
                System.out.println("5. Customers consuming above 200 units");
                System.out.println("6. Update payment status");
                System.out.println("7. Total unpaid amount");
                System.out.println("8. Exit");
                System.out.print("Enter choice: ");
                int choice = Integer.parseInt(sc.nextLine());
                switch (choice) {
                    case 1: {
                        System.out.print("Enter bill ID: ");
                        int id = Integer.parseInt(sc.nextLine());
                        System.out.print("Enter customer name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter units consumed: ");
                        int units = Integer.parseInt(sc.nextLine());
                        System.out.print("Enter amount: ");
                        double amount = Double.parseDouble(sc.nextLine());
                        String sql = "INSERT INTO electricity_bills " +
                            "VALUES (?, ?, ?, ?, ?)";
                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            ps.setInt(1, id);
                            ps.setString(2, name);
                            ps.setInt(3, units);
                            ps.setDouble(4, amount);
                            ps.setString(5, "Unpaid");

                            int rows = ps.executeUpdate();
                            System.out.println(rows + " bill inserted");
                        }
                        break;
                    }
                    case 2: {
                        String sql = "SELECT * FROM electricity_bills";
                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            displayBills(ps);
                        }
                        break;
                    }
                    case 3: {
                        System.out.print("Enter bill ID: ");
                        int id = Integer.parseInt(sc.nextLine());
                        String sql = "SELECT * FROM electricity_bills " +
                                        "WHERE bill_id = ?";
                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            ps.setInt(1, id);
                            displayBills(ps);
                        }
                        break;
                    }
                    case 4: {
                        String sql = "SELECT * FROM electricity_bills " +
                                "WHERE payment_status = ?";
                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            ps.setString(1, "Unpaid");
                            displayBills(ps);
                        }
                        break;
                    }
                    case 5: {
                        String sql = "SELECT * FROM electricity_bills " +
                                    "WHERE units_consumed > ?";
                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            ps.setInt(1, 200);
                            displayBills(ps);
                        }
                        break;
                    }
                    case 6: {
                        System.out.print("Enter bill ID: ");
                        int id = Integer.parseInt(sc.nextLine());
                        String sql = "UPDATE electricity_bills " +
                                    "SET payment_status = ? " +
                                    "WHERE bill_id = ?";
                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            ps.setString(1, "Paid");
                            ps.setInt(2, id);
                            int rows = ps.executeUpdate();
                            if (rows > 0) {
                                System.out.println("Payment status updated");
                            } else {
                                System.out.println("Bill ID not found");
                            }
                        }
                        break;
                    }
                    case 7: {
                        String sql = "SELECT SUM(amount) AS total " +
                                     "FROM electricity_bills " +
                                     "WHERE payment_status = ?";
                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            ps.setString(1, "Unpaid");
                            try (ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    System.out.println(
                                        "Total unpaid amount: " +
                                        rs.getDouble("total")
                                    );
                                }
                            }
                        }
                        break;
                    }
                    case 8:
                        System.out.println("Connection closed");
                        return;
                    default:
                        System.out.println("Invalid choice");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
}