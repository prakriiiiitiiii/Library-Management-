import java.sql.*;
import java.util.Scanner;

public class LibraryManagement {

    static final String DB_URL = "jdbc:mysql://localhost:3306/librarydb";
    static final String USER = "root";     // your MySQL username
    static final String PASS = "2006";   // your MySQL password

    // Add new book
    public static void addBook(Connection conn, String title, String author) {
        try (PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO books (title, author) VALUES (?, ?)")) {

            pstmt.setString(1, title);
            pstmt.setString(2, author);
            int rows = pstmt.executeUpdate();
            System.out.println(rows + " book(s) added successfully!");

        } catch (SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
        }
    }

    // View all books
    public static void viewBooks(Connection conn) {
        String query = "SELECT * FROM books";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            System.out.println("\n--- Library Books ---");
            System.out.println("+----+-------------------------------+-----------------------+------------+");
            System.out.println("| ID | Title                         | Author                | Available  |");
            System.out.println("+----+-------------------------------+-----------------------+------------+");

            boolean found = false;
            while (rs.next()) {
                found = true;
                int id = rs.getInt("id");
                String title = rs.getString("title");
                String author = rs.getString("author");
                boolean available = rs.getBoolean("available");

                System.out.printf("| %-2d | %-29s | %-21s | %-10s |\n",
                        id, title, author, available ? "Yes" : "No");
            }

            if (!found)
                System.out.println("|        No books found in library.                                |");

            System.out.println("+----+-------------------------------+-----------------------+------------+");

        } catch (SQLException e) {
            System.out.println("Error displaying books: " + e.getMessage());
        }
    }

    // Issue a book
    public static void issueBook(Connection conn, int id) {
        try (PreparedStatement pstmt = conn.prepareStatement(
                "UPDATE books SET available = FALSE WHERE id = ? AND available = TRUE")) {

            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();

            if (rows > 0)
                System.out.println("Book issued successfully!");
            else
                System.out.println("Book not available or invalid ID.");

        } catch (SQLException e) {
            System.out.println("Error issuing book: " + e.getMessage());
        }
    }

    // Return a book
    public static void returnBook(Connection conn, int id) {
        try (PreparedStatement pstmt = conn.prepareStatement(
                "UPDATE books SET available = TRUE WHERE id = ? AND available = FALSE")) {

            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();

            if (rows > 0)
                System.out.println("Book returned successfully!");
            else
                System.out.println("Invalid book ID or book was not issued.");

        } catch (SQLException e) {
            System.out.println("Error returning book: " + e.getMessage());
        }
    }

    // Delete a book
    public static void deleteBook(Connection conn, int id) {
        try (PreparedStatement pstmt = conn.prepareStatement(
                "DELETE FROM books WHERE id = ?")) {

            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();

            if (rows > 0)
                System.out.println("Book deleted successfully!");
            else
                System.out.println("No book found with that ID.");

        } catch (SQLException e) {
            System.out.println("Error deleting book: " + e.getMessage());
        }
    }

    // Main method
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Connected to database successfully!");

            while (true) {
                System.out.println("\n=== Library Management System ===");
                System.out.println("1. Add Book");
                System.out.println("2. View Books");
                System.out.println("3. Issue Book");
                System.out.println("4. Return Book");
                System.out.println("5. Delete Book");
                System.out.println("6. Exit");
                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        System.out.print("Enter book title: ");
                        String title = sc.nextLine();
                        System.out.print("Enter author name: ");
                        String author = sc.nextLine();
                        addBook(conn, title, author);
                        break;

                    case 2:
                        viewBooks(conn);
                        break;

                    case 3:
                        System.out.print("Enter book ID to issue: ");
                        int issueId = sc.nextInt();
                        issueBook(conn, issueId);
                        break;

                    case 4:
                        System.out.print("Enter book ID to return: ");
                        int returnId = sc.nextInt();
                        returnBook(conn, returnId);
                        break;

                    case 5:
                        System.out.print("Enter book ID to delete: ");
                        int deleteId = sc.nextInt();
                        deleteBook(conn, deleteId);
                        break;

                    case 6:
                        System.out.println("Exiting program... Goodbye!");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid choice! Try again.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
