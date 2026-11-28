import java.sql.*;
import java.util.Scanner;
import java.security.SecureRandom;
import java.security.MessageDigest;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

public class T6 {

    static String hashPassword(String password) throws Exception {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        byte[] hash = deriveHash(password, salt);

        return Base64.getEncoder().encodeToString(salt) + ":" +
               Base64.getEncoder().encodeToString(hash);
    }

    static byte[] deriveHash(String password, byte[] salt)
            throws Exception {
        PBEKeySpec spec = new PBEKeySpec(
            password.toCharArray(), salt, 600000, 256
        );

        try {
            return SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    static boolean verifyPassword(String password, String stored)
            throws Exception {
        String[] parts = stored.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        byte[] actual = deriveHash(password, salt);

        return MessageDigest.isEqual(expected, actual);
    }

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/clg";
        String dbUser = "root";
        String dbPassword = "mysql@123";

        try (Connection con = DriverManager.getConnection(
                url, dbUser, dbPassword);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("Database connected");

            while (true) {
                System.out.println("\n1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Enter choice: ");

                String choice = sc.nextLine();

                switch (choice) {
                    case "1": {
                        System.out.print("Enter username: ");
                        String username = sc.nextLine();

                        System.out.print("Enter password: ");
                        String password = sc.nextLine();

                        System.out.print("Enter email: ");
                        String email = sc.nextLine();

                        String sql = "INSERT INTO users " +
                            "(username, password, email) VALUES (?, ?, ?)";

                        try (PreparedStatement ps =
                                con.prepareStatement(sql)) {

                            ps.setString(1, username);
                            ps.setString(2, hashPassword(password));
                            ps.setString(3, email);

                            ps.executeUpdate();
                            System.out.println("Registration successful");
                        }
                        break;
                    }

                    case "2": {
                        System.out.print("Enter username: ");
                        String username = sc.nextLine();

                        System.out.print("Enter password: ");
                        String password = sc.nextLine();

                        String sql = "SELECT password FROM users " +
                                     "WHERE username = ?";

                        try (PreparedStatement ps =
                                con.prepareStatement(sql)) {

                            ps.setString(1, username);

                            try (ResultSet rs = ps.executeQuery()) {
                                if (rs.next() &&
                                    verifyPassword(
                                        password,
                                        rs.getString("password"))) {

                                    System.out.println("Login successful");
                                } else {
                                    System.out.println(
                                        "Invalid credentials"
                                    );
                                }
                            }
                        }
                        break;
                    }

                    case "3":
                        System.out.println("Program closed");
                        return;

                    default:
                        System.out.println("Invalid choice");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}