import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class PopulateData {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/smart_library_db";
        String user = "root";
        String password = "Rtyui@3456";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(url, user, password);
                 Statement stmt = conn.createStatement()) {
                
                System.out.println("Clearing existing data (if any)...");
                // Disable foreign key checks for clearing
                stmt.execute("SET FOREIGN_KEY_CHECKS = 0;");
                stmt.executeUpdate("TRUNCATE TABLE fines;");
                stmt.executeUpdate("TRUNCATE TABLE issued_books;");
                stmt.executeUpdate("TRUNCATE TABLE borrowed_books;");
                stmt.executeUpdate("TRUNCATE TABLE book_transactions;");
                stmt.executeUpdate("TRUNCATE TABLE book_requests;");
                stmt.executeUpdate("TRUNCATE TABLE book_reviews;");
                stmt.executeUpdate("TRUNCATE TABLE notifications;");
                stmt.executeUpdate("TRUNCATE TABLE students;");
                stmt.executeUpdate("TRUNCATE TABLE librarians;");
                stmt.executeUpdate("TRUNCATE TABLE books;");
                
                // Only delete our app users from the users table 
                // in case standard tables overlap
                try {
                     stmt.executeUpdate("DELETE FROM users WHERE role IS NOT NULL;");
                } catch(Exception e) {
                     stmt.executeUpdate("TRUNCATE TABLE users;");
                }
                stmt.execute("SET FOREIGN_KEY_CHECKS = 1;");
                
                System.out.println("Inserting Users...");
                stmt.executeUpdate("INSERT INTO users (user_id, username, password, role, email, is_active, phone) VALUES " +
                    "(1, 'admin1', 'admin123', 'Admin', 'admin@library.com', 1, '1234567890'), " +
                    "(2, 'librarian1', 'lib123', 'Librarian', 'lib1@library.com', 1, '0987654321'), " +
                    "(1001, 'john_doe', 'pass123', 'Student', 'john@student.edu', 1, '1112223333'), " +
                    "(1002, 'jane_smith', 'pass123', 'Student', 'jane@student.edu', 1, '4445556666');");

                System.out.println("Inserting Students...");
                stmt.executeUpdate("INSERT INTO students (student_id, username, department, year, user_id) VALUES " +
                    "(1001, 'John Doe', 'Computer Science', 2, 1001), " +
                    "(1002, 'Jane Smith', 'Electrical Eng', 3, 1002);");

                System.out.println("Inserting Librarians...");
                stmt.executeUpdate("INSERT INTO librarians (librarian_id, name, email, phone) VALUES " +
                    "(1, 'Alice Librarian', 'alice@library.com', '9998887777');");

                System.out.println("Inserting Books...");
                stmt.executeUpdate("INSERT INTO books (book_id, title, author, category, total_copies, available_copies, availability_status) VALUES " +
                    "(101, 'Introduction to Algorithms', 'Thomas H. Cormen', 'Computer Science', 5, 4, 'Available'), " +
                    "(102, 'Clean Code', 'Robert C. Martin', 'Software Engineering', 3, 2, 'Available'), " +
                    "(103, 'Head First Java', 'Kathy Sierra', 'Programming', 4, 3, 'Available'), " +
                    "(104, 'Design Patterns', 'Erich Gamma', 'Software Engineering', 2, 0, 'Not Available');");

                System.out.println("Inserting Issued/Borrowed Books...");
                // Note: using simple DATEs
                stmt.executeUpdate("INSERT INTO borrowed_books (transaction_id, student_id, book_id, issue_date, due_date, status) VALUES " +
                    "(1, 1001, 101, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'Issued'), " +
                    "(2, 1002, 102, DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'Issued');"); // Overdue

                stmt.executeUpdate("INSERT INTO issued_books (issue_id, book_id, student_id, issue_date, due_date) VALUES " +
                    "(1, 101, 1001, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 10 DAY)), " +
                    "(2, 102, 1002, DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY));");

                stmt.executeUpdate("INSERT INTO book_transactions (transaction_id, student_id, book_id, issue_date, due_date, status, fine_amount) VALUES " +
                    "(1, 1001, 101, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'Issued', 0), " +
                    "(2, 1002, 102, DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'Issued', 50);");

                System.out.println("Inserting Fines...");
                stmt.executeUpdate("INSERT INTO fines (fine_id, student_id, book_id, borrow_id, amount, paid) VALUES " +
                    "(1, 1002, 102, 2, 50.0, 0);");

                System.out.println("Inserting Notifications...");
                stmt.executeUpdate("INSERT INTO notifications (notification_id, user_id, title, message, status, type) VALUES " +
                    "(1, 1002, 'Book Overdue', 'Your book \"Clean Code\" is overdue! Please return to avoid further fines.', 'Unread', 'Alert');");

                System.out.println("✅ Database populated successfully with dummy data!");

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
