import javax.swing.*;

public class TestDashboardPanels {
    public static void main(String[] args) {
        System.out.println("Testing panels...");
        
        try {
            System.out.println("1. Testing DashboardOverviewPanel...");
            new DashboardOverviewPanel();
            System.out.println("   Success.");
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            System.out.println("2. Testing ManageLibrariansPanel...");
            new ManageLibrariansPanel();
            System.out.println("   Success.");
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            System.out.println("3. Testing UserManagementPanel...");
            new UserManagementPanel();
            System.out.println("   Success.");
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            System.out.println("4. Testing FineManagementPanel...");
            new FineManagementPanel();
            System.out.println("   Success.");
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            System.out.println("5. Testing ReportsPanel...");
            new ReportsPanel();
            System.out.println("   Success.");
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Finished testing panels.");
        System.exit(0);
    }
}
