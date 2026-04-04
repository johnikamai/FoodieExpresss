package gui;

import controllers.UserController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * AdminLoginDialog - modal dialog for admin authentication.
 */
public class AdminLoginDialog extends JDialog {

    private final UserController userController = new UserController();
    private JTextField     emailField;
    private JPasswordField passwordField;

    public AdminLoginDialog(Frame parent) {
        super(parent, "Admin Login", true);
        setSize(360, 280);
        setLocationRelativeTo(parent);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(UITheme.BG_MAIN);
        root.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("🔐 Admin Portal", SwingConstants.CENTER);
        title.setFont(UITheme.FONT_H2);
        title.setForeground(UITheme.SECONDARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        emailField    = UITheme.styledTextField("admin@food.com");
        passwordField = UITheme.styledPasswordField("Password");

        JButton loginBtn = UITheme.secondaryButton("Login as Admin");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.addActionListener(e -> handleAdminLogin());

        root.add(title);
        root.add(Box.createVerticalStrut(20));
        root.add(UITheme.fieldLabel("Admin Email"));
        root.add(Box.createVerticalStrut(5));
        root.add(emailField);
        root.add(Box.createVerticalStrut(12));
        root.add(UITheme.fieldLabel("Password"));
        root.add(Box.createVerticalStrut(5));
        root.add(passwordField);
        root.add(Box.createVerticalStrut(18));
        root.add(loginBtn);

        setContentPane(root);
    }

    private void handleAdminLogin() {
        String email    = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (userController.loginAdmin(email, password)) {
            dispose();
            new AdminDashboard().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid admin credentials.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
