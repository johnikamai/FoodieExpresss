import database.DatabaseConnection;
import gui.LoginFrame;
import gui.UITheme;

import javax.swing.*;

/**
 * Main - entry point for the FoodieExpress Food Order Management System.
 *
 * Run this class to start the application.
 * Make sure you have:
 *  1. MySQL running and the food_order_db database created (see sql/setup.sql)
 *  2. mysql-connector-j JAR on the classpath
 */
public class Main {

    public static void main(String[] args) {
        // Apply look-and-feel before building any UI
        UITheme.applyLookAndFeel();

        // Verify DB connection at startup
        try {
            DatabaseConnection.getInstance().getConnection();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                "<html><b>Cannot connect to MySQL database!</b><br><br>"
                + "Please ensure:<br>"
                + "• MySQL is running on localhost:3306<br>"
                + "• The database 'food_order_db' exists<br>"
                + "• Username/password in DatabaseConnection.java are correct<br>"
                + "• You have run sql/setup.sql<br><br>"
                + "Error: " + ex.getMessage() + "</html>",
                "Database Connection Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Launch UI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));

        // Graceful shutdown - close DB connection on JVM exit
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            DatabaseConnection.getInstance().closeConnection();
            System.out.println("Application shut down cleanly.");
        }));
    }
}
