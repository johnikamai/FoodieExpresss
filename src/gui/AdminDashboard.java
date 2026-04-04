package gui;

import controllers.MenuController;
import controllers.OrderController;
import models.MenuItem;
import models.Order;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AdminDashboard extends JFrame {

    private final MenuController  menuCtrl  = new MenuController();
    private final OrderController orderCtrl = new OrderController();

    // Menu management
    private DefaultTableModel menuTableModel;
    private JTable            menuTable;
    private JTextField        mnNameField, mnPriceField, mnCategoryField, mnPrepField;
    private JTextArea         mnDescArea;
    private JCheckBox         mnVegBox;
    private JLabel            mnImagePreview;
    private String            mnImagePath  = null;
    private int               editingMenuId = -1;

    // Orders
    private DefaultTableModel ordersTableModel;
    private JTextField        orderSearchField;

    // Overview labels
    private JLabel totalSalesLbl, todaySalesLbl, totalOrdersLbl, todayOrdersLbl, menuCountLbl;

    // Coupons
    private DefaultTableModel couponTableModel;

    public AdminDashboard() {
        setTitle("Admin Dashboard - FoodieExpress");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1150, 750);
        setLocationRelativeTo(null);
        initUI();
        loadOverview();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.add(buildNavBar(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_H3);
        tabs.addTab("Overview",    buildOverviewTab());
        tabs.addTab("Menu Items",  buildMenuTab());
        tabs.addTab("All Orders",  buildOrdersTab());
        tabs.addTab("Coupons",     buildCouponsTab());
        tabs.addTab("Top Items",   buildTopItemsTab());

        tabs.addChangeListener(e -> {
            int sel = tabs.getSelectedIndex();
            if (sel == 0) loadOverview();
            else if (sel == 1) loadMenuTable();
            else if (sel == 2) loadOrdersTable("");
            else if (sel == 3) loadCouponsTable();
            else if (sel == 4) loadTopItems();
        });

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildNavBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.SECONDARY);
        bar.setBorder(new EmptyBorder(14,20,14,20));
        JLabel logo = new JLabel("Admin Panel - FoodieExpress");
        logo.setFont(UITheme.FONT_H2); logo.setForeground(Color.WHITE);
        JButton logoutBtn = UITheme.accentButton("Logout");
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        bar.add(logo, BorderLayout.WEST);
        bar.add(logoutBtn, BorderLayout.EAST);
        return bar;
    }

    // ====================== OVERVIEW TAB ======================
    private JPanel buildOverviewTab() {
        JPanel panel = new JPanel(new BorderLayout(0,20));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(25,25,25,25));

        JLabel heading = new JLabel("Dashboard Overview");
        heading.setFont(UITheme.FONT_TITLE); heading.setForeground(UITheme.SECONDARY);

        JButton refreshBtn = UITheme.primaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadOverview());

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(heading, BorderLayout.WEST);
        topRow.add(refreshBtn, BorderLayout.EAST);

        // Stat cards
        JPanel cards = new JPanel(new GridLayout(1, 5, 15, 0));
        cards.setOpaque(false);

        totalSalesLbl  = new JLabel("...");
        todaySalesLbl  = new JLabel("...");
        totalOrdersLbl = new JLabel("...");
        todayOrdersLbl = new JLabel("...");
        menuCountLbl   = new JLabel("...");

        cards.add(buildStatCard("Total Revenue", totalSalesLbl, UITheme.SUCCESS));
        cards.add(buildStatCard("Today Revenue", todaySalesLbl, UITheme.INFO));
        cards.add(buildStatCard("Total Orders",  totalOrdersLbl, UITheme.PRIMARY));
        cards.add(buildStatCard("Today Orders",  todayOrdersLbl, UITheme.ACCENT));
        cards.add(buildStatCard("Menu Items",    menuCountLbl, UITheme.SECONDARY));

        // Monthly sales table
        JLabel monthTitle = new JLabel("Monthly Sales Summary");
        monthTitle.setFont(UITheme.FONT_H2); monthTitle.setForeground(UITheme.SECONDARY);

        String[] cols = {"Month", "Orders", "Revenue"};
        DefaultTableModel monthModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable monthTable = new JTable(monthModel);
        UITheme.styleTable(monthTable);

        List<String[]> monthly = orderCtrl.getMonthlySales();
        for (String[] row : monthly) monthModel.addRow(row);

        JScrollPane monthScroll = new JScrollPane(monthTable);
        monthScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        monthScroll.setPreferredSize(new Dimension(0, 200));

        JPanel bottom = new JPanel(new BorderLayout(0,10));
        bottom.setOpaque(false);
        bottom.add(monthTitle, BorderLayout.NORTH);
        bottom.add(monthScroll, BorderLayout.CENTER);

        panel.add(topRow, BorderLayout.NORTH);
        panel.add(cards,  BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStatCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new GridLayout(2,1,0,6));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,5,0,0,accent), new EmptyBorder(18,16,18,16)));
        valueLabel.setFont(UITheme.FONT_H2); valueLabel.setForeground(accent);
        JLabel lbl = new JLabel(label); lbl.setFont(UITheme.FONT_BODY); lbl.setForeground(UITheme.TEXT_SECONDARY);
        card.add(valueLabel); card.add(lbl);
        return card;
    }

    private void loadOverview() {
        totalSalesLbl.setText(String.format("Rs.%.2f", orderCtrl.getTotalSales()));
        todaySalesLbl.setText(String.format("Rs.%.2f", orderCtrl.getTodaySales()));
        totalOrdersLbl.setText(String.valueOf(orderCtrl.getTotalOrderCount()));
        todayOrdersLbl.setText(String.valueOf(orderCtrl.getTodayOrderCount()));
        menuCountLbl.setText(String.valueOf(menuCtrl.getAllMenuItemsForAdmin().size()));
    }

    // ====================== MENU MANAGEMENT TAB ======================
    private JPanel buildMenuTab() {
        JPanel panel = new JPanel(new BorderLayout(12,0));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(15,20,15,20));

        // Table
        String[] cols = {"ID","Name","Category","Price","Veg","PrepTime","Available","Rating"};
        menuTableModel = new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        menuTable = new JTable(menuTableModel);
        UITheme.styleTable(menuTable);
        menuTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onMenuRowSelected();
        });
        loadMenuTable();

        JScrollPane tableScroll = new JScrollPane(menuTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        tableScroll.setPreferredSize(new Dimension(580,0));

        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(buildMenuForm(), BorderLayout.EAST);
        return panel;
    }

    private JPanel buildMenuForm() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(new EmptyBorder(20,18,20,18));
        panel.setPreferredSize(new Dimension(340, 0));

        JLabel heading = new JLabel("Add / Edit Menu Item");
        heading.setFont(UITheme.FONT_H2); heading.setForeground(UITheme.SECONDARY);

        mnNameField     = UITheme.styledTextField("Food name");
        mnNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        mnPriceField    = UITheme.styledTextField("Price in Rs.");
        mnPriceField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        mnCategoryField = UITheme.styledTextField("Category (e.g. Burgers)");
        mnCategoryField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        mnPrepField     = UITheme.styledTextField("Preparation time (minutes)");
        mnPrepField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        mnDescArea      = new JTextArea(3,1);
        mnDescArea.setFont(UITheme.FONT_BODY); mnDescArea.setLineWrap(true); mnDescArea.setWrapStyleWord(true);
        mnDescArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR), new EmptyBorder(6,8,6,8)));

        mnVegBox = new JCheckBox("Vegetarian Item");
        mnVegBox.setFont(UITheme.FONT_BODY); mnVegBox.setOpaque(false);
        mnVegBox.setForeground(UITheme.VEG_GREEN); mnVegBox.setSelected(true);

        // Image
        mnImagePreview = new JLabel("No image selected", SwingConstants.CENTER);
        mnImagePreview.setFont(UITheme.FONT_SMALL); mnImagePreview.setForeground(UITheme.TEXT_SECONDARY);
        mnImagePreview.setPreferredSize(new Dimension(300,80));
        mnImagePreview.setOpaque(true); mnImagePreview.setBackground(new Color(245,245,245));
        mnImagePreview.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        mnImagePreview.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JButton uploadBtn = UITheme.secondaryButton("Upload Food Image");
        uploadBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        uploadBtn.addActionListener(e -> handleImageUpload());

        JButton saveBtn   = UITheme.successButton("Save Item");
        JButton deleteBtn = UITheme.dangerButton("Delete Selected");
        JButton clearBtn  = UITheme.secondaryButton("Clear Form");

        saveBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        deleteBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        clearBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        saveBtn.addActionListener(e   -> handleSaveMenuItem());
        deleteBtn.addActionListener(e -> handleDeleteMenuItem());
        clearBtn.addActionListener(e  -> clearMenuForm());

        panel.add(heading); panel.add(Box.createVerticalStrut(14));
        panel.add(UITheme.fieldLabel("Name *")); panel.add(Box.createVerticalStrut(3));
        panel.add(mnNameField); panel.add(Box.createVerticalStrut(8));
        panel.add(UITheme.fieldLabel("Category *")); panel.add(Box.createVerticalStrut(3));
        panel.add(mnCategoryField); panel.add(Box.createVerticalStrut(8));
        panel.add(UITheme.fieldLabel("Price (Rs.) *")); panel.add(Box.createVerticalStrut(3));
        panel.add(mnPriceField); panel.add(Box.createVerticalStrut(8));
        panel.add(UITheme.fieldLabel("Preparation Time (min)")); panel.add(Box.createVerticalStrut(3));
        panel.add(mnPrepField); panel.add(Box.createVerticalStrut(8));
        panel.add(UITheme.fieldLabel("Description")); panel.add(Box.createVerticalStrut(3));
        panel.add(new JScrollPane(mnDescArea)); panel.add(Box.createVerticalStrut(8));
        panel.add(mnVegBox); panel.add(Box.createVerticalStrut(8));
        panel.add(UITheme.fieldLabel("Food Image")); panel.add(Box.createVerticalStrut(3));
        panel.add(mnImagePreview); panel.add(Box.createVerticalStrut(5));
        panel.add(uploadBtn); panel.add(Box.createVerticalStrut(14));
        panel.add(saveBtn); panel.add(Box.createVerticalStrut(6));
        panel.add(deleteBtn); panel.add(Box.createVerticalStrut(6));
        panel.add(clearBtn);
        return panel;
    }

    private void loadMenuTable() {
        menuTableModel.setRowCount(0);
        for (MenuItem m : menuCtrl.getAllMenuItemsForAdmin()) {
            menuTableModel.addRow(new Object[]{
                m.getId(), m.getName(), m.getCategory(), m.getPriceFormatted(),
                m.isVeg() ? "Yes" : "No",
                m.getPreparationTime() + " min",
                m.isAvailable() ? "Yes" : "No",
                m.getAverageRating() > 0 ? String.format("%.1f", m.getAverageRating()) : "-"
            });
        }
    }

    private void onMenuRowSelected() {
        int row = menuTable.getSelectedRow();
        if (row < 0) return;
        editingMenuId = (int) menuTableModel.getValueAt(row, 0);
        MenuItem item = menuCtrl.getMenuItemById(editingMenuId);
        if (item == null) return;
        mnNameField.setText(item.getName());
        mnCategoryField.setText(item.getCategory());
        mnPriceField.setText(String.valueOf(item.getPrice()));
        mnDescArea.setText(item.getDescription());
        mnPrepField.setText(String.valueOf(item.getPreparationTime()));
        mnVegBox.setSelected(item.isVeg());
        mnImagePath = item.getImagePath();
        if (mnImagePath != null && !mnImagePath.isEmpty()) {
            try {
                java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(new java.io.File(mnImagePath));
                if (img != null) {
                    Image scaled = img.getScaledInstance(300,80,Image.SCALE_SMOOTH);
                    mnImagePreview.setIcon(new ImageIcon(scaled)); mnImagePreview.setText("");
                }
            } catch (Exception ex) { mnImagePreview.setText(mnImagePath); }
        } else { mnImagePreview.setIcon(null); mnImagePreview.setText("No image selected"); }
    }

    private void handleSaveMenuItem() {
        String name  = mnNameField.getText().trim();
        String cat   = mnCategoryField.getText().trim();
        String prStr = mnPriceField.getText().trim();
        String desc  = mnDescArea.getText().trim();
        String prpStr = mnPrepField.getText().trim();
        boolean isVeg = mnVegBox.isSelected();

        if (name.isEmpty() || cat.isEmpty() || prStr.isEmpty()) { showError("Name, Category, Price required."); return; }
        double price; int prep = 10;
        try { price = Double.parseDouble(prStr); } catch (NumberFormatException e) { showError("Invalid price."); return; }
        try { prep = Integer.parseInt(prpStr); } catch (NumberFormatException ignored) {}

        boolean ok;
        if (editingMenuId > 0) {
            ok = menuCtrl.updateMenuItem(editingMenuId, name, desc, price, cat, mnImagePath, isVeg, prep);
        } else {
            ok = menuCtrl.addMenuItem(name, desc, price, cat, mnImagePath, isVeg, prep);
        }
        if (ok) { showInfo(editingMenuId > 0 ? "Menu item updated!" : "Menu item added!"); clearMenuForm(); loadMenuTable(); loadOverview(); }
        else showError("Failed to save item.");
    }

    private void handleDeleteMenuItem() {
        if (editingMenuId <= 0) { showError("Select a menu item first."); return; }
        int confirm = JOptionPane.showConfirmDialog(this,"Delete this item?","Confirm",JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (menuCtrl.deleteMenuItem(editingMenuId)) { showInfo("Deleted!"); clearMenuForm(); loadMenuTable(); }
            else showError("Failed to delete.");
        }
    }

    private void handleImageUpload() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Select Food Image");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image Files","jpg","jpeg","png","gif"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fc.getSelectedFile();
            mnImagePath = file.getAbsolutePath();
            try {
                java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(file);
                if (img != null) {
                    Image scaled = img.getScaledInstance(300,80,Image.SCALE_SMOOTH);
                    mnImagePreview.setIcon(new ImageIcon(scaled)); mnImagePreview.setText("");
                }
            } catch (Exception ex) { mnImagePreview.setText(file.getName()); }
        }
    }

    private void clearMenuForm() {
        editingMenuId = -1;
        mnNameField.setText(""); mnCategoryField.setText("");
        mnPriceField.setText(""); mnDescArea.setText(""); mnPrepField.setText("");
        mnVegBox.setSelected(true); mnImagePath = null;
        mnImagePreview.setIcon(null); mnImagePreview.setText("No image selected");
        menuTable.clearSelection();
    }

    // ====================== ORDERS TAB ======================
    private JPanel buildOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout(0,10));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(15,20,15,20));

        JPanel searchRow = new JPanel(new BorderLayout(8,0));
        searchRow.setOpaque(false);
        orderSearchField = UITheme.styledTextField("Search by customer, status, token number...");
        orderSearchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { loadOrdersTable(orderSearchField.getText()); }
            public void removeUpdate(DocumentEvent e)  { loadOrdersTable(orderSearchField.getText()); }
            public void changedUpdate(DocumentEvent e) { loadOrdersTable(orderSearchField.getText()); }
        });
        JButton refreshBtn = UITheme.primaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadOrdersTable(orderSearchField.getText()));
        searchRow.add(new JLabel("Search: "), BorderLayout.WEST);
        searchRow.add(orderSearchField, BorderLayout.CENTER);
        searchRow.add(refreshBtn, BorderLayout.EAST);

        String[] cols = {"Token#","Order ID","Customer","Date","Total","Discount","Final","Status","Payment","Update"};
        ordersTableModel = new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable ordersTable = new JTable(ordersTableModel);
        UITheme.styleTable(ordersTable);

        ordersTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = ordersTable.rowAtPoint(e.getPoint());
                if (row < 0) return;
                if (e.getClickCount() == 2 || ordersTable.columnAtPoint(e.getPoint()) == 9) {
                    int orderId = (int) ordersTableModel.getValueAt(row, 1);
                    updateOrderStatusDialog(orderId);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(ordersTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));

        JLabel tip = new JLabel("Double-click an order to update its status.");
        tip.setFont(UITheme.FONT_SMALL); tip.setForeground(UITheme.TEXT_SECONDARY);

        panel.add(searchRow, BorderLayout.NORTH);
        panel.add(scroll,    BorderLayout.CENTER);
        panel.add(tip,       BorderLayout.SOUTH);
        return panel;
    }

    private void loadOrdersTable(String keyword) {
        ordersTableModel.setRowCount(0);
        List<Order> orders = (keyword == null || keyword.trim().isEmpty())
            ? orderCtrl.getAllOrders() : orderCtrl.searchOrders(keyword);
        for (Order o : orders) {
            ordersTableModel.addRow(new Object[]{
                "#" + o.getTokenNumber(), o.getId(),
                o.getUserName() != null ? o.getUserName() : "-",
                o.getOrderDate().toString().substring(0,19),
                o.getTotalFormatted(), o.getDiscountFormatted(), o.getFinalFormatted(),
                o.getStatus(), o.getPaymentStatus(), "Update"
            });
        }
    }

    private void updateOrderStatusDialog(int orderId) {
        String[] options = {"Preparing","Out for Delivery","Delivered","Cancelled"};
        String choice = (String) JOptionPane.showInputDialog(this,
            "Update status for Order #" + orderId, "Update Status",
            JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (choice != null) {
            if (orderCtrl.updateOrderStatus(orderId, choice)) {
                showInfo("Order #" + orderId + " updated to: " + choice);
                loadOrdersTable(orderSearchField.getText());
            } else showError("Failed to update.");
        }
    }

    // ====================== COUPONS TAB ======================
    private JPanel buildCouponsTab() {
        JPanel panel = new JPanel(new BorderLayout(0,10));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(15,20,15,20));

        String[] cols = {"ID","Code","Discount %","Min Order","Max Uses","Used","Active"};
        couponTableModel = new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable couponTable = new JTable(couponTableModel);
        UITheme.styleTable(couponTable);
        JScrollPane scroll = new JScrollPane(couponTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));

        // Add coupon form
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR), new EmptyBorder(10,10,10,10)));

        JTextField codeField = UITheme.styledTextField("CODE");
        codeField.setPreferredSize(new Dimension(120, 36));
        JTextField discField = UITheme.styledTextField("Discount %");
        discField.setPreferredSize(new Dimension(90, 36));
        JTextField minField  = UITheme.styledTextField("Min Order");
        minField.setPreferredSize(new Dimension(90, 36));
        JTextField maxField  = UITheme.styledTextField("Max Uses");
        maxField.setPreferredSize(new Dimension(90, 36));

        JButton addBtn = UITheme.successButton("Add Coupon");
        addBtn.addActionListener(e -> {
            String code = codeField.getText().trim().toUpperCase();
            if (code.isEmpty()) { showError("Enter coupon code."); return; }
            try {
                int disc = Integer.parseInt(discField.getText().trim());
                double min = Double.parseDouble(minField.getText().trim());
                int maxU = Integer.parseInt(maxField.getText().trim());
                java.sql.Connection conn = database.DatabaseConnection.getInstance().getConnection();
                java.sql.PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO coupons (code, discount_percent, min_order_amount, max_uses) VALUES (?,?,?,?)");
                ps.setString(1, code); ps.setInt(2, disc); ps.setDouble(3, min); ps.setInt(4, maxU);
                ps.executeUpdate();
                showInfo("Coupon added!"); loadCouponsTable();
                codeField.setText(""); discField.setText(""); minField.setText(""); maxField.setText("");
            } catch (Exception ex) { showError("Check values. " + ex.getMessage()); }
        });

        form.add(new JLabel("Code:")); form.add(codeField);
        form.add(new JLabel("Discount%:")); form.add(discField);
        form.add(new JLabel("Min Order:")); form.add(minField);
        form.add(new JLabel("Max Uses:")); form.add(maxField);
        form.add(addBtn);

        JLabel title = new JLabel("Coupon Management");
        title.setFont(UITheme.FONT_H2); title.setForeground(UITheme.SECONDARY);

        panel.add(title,  BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(form,   BorderLayout.SOUTH);
        return panel;
    }

    private void loadCouponsTable() {
        couponTableModel.setRowCount(0);
        try {
            java.sql.ResultSet rs = database.DatabaseConnection.getInstance().getConnection()
                .createStatement().executeQuery("SELECT * FROM coupons ORDER BY id");
            while (rs.next()) {
                couponTableModel.addRow(new Object[]{
                    rs.getInt("id"), rs.getString("code"),
                    rs.getInt("discount_percent") + "%",
                    String.format("Rs.%.2f", rs.getDouble("min_order_amount")),
                    rs.getInt("max_uses"), rs.getInt("used_count"),
                    rs.getBoolean("active") ? "Yes" : "No"
                });
            }
        } catch (Exception e) { System.err.println("loadCouponsTable: " + e.getMessage()); }
    }

    // ====================== TOP ITEMS TAB ======================
    private JPanel topItemsPanel;

    private JPanel buildTopItemsTab() {
        topItemsPanel = new JPanel(new BorderLayout(0,10));
        topItemsPanel.setBackground(UITheme.BG_MAIN);
        topItemsPanel.setBorder(new EmptyBorder(15,20,15,20));
        return topItemsPanel;
    }

    private void loadTopItems() {
        topItemsPanel.removeAll();
        JLabel title = new JLabel("Top Selling Items");
        title.setFont(UITheme.FONT_H2); title.setForeground(UITheme.SECONDARY);

        String[] cols = {"Rank","Item Name","Category","Qty Sold","Revenue"};
        DefaultTableModel model = new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        UITheme.styleTable(table);

        List<String[]> topItems = menuCtrl.getTopSellingItems(10);
        int rank = 1;
        for (String[] row : topItems) {
            model.addRow(new Object[]{"#" + rank++, row[0], row[1], row[2], row[3]});
        }
        if (topItems.isEmpty()) {
            model.addRow(new Object[]{"","No orders yet","","",""});
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));

        JButton refreshBtn = UITheme.primaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadTopItems());

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(title, BorderLayout.WEST);
        topRow.add(refreshBtn, BorderLayout.EAST);

        topItemsPanel.add(topRow, BorderLayout.NORTH);
        topItemsPanel.add(scroll, BorderLayout.CENTER);
        topItemsPanel.revalidate(); topItemsPanel.repaint();
    }

    // ====================== HELPERS ======================
    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    private void showInfo(String msg)  { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
}
