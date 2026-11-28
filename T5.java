import java.sql.*;
import java.util.Scanner;

public class T5 {

    static void display(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(
                    rs.getInt("student_id") + " | " +
                    rs.getString("student_name") + " | " +
                    rs.getInt("total_classes") + " | " +
                    rs.getInt("attended_classes") + " | " +
                    rs.getDouble("attendance_percentage") + "%"
                );
            }

            if (!found) {
                System.out.println("No records found");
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
                System.out.println("\n--- ATTENDANCE MENU ---");
                System.out.println("1. Insert attendance");
                System.out.println("2. Display all records");
                System.out.println("3. Search by student ID");
                System.out.println("4. Calculate attendance percentage");
                System.out.println("5. Update after a new class");
                System.out.println("6. Attendance below 75%");
                System.out.println("7. Attendance above 90%");
                System.out.println("8. Exit");

                System.out.print("Enter choice: ");
                int choice = sc.nextInt();

                switch (choice) {

                    case 1: {
                        System.out.print("Attendance ID: ");
                        int aid = sc.nextInt();

                        System.out.print("Student ID: ");
                        int sid = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Student name: ");
                        String name = sc.nextLine();

                        System.out.print("Total classes: ");
                        int total = sc.nextInt();

                        System.out.print("Attended classes: ");
                        int attended = sc.nextInt();

                        if (total <= 0 || attended < 0 || attended > total) {
                            System.out.println("Invalid class counts");
                            break;
                        }

                        double percentage = attended * 100.0 / total;

                        String sql = "INSERT INTO attendance VALUES (?, ?, ?, ?, ?, ?)";

                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            ps.setInt(1, aid);
                            ps.setInt(2, sid);
                            ps.setString(3, name);
                            ps.setInt(4, total);
                            ps.setInt(5, attended);
                            ps.setDouble(6, percentage);
                            ps.executeUpdate();

                            System.out.println("Attendance inserted");
                        }
                        break;
                    }

                    case 2: {
                        String sql = "SELECT * FROM attendance";
                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            display(ps);
                        }
                        break;
                    }

                    case 3:
                    case 4: {
                        System.out.print("Enter student ID: ");
                        int sid = sc.nextInt();

                        String sql = "SELECT * FROM attendance WHERE student_id = ?";

                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            ps.setInt(1, sid);
                            display(ps);
                        }
                        break;
                    }

                    case 5: {
                        System.out.print("Enter student ID: ");
                        int sid = sc.nextInt();

                        System.out.print("Attended the new class? (1 = Yes, 0 = No): ");
                        int attended = sc.nextInt();

                        if (attended != 0 && attended != 1) {
                            System.out.println("Invalid input");
                            break;
                        }

                        String sql = "UPDATE attendance SET " +
                            "total_classes = total_classes + 1, " +
                            "attended_classes = attended_classes + ?, " +
                            "attendance_percentage = " +
                            "(attended_classes + ?) * 100.0 / (total_classes + 1) " +
                            "WHERE student_id = ?";

                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            ps.setInt(1, attended);
                            ps.setInt(2, attended);
                            ps.setInt(3, sid);

                            int rows = ps.executeUpdate();
                            System.out.println(rows > 0
                                ? "Attendance updated"
                                : "Student not found");
                        }
                        break;
                    }

                    case 6:
                    case 7: {
                        String sql = choice == 6
                            ? "SELECT * FROM attendance WHERE attendance_percentage < 75"
                            : "SELECT * FROM attendance WHERE attendance_percentage > 90";

                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            display(ps);
                        }
                        break;
                    }

                    case 8:
                        System.out.println("Program closed");
                        return;

                    default:
                        System.out.println("Invalid choice");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}