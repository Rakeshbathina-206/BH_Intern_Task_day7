package Jdbc;

import java.sql.*;
import java.util.Scanner;

public class Task6 {
    // Database connection details
	  static final String url = "jdbc:mysql://localhost:3306/testdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    static final String USER = "root";   // your MySQL username
    static final String PASSWORD = "Malli10810d@"; // your MySQL password

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish connection
            Connection con = DriverManager.getConnection(url, USER, PASSWORD);
            System.out.println(" Connected to MySQL Database!");

            while (true) {
                System.out.println("\n--- CRUD Menu ---");
                System.out.println("1. Insert User");
                System.out.println("2. View Users");
                System.out.println("3. Update User");
                System.out.println("4. Delete User");
                System.out.println("5. Exit");
                System.out.print("Choose option: ");
                int choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1: // Insert
                        System.out.print("Enter Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Email: ");
                        String email = sc.nextLine();

                        String insertSQL = "INSERT INTO users (name, email) VALUES (?, ?)";
                        PreparedStatement insertStmt = con.prepareStatement(insertSQL);
                        insertStmt.setString(1, name);
                        insertStmt.setString(2, email);
                        insertStmt.executeUpdate();
                        System.out.println("✅ User Inserted Successfully!");
                        break;

                    case 2: // Read
                        String selectSQL = "SELECT * FROM users";
                        Statement selectStmt = con.createStatement();
                        ResultSet rs = selectStmt.executeQuery(selectSQL);

                        System.out.println("\n--- Users List ---");
                        while (rs.next()) {
                            System.out.println(rs.getInt("id") + " | " +
                                               rs.getString("name") + " | " +
                                               rs.getString("email"));
                        }
                        rs.close();
                        break;

                    case 3: // Update
                        System.out.print("Enter User ID to Update: ");
                        int uid = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter New Name: ");
                        String newName = sc.nextLine();
                        System.out.print("Enter New Email: ");
                        String newEmail = sc.nextLine();

                        String updateSQL = "UPDATE users SET name=?, email=? WHERE id=?";
                        PreparedStatement updateStmt = con.prepareStatement(updateSQL);
                        updateStmt.setString(1, newName);
                        updateStmt.setString(2, newEmail);
                        updateStmt.setInt(3, uid);
                        int rowsUpdated = updateStmt.executeUpdate();
                        if (rowsUpdated > 0)
                            System.out.println(" User Updated Successfully!");
                        else
                            System.out.println(" User Not Found!");
                        break;

                    case 4: // Delete
                        System.out.print("Enter User ID to Delete: ");
                        int delId = sc.nextInt();

                        String deleteSQL = "DELETE FROM users WHERE id=?";
                        PreparedStatement deleteStmt = con.prepareStatement(deleteSQL);
                        deleteStmt.setInt(1, delId);
                        int rowsDeleted = deleteStmt.executeUpdate();
                        if (rowsDeleted > 0)
                            System.out.println(" User Deleted Successfully!");
                        else
                            System.out.println(" User Not Found!");
                        break;

                    case 5: // Exit
                        con.close();
                        System.out.println(" Connection Closed. Exiting...");
                        sc.close();
                        return;

                    default:
                        System.out.println(" Invalid Option. Try again.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
