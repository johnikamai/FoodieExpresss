package gui;

import controllers.UserController;
import models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    private final UserController userController = new UserController();

    private JTextField     loginEmailField;
    private JPasswordField loginPasswordField;
    private JTextField     regNameField, regEmailField, regPhoneField;
    private JPasswordField regPasswordField;

    public LoginFrame() {
        setTitle("FoodieExpress - Food Order System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 660);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());

        // Left side - branding panel
        root.add(buildBrandPanel(), BorderLayout.WEST);

        // Right side - forms
        root.add(buildFormPanel(), BorderLayout.CENTER);

        setContentPane(root);
    }

    // ── LEFT BRAND PANEL ──────────────────────────────────────────────────────
    private JPanel buildBrandPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.PRIMARY);
        panel.setPreferredSize(new Dimension(420, 660));
        panel.setBorder(new EmptyBorder(60, 50, 60, 50));

        // Logo / App name
        JLabel logo = new JLabel("FoodieExpress");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 36));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // JLabel tagline = new JLabel("Your Campus Food Partner");
        // tagline.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        // tagline.setForeground(new Color(255, 210, 210));
        // tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Divider line
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 60));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // Feature highlights
        // String[] features = {
        //     "Browse Menu with Photos",
        //     "Veg / Non-Veg Filter",
        //     "Apply Coupon Discounts",
        //     "Token Number System",
        //     "Live Order Tracking",
        //     "Rate & Review Food",
        //     "Save Favourite Items"
        // };

        panel.add(Box.createVerticalStrut(20));
        panel.add(logo);
        // panel.add(Box.createVerticalStrut(10));
        // panel.add(tagline);
        panel.add(Box.createVerticalStrut(30));
        panel.add(sep);
        panel.add(Box.createVerticalStrut(30));

        // JLabel featuresTitle = new JLabel("What you can do:");
        // featuresTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        // featuresTitle.setForeground(new Color(255, 230, 230));
        // featuresTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        // panel.add(featuresTitle);
        // panel.add(Box.createVerticalStrut(14));

        // for (String f : features) {
        //     JLabel lbl = new JLabel("  " + f);
        //     lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        //     lbl.setForeground(Color.WHITE);
        //     lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        //     panel.add(lbl);
        //     panel.add(Box.createVerticalStrut(10));
        // }

        panel.add(Box.createVerticalGlue());

        JLabel version = new JLabel("FoodieExpress v2.0");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        version.setForeground(new Color(255, 200, 200));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(version);

        return panel;
    }

    // ── RIGHT FORM PANEL ──────────────────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(40, 50, 20, 50));

        JLabel welcome = new JLabel("Welcome!");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcome.setForeground(UITheme.SECONDARY);

        JLabel sub = new JLabel("Login or create a new account to continue");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);

        JPanel topLabels = new JPanel();
        topLabels.setLayout(new BoxLayout(topLabels, BoxLayout.Y_AXIS));
        topLabels.setOpaque(false);
        topLabels.add(welcome);
        topLabels.add(Box.createVerticalStrut(6));
        topLabels.add(sub);
        topLabels.add(Box.createVerticalStrut(24));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_H3);
        tabs.addTab("  Login  ", buildLoginPanel());
        tabs.addTab("  Register  ", buildRegisterPanel());

        // Admin button at bottom
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(UITheme.BG_MAIN);
        JButton adminBtn = new JButton("Admin Login →");
        adminBtn.setFont(UITheme.FONT_SMALL);
        adminBtn.setForeground(UITheme.TEXT_SECONDARY);
        adminBtn.setBorderPainted(false);
        adminBtn.setContentAreaFilled(false);
        adminBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        adminBtn.addActionListener(e -> new AdminLoginDialog(this).setVisible(true));
        footer.add(adminBtn);

        panel.add(topLabels, BorderLayout.NORTH);
        panel.add(tabs,      BorderLayout.CENTER);
        panel.add(footer,    BorderLayout.SOUTH);
        return panel;
    }

    // ── LOGIN PANEL ───────────────────────────────────────────────────────────
    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(30, 10, 10, 10));

        loginEmailField    = UITheme.styledTextField("Enter your email");
        loginPasswordField = UITheme.styledPasswordField("Enter password");

        loginEmailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginPasswordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JButton loginBtn = UITheme.primaryButton("Login to FoodieExpress");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginBtn.addActionListener(e -> handleLogin());

        loginEmailField.addActionListener(e -> handleLogin());
        loginPasswordField.addActionListener(e -> handleLogin());

        panel.add(UITheme.fieldLabel("Email Address"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(loginEmailField);
        panel.add(Box.createVerticalStrut(18));
        panel.add(UITheme.fieldLabel("Password"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(loginPasswordField);
        panel.add(Box.createVerticalStrut(28));
        panel.add(loginBtn);

        return panel;
    }

    // ── REGISTER PANEL ────────────────────────────────────────────────────────
    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 10, 10, 10));

        regNameField     = UITheme.styledTextField("Enter your full name");
        regEmailField    = UITheme.styledTextField("Enter your email");
        regPasswordField = UITheme.styledPasswordField("Choose a password");
        regPhoneField    = UITheme.styledTextField("Enter your phone number");

        regNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        regEmailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        regPasswordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        regPhoneField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JButton regBtn = UITheme.successButton("Create My Account");
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        regBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        regBtn.addActionListener(e -> handleRegister());

        panel.add(UITheme.fieldLabel("Full Name"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(regNameField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(UITheme.fieldLabel("Email Address"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(regEmailField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(UITheme.fieldLabel("Password"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(regPasswordField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(UITheme.fieldLabel("Phone Number"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(regPhoneField);
        panel.add(Box.createVerticalStrut(22));
        panel.add(regBtn);

        return panel;
    }

    // ── HANDLERS ─────────────────────────────────────────────────────────────
    private void handleLogin() {
        String email    = loginEmailField.getText().trim();
        String password = new String(loginPasswordField.getPassword());
        if (email.isEmpty() || password.isEmpty()) { showError("Please fill in all fields."); return; }
        User user = userController.loginUser(email, password);
        if (user != null) {
            dispose();
            new UserDashboard(user).setVisible(true);
        } else {
            showError("Invalid email or password. Please try again.");
        }
    }

    private void handleRegister() {
        String name     = regNameField.getText().trim();
        String email    = regEmailField.getText().trim();
        String password = new String(regPasswordField.getPassword());
        String phone    = regPhoneField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty()) {
            showError("Please fill in all fields."); return;
        }
        if (!email.contains("@")) { showError("Enter a valid email address."); return; }
        if (password.length() < 6) {
             showError("Password must be at least 6 characters.");
             return;
        }
        if (!phone.matches("\\d{10}")) {
            showError("Phone number must be exactly 10 digits.");
            return;
        }   

        if (userController.registerUser(name, email, password, phone)) {
            JOptionPane.showMessageDialog(this,
                "Account created successfully! You can now login.",
                "Welcome to FoodieExpress!", JOptionPane.INFORMATION_MESSAGE);
            regNameField.setText(""); regEmailField.setText("");
            regPasswordField.setText(""); regPhoneField.setText("");
        } else {
            showError("Email already registered. Please use a different email.");
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
