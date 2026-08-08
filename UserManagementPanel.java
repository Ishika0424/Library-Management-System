import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class UserManagementPanel extends JPanel {
    private JTable userTable;
    private DefaultTableModel model;

    public UserManagementPanel() {
        setLayout(new BorderLayout());

        model = new DefaultTableModel();
        userTable = new JTable(model);
        model.setColumnIdentifiers(new String[]{"User ID", "Username", "Role", "Email", "Phone", "Active", "Toggle Active"});

        JScrollPane scrollPane = new JScrollPane(userTable);
        add(scrollPane, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadUsers());
        add(refreshBtn, BorderLayout.SOUTH);

        loadUsers();
    }

    private void loadUsers() {
        model.setRowCount(0); // Clear table
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_library_db", "root", "Rtyui@3456")) {
            String query = "SELECT user_id, username, role, email, phone, is_active FROM users";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int userId = rs.getInt("user_id");
                String username = rs.getString("username");
                String role = rs.getString("role");
                String email = rs.getString("email");
                String phone = rs.getString("phone");
                boolean isActive = rs.getBoolean("is_active");

                JButton toggleBtn = new JButton(isActive ? "Deactivate" : "Activate");
                toggleBtn.addActionListener(e -> toggleActiveStatus(userId, !isActive));
                
                model.addRow(new Object[]{userId, username, role, email, phone, isActive ? "Yes" : "No", toggleBtn});
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading users: " + e.getMessage());
        }
    }

    private void toggleActiveStatus(int userId, boolean newStatus) {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_library_db", "root", "Rtyui@3456")) {
            String query = "UPDATE users SET is_active = ? WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setBoolean(1, newStatus);
            stmt.setInt(2, userId);
            int updated = stmt.executeUpdate();

            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "User status updated.");
                loadUsers(); // Refresh table
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating status: " + e.getMessage());
        }
    }
}
