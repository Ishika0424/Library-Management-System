import java.sql.*;

public class DumpSchema {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/smart_library_db";
        String user = "root";
        String password = "Rtyui@3456";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(url, user, password)) {
                DatabaseMetaData metaData = conn.getMetaData();
                ResultSet tables = metaData.getTables(null, null, "%", new String[]{"TABLE"});

                while (tables.next()) {
                    String tableName = tables.getString("TABLE_NAME");
                    System.out.println("TABLE: " + tableName);
                    
                    ResultSet columns = metaData.getColumns(null, null, tableName, "%");
                    while (columns.next()) {
                        String columnName = columns.getString("COLUMN_NAME");
                        String columnType = columns.getString("TYPE_NAME");
                        int size = columns.getInt("COLUMN_SIZE");
                        System.out.println("  - " + columnName + " (" + columnType + "(" + size + "))");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
