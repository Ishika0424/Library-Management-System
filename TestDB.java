import java.sql.Connection;
import java.sql.DriverManager;

public class TestDB {
    public static void main(String[] args) {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/smart_library_db",
                "root",
                "Rtyui@3456"
            );

            System.out.println("✅ Connection Successful");

        } catch (Exception e) {

            System.out.println("❌ Connection Failed");
            System.out.println(e.getMessage());
        }
    }
}