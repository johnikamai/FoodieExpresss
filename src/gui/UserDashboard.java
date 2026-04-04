package gui;

import controllers.MenuController;
import controllers.OrderController;
import models.*;
import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class UserDashboard extends JFrame {

    private final User user;
    private final MenuController  menuCtrl  = new MenuController();
    private final OrderController orderCtrl = new OrderController();
    private final controllers.UserController userCtrl = new controllers.UserController();

    private final Map<Integer, CartItem> cart = new HashMap<>();

    // Menu tab
    private JTextField searchField;
    private JPanel     menuGrid;
    private JCheckBox  vegOnlyBox;
    private JLabel     cartCountLabel;

    // Cart tab
    private DefaultTableModel cartTableModel;
    private JTable            cartTable;
    private JLabel            cartTotalLabel, discountLabel, finalLabel;
    private JTextField        couponField;
    private double            appliedDiscount = 0;
    private String            appliedCoupon   = null;

    // Orders tab
    private DefaultTableModel ordersTableModel;

    // Profile tab
    private JTextField     profileNameField, profilePhoneField;
    private JPasswordField profilePassField;

    private JTabbedPane tabs;
    private JPanel      favouritesPanel;

    public UserDashboard(User user) {
        this.user = user;
        setTitle("FoodieExpress - Welcome, " + user.getName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        initUI();
        loadMenu("", false);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.add(buildNavBar(), BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_H3);
        tabs.addTab("Menu",       buildMenuTab());
        tabs.addTab("Cart (0)",   buildCartTab());
        tabs.addTab("My Orders",  buildOrdersTab());
        tabs.addTab("Favourites", buildFavouritesTab());
        tabs.addTab("My Profile", buildProfileTab());

        tabs.addChangeListener(e -> {
            int sel = tabs.getSelectedIndex();
            if (sel == 2) loadOrders();
            if (sel == 3) loadFavourites();
        });

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    // ── NAV BAR ──────────────────────────────────────────────────────────────
    private JPanel buildNavBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.PRIMARY);
        bar.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel logo = new JLabel("FoodieExpress");
        logo.setFont(UITheme.FONT_TITLE);
        logo.setForeground(Color.WHITE);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        cartCountLabel = new JLabel("Cart: 0 items");
        cartCountLabel.setFont(UITheme.FONT_BODY);
        cartCountLabel.setForeground(new Color(255, 220, 220));

        JLabel userLbl = new JLabel("Hello, " + user.getName() + "!");
        userLbl.setFont(UITheme.FONT_BODY);
        userLbl.setForeground(new Color(255, 200, 200));

        JButton logoutBtn = UITheme.secondaryButton("Logout");
        logoutBtn.addActionListener(e -> logout());

        right.add(cartCountLabel);
        right.add(userLbl);
        right.add(logoutBtn);

        bar.add(logo,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── MENU TAB ─────────────────────────────────────────────────────────────
    private JPanel buildMenuTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        JLabel icon = new JLabel("Search:");
        icon.setFont(UITheme.FONT_H3);
        searchField = UITheme.styledTextField("Search food by name, category...");
        searchField.setPreferredSize(new Dimension(0, 40));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { loadMenu(searchField.getText(), vegOnlyBox.isSelected()); }
            public void removeUpdate(DocumentEvent e)  { loadMenu(searchField.getText(), vegOnlyBox.isSelected()); }
            public void changedUpdate(DocumentEvent e) { loadMenu(searchField.getText(), vegOnlyBox.isSelected()); }
        });
        searchRow.add(icon, BorderLayout.WEST);
        searchRow.add(searchField, BorderLayout.CENTER);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        filterRow.setOpaque(false);
        vegOnlyBox = new JCheckBox("Veg Only");
        vegOnlyBox.setFont(UITheme.FONT_BODY);
        vegOnlyBox.setOpaque(false);
        vegOnlyBox.setForeground(UITheme.VEG_GREEN);
        vegOnlyBox.addActionListener(e -> loadMenu(searchField.getText(), vegOnlyBox.isSelected()));
        filterRow.add(vegOnlyBox);

        topRow.add(searchRow, BorderLayout.CENTER);
        topRow.add(filterRow, BorderLayout.EAST);

        menuGrid = new JPanel();
        menuGrid.setLayout(new WrapLayout(FlowLayout.LEFT, 14, 14));
        menuGrid.setBackground(UITheme.BG_MAIN);

        JScrollPane scroll = new JScrollPane(menuGrid);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(topRow, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void loadMenu(String keyword, boolean vegOnly) {
        List<models.MenuItem> items;
        if (keyword != null && !keyword.trim().isEmpty()) {
            items = menuCtrl.searchMenuItems(keyword);
        } else {
            items = menuCtrl.getAllMenuItems();
        }
        if (vegOnly) {
            List<models.MenuItem> filtered = new ArrayList<>();
            for (models.MenuItem m : items) if (m.isVeg()) filtered.add(m);
            items = filtered;
        }
        menuGrid.removeAll();
        if (items.isEmpty()) {
            JLabel empty = new JLabel("No items found.");
            empty.setFont(UITheme.FONT_H3);
            empty.setForeground(UITheme.TEXT_SECONDARY);
            menuGrid.add(empty);
        } else {
            for (models.MenuItem item : items) menuGrid.add(buildMenuCard(item));
        }
        menuGrid.revalidate();
        menuGrid.repaint();
    }

    private JPanel buildMenuCard(models.MenuItem item) {
        JPanel card = new JPanel(new BorderLayout(0, 0));
        card.setPreferredSize(new Dimension(220, 320));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));

        // Image area
        JLabel imgLabel = new JLabel(getCategoryEmoji(item), SwingConstants.CENTER);
        imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        imgLabel.setPreferredSize(new Dimension(220, 130));
        imgLabel.setOpaque(true);
        imgLabel.setBackground(new Color(245, 245, 245));
        if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
            loadImageFromFile(item.getImagePath(), imgLabel);
        }

        // Veg badge
        JLabel vegBadge = new JLabel(item.isVeg() ? " VEG " : " NON-VEG ", SwingConstants.CENTER);
        vegBadge.setFont(new Font("Segoe UI", Font.BOLD, 9));
        vegBadge.setForeground(Color.WHITE);
        vegBadge.setBackground(item.isVeg() ? UITheme.VEG_GREEN : UITheme.NONVEG_RED);
        vegBadge.setOpaque(true);

        JPanel imgPanel = new JPanel(new BorderLayout());
        imgPanel.setPreferredSize(new Dimension(220, 130));
        imgPanel.add(imgLabel,  BorderLayout.CENTER);
        imgPanel.add(vegBadge,  BorderLayout.SOUTH);

        // Info
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(UITheme.BG_CARD);
        info.setBorder(new EmptyBorder(8, 12, 4, 12));

        JLabel catLbl  = new JLabel(item.getCategory());
        catLbl.setFont(UITheme.FONT_SMALL);
        catLbl.setForeground(UITheme.PRIMARY);

        JLabel nameLbl = new JLabel("<html><b>" + item.getName() + "</b></html>");
        nameLbl.setFont(UITheme.FONT_H3);

        String desc = item.getDescription();
        if (desc != null && desc.length() > 55) desc = desc.substring(0, 52) + "...";
        JLabel descLbl = new JLabel("<html><small>" + desc + "</small></html>");
        descLbl.setFont(UITheme.FONT_SMALL);
        descLbl.setForeground(UITheme.TEXT_SECONDARY);

        JLabel ratingLbl = new JLabel(item.getAverageRating() > 0 ? item.getRatingStars() : "No ratings yet");
        ratingLbl.setFont(UITheme.FONT_SMALL);
        ratingLbl.setForeground(item.getAverageRating() > 0 ? UITheme.STAR_COLOR : UITheme.TEXT_SECONDARY);

        JLabel prepLbl = new JLabel("Prep: " + item.getPreparationTime() + " min");
        prepLbl.setFont(UITheme.FONT_SMALL);
        prepLbl.setForeground(UITheme.TEXT_SECONDARY);

        info.add(catLbl);
        info.add(Box.createVerticalStrut(2));
        info.add(nameLbl);
        info.add(Box.createVerticalStrut(2));
        info.add(descLbl);
        info.add(Box.createVerticalStrut(3));
        info.add(ratingLbl);
        info.add(Box.createVerticalStrut(2));
        info.add(prepLbl);

        // Bottom
        JPanel bottom = new JPanel(new BorderLayout(4, 0));
        bottom.setBackground(new Color(250, 250, 250));
        bottom.setBorder(new EmptyBorder(6, 12, 6, 8));

        JLabel price = new JLabel(item.getPriceFormatted());
        price.setFont(UITheme.FONT_H3);
        price.setForeground(UITheme.SUCCESS);

        SpinnerNumberModel spin = new SpinnerNumberModel(1, 1, 20, 1);
        JSpinner qty = new JSpinner(spin);
        qty.setPreferredSize(new Dimension(48, 26));

        JButton addBtn = UITheme.accentButton("Add");
        addBtn.setPreferredSize(new Dimension(55, 26));
        addBtn.addActionListener(e -> addToCart(item, (int) qty.getValue()));

        boolean isFav = menuCtrl.isFavourite(user.getId(), item.getId());
        JButton favBtn = new JButton(isFav ? "♥" : "♡");
        favBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        favBtn.setForeground(isFav ? UITheme.PRIMARY : UITheme.TEXT_SECONDARY);
        favBtn.setBorderPainted(false);
        favBtn.setContentAreaFilled(false);
        favBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        favBtn.addActionListener(e -> toggleFavourite(item, favBtn));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 3, 0));
        btnRow.setOpaque(false);
        btnRow.add(favBtn);
        btnRow.add(qty);
        btnRow.add(addBtn);

        bottom.add(price,  BorderLayout.WEST);
        bottom.add(btnRow, BorderLayout.EAST);

        card.add(imgPanel, BorderLayout.NORTH);
        card.add(info,     BorderLayout.CENTER);
        card.add(bottom,   BorderLayout.SOUTH);
        return card;
    }

    private void toggleFavourite(models.MenuItem item, JButton btn) {
        boolean isFav = menuCtrl.isFavourite(user.getId(), item.getId());
        if (isFav) {
            menuCtrl.removeFavourite(user.getId(), item.getId());
            btn.setText("♡");
            btn.setForeground(UITheme.TEXT_SECONDARY);
        } else {
            menuCtrl.addFavourite(user.getId(), item.getId());
            btn.setText("♥");
            btn.setForeground(UITheme.PRIMARY);
        }
    }

    // ── CART TAB ─────────────────────────────────────────────────────────────
    private JPanel buildCartTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        String[] cols = {"#", "Item", "Price", "Qty", "Subtotal", "Remove"};
        cartTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartTableModel);
        UITheme.styleTable(cartTable);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(cartTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));

        cartTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = cartTable.rowAtPoint(e.getPoint());
                int col = cartTable.columnAtPoint(e.getPoint());
                if (col == 5 && row >= 0) {
                    String name = (String) cartTableModel.getValueAt(row, 1);
                    cart.entrySet().removeIf(en -> en.getValue().getMenuItem().getName().equals(name));
                    refreshCartTable();
                }
            }
        });

        // Coupon panel
        JPanel couponPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        couponPanel.setBackground(UITheme.BG_MAIN);
        couponPanel.setBorder(new EmptyBorder(8, 0, 0, 0));
        couponField = UITheme.styledTextField("Enter coupon code (e.g. STUDENT20)");
        couponField.setPreferredSize(new Dimension(260, 36));
        JButton applyBtn  = UITheme.infoButton("Apply Coupon");
        JButton removeBtn = UITheme.dangerButton("Remove");
        applyBtn.addActionListener(e  -> applyCoupon());
        removeBtn.addActionListener(e -> removeCoupon());
        couponPanel.add(new JLabel("Coupon:"));
        couponPanel.add(couponField);
        couponPanel.add(applyBtn);
        couponPanel.add(removeBtn);

        // Bill summary
        JPanel billPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        billPanel.setBackground(UITheme.BG_CARD);
        billPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            new EmptyBorder(12, 16, 12, 16)));

        cartTotalLabel = new JLabel("Rs.0.00"); cartTotalLabel.setFont(UITheme.FONT_H3);
        discountLabel  = new JLabel("Rs.0.00"); discountLabel.setFont(UITheme.FONT_H3); discountLabel.setForeground(UITheme.SUCCESS);
        finalLabel     = new JLabel("Rs.0.00"); finalLabel.setFont(UITheme.FONT_TITLE); finalLabel.setForeground(UITheme.PRIMARY);

        billPanel.add(new JLabel("Subtotal:"));   billPanel.add(cartTotalLabel);
        billPanel.add(new JLabel("Discount:"));   billPanel.add(discountLabel);
        billPanel.add(new JLabel("Total Payable:")); billPanel.add(finalLabel);

        JLabel hint = new JLabel("Tip: Select a row to place order for that item only, or place order for all items.");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_SECONDARY);

        JButton clearBtn = UITheme.dangerButton("Clear Cart");
        clearBtn.addActionListener(e -> clearCart());
        JButton orderBtn = UITheme.successButton("Place Order");
        orderBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        orderBtn.addActionListener(e -> handlePlaceOrder());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(UITheme.BG_MAIN);
        btnRow.add(clearBtn);
        btnRow.add(orderBtn);

        JPanel bottom = new JPanel(new BorderLayout(10, 8));
        bottom.setBackground(UITheme.BG_MAIN);
        bottom.add(couponPanel, BorderLayout.NORTH);
        bottom.add(billPanel,   BorderLayout.CENTER);

        JPanel belowBill = new JPanel(new BorderLayout());
        belowBill.setBackground(UITheme.BG_MAIN);
        belowBill.add(hint,   BorderLayout.WEST);
        belowBill.add(btnRow, BorderLayout.EAST);
        bottom.add(belowBill, BorderLayout.SOUTH);

        panel.add(scroll,  BorderLayout.CENTER);
        panel.add(bottom,  BorderLayout.SOUTH);
        return panel;
    }

    private void addToCart(models.MenuItem item, int qty) {
        cart.merge(item.getId(),
            new CartItem(item, qty),
            (existing, newItem) -> { existing.setQuantity(existing.getQuantity() + qty); return existing; });
        refreshCartTable();
        updateCartTabTitle();
        JOptionPane.showMessageDialog(this,
            qty + "x " + item.getName() + " added to cart!",
            "Added to Cart", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshCartTable() {
        cartTableModel.setRowCount(0);
        int i = 1;
        double total = 0;
        for (CartItem ci : cart.values()) {
            cartTableModel.addRow(new Object[]{
                i++,
                ci.getMenuItem().getName(),
                ci.getMenuItem().getPriceFormatted(),
                ci.getQuantity(),
                String.format("Rs.%.2f", ci.getSubtotal()),
                "X Remove"
            });
            total += ci.getSubtotal();
        }
        double discount = appliedDiscount > 0 ? total * appliedDiscount / 100 : 0;
        cartTotalLabel.setText(String.format("Rs.%.2f", total));
        discountLabel.setText("-" + String.format("Rs.%.2f", discount));
        finalLabel.setText(String.format("Rs.%.2f", Math.max(0, total - discount)));
        updateCartTabTitle();
    }

    private void updateCartTabTitle() {
        tabs.setTitleAt(1, "Cart (" + cart.size() + ")");
        cartCountLabel.setText("Cart: " + cart.size() + " items");
    }

    private void applyCoupon() {
        String code = couponField.getText().trim().toUpperCase();
        if (code.isEmpty()) { showError("Enter a coupon code."); return; }
        double total = cart.values().stream().mapToDouble(CartItem::getSubtotal).sum();
        Coupon coupon = orderCtrl.validateCoupon(code, total);
        if (coupon != null) {
            appliedDiscount = coupon.getDiscountPercent();
            appliedCoupon   = code;
            refreshCartTable();
            JOptionPane.showMessageDialog(this,
                "Coupon applied! " + coupon.getDiscountPercent() + "% discount.",
                "Coupon Applied", JOptionPane.INFORMATION_MESSAGE);
        } else {
            showError("Invalid or expired coupon, or order total too low.");
        }
    }

    private void removeCoupon() {
        appliedDiscount = 0;
        appliedCoupon   = null;
        couponField.setText("");
        refreshCartTable();
    }

    private void clearCart() {
        if (cart.isEmpty()) return;
        if (JOptionPane.showConfirmDialog(this, "Clear entire cart?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            cart.clear();
            appliedDiscount = 0;
            appliedCoupon   = null;
            couponField.setText("");
            refreshCartTable();
        }
    }

    // ── PLACE ORDER ───────────────────────────────────────────────────────────
    private void handlePlaceOrder() {
        if (cart.isEmpty()) { showError("Your cart is empty!"); return; }

        // Check if user selected a specific row or all items
        int selectedRow = cartTable.getSelectedRow();
        List<CartItem> itemsToOrder;
        if (selectedRow >= 0) {
            String selectedName = (String) cartTableModel.getValueAt(selectedRow, 1);
            itemsToOrder = new ArrayList<>();
            for (CartItem ci : cart.values()) {
                if (ci.getMenuItem().getName().equals(selectedName)) {
                    itemsToOrder.add(ci);
                    break;
                }
            }
            if (itemsToOrder.isEmpty()) {
                itemsToOrder = new ArrayList<>(cart.values());
            }
        } else {
            itemsToOrder = new ArrayList<>(cart.values());
        }

        double total    = itemsToOrder.stream().mapToDouble(CartItem::getSubtotal).sum();
        double discount = appliedDiscount > 0 ? total * appliedDiscount / 100 : 0;
        double finalAmt = Math.max(0, total - discount);

        // Payment dialog
        JPanel payPanel = new JPanel();
        payPanel.setLayout(new BoxLayout(payPanel, BoxLayout.Y_AXIS));
        payPanel.setBorder(new EmptyBorder(10, 5, 5, 5));

        payPanel.add(new JLabel("<html><b>Order Summary</b></html>"));
        payPanel.add(Box.createVerticalStrut(6));
        payPanel.add(new JLabel("Items: " + itemsToOrder.size()));
        payPanel.add(new JLabel("Subtotal: Rs." + String.format("%.2f", total)));
        if (discount > 0)
            payPanel.add(new JLabel("Discount: -Rs." + String.format("%.2f", discount)));
        payPanel.add(new JLabel("<html><b>Total Payable: Rs." + String.format("%.2f", finalAmt) + "</b></html>"));
        payPanel.add(Box.createVerticalStrut(12));

        // Payment mode
        String[] modes = {"UPI", "Cash", "Card"};
        JComboBox<String> modeBox = new JComboBox<>(modes);
        modeBox.setFont(UITheme.FONT_BODY);

        JTextField upiField = UITheme.styledTextField("yourname@paytm or 9876543210@upi");
        upiField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel upiNote = new JLabel("<html><small>Format: name@paytm / number@upi / name@gpay</small></html>");
        upiNote.setFont(UITheme.FONT_SMALL);
        upiNote.setForeground(UITheme.TEXT_SECONDARY);

        payPanel.add(new JLabel("Payment Mode:"));
        payPanel.add(Box.createVerticalStrut(4));
        payPanel.add(modeBox);
        payPanel.add(Box.createVerticalStrut(10));
        payPanel.add(new JLabel("UPI ID (required if paying by UPI):"));
        payPanel.add(Box.createVerticalStrut(4));
        payPanel.add(upiField);
        payPanel.add(Box.createVerticalStrut(3));
        payPanel.add(upiNote);
        payPanel.add(Box.createVerticalStrut(10));

        JTextArea instrArea = new JTextArea(2, 20);
        instrArea.setFont(UITheme.FONT_BODY);
        instrArea.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        instrArea.setLineWrap(true);
        payPanel.add(new JLabel("Special Instructions (optional):"));
        payPanel.add(Box.createVerticalStrut(4));
        payPanel.add(new JScrollPane(instrArea));

        int result = JOptionPane.showConfirmDialog(this, payPanel,
            "Confirm Payment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String payMode = (String) modeBox.getSelectedItem();
        String upiId   = upiField.getText().trim();
        String instrs  = instrArea.getText().trim();

        // ── Validate UPI ID format ────────────────────────────────────────────
        if ("UPI".equals(payMode)) {
            if (upiId.isEmpty()) {
                showError("Please enter your UPI ID to proceed with UPI payment.");
                return;
            }
            if (!upiId.matches("^[a-zA-Z0-9._-]+@[a-zA-Z]+$")) {
                showError("Invalid UPI ID format!\n\nValid examples:\n  name@paytm\n  9876543210@upi\n  name@gpay\n  name@okaxis");
                return;
            }
        }

        // Place order
        int orderId = orderCtrl.placeOrder(user.getId(), itemsToOrder, appliedCoupon, discount, instrs);
        if (orderId == -1) { showError("Failed to place order. Please try again."); return; }

        // Process payment
        orderCtrl.processPayment(orderId, upiId, payMode);

        // Remove ordered items from cart
        for (CartItem ci : itemsToOrder) {
            cart.remove(ci.getMenuItem().getId());
        }
        if (selectedRow < 0) {
            appliedDiscount = 0;
            appliedCoupon   = null;
            couponField.setText("");
        }
        refreshCartTable();

        // Show token number
        Order order = orderCtrl.getOrderById(orderId);
        showTokenDialog(order, orderId);
    }

    private void showTokenDialog(Order order, int orderId) {
        JPanel panel = new JPanel(new GridLayout(6, 1, 0, 8));
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel tokenLbl = new JLabel("TOKEN #" + (order != null ? order.getTokenNumber() : "?"),
            SwingConstants.CENTER);
        tokenLbl.setFont(new Font("Segoe UI", Font.BOLD, 52));
        tokenLbl.setForeground(UITheme.PRIMARY);

        JLabel orderLbl   = new JLabel("Order ID: #" + orderId, SwingConstants.CENTER);
        JLabel payLbl     = new JLabel("Payment: Confirmed", SwingConstants.CENTER);
        payLbl.setForeground(UITheme.SUCCESS);
        payLbl.setFont(UITheme.FONT_H3);
        JLabel statusLbl  = new JLabel("Status: Preparing your food...", SwingConstants.CENTER);
        JLabel waitLbl    = new JLabel("<html><center>Please wait for your token number<br>to be called at the counter.</center></html>",
            SwingConstants.CENTER);
        JLabel adminLbl   = new JLabel("<html><center><i>Admin will update status when food is ready.</i></center></html>",
            SwingConstants.CENTER);
        adminLbl.setForeground(UITheme.TEXT_SECONDARY);
        adminLbl.setFont(UITheme.FONT_SMALL);

        panel.add(tokenLbl);
        panel.add(orderLbl);
        panel.add(payLbl);
        panel.add(statusLbl);
        panel.add(waitLbl);
        panel.add(adminLbl);

        JOptionPane.showMessageDialog(this, panel,
            "Order Placed Successfully!", JOptionPane.PLAIN_MESSAGE);
    }

    // ── ORDERS TAB ────────────────────────────────────────────────────────────
    private JPanel buildOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("My Orders");
        title.setFont(UITheme.FONT_H2);
        title.setForeground(UITheme.SECONDARY);

        JButton refreshBtn = UITheme.secondaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadOrders());

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(title,      BorderLayout.WEST);
        topRow.add(refreshBtn, BorderLayout.EAST);

        String[] cols = {"Token#", "Order ID", "Date", "Total", "Discount", "Final", "Status", "Payment", "Action"};
        ordersTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable ordersTable = new JTable(ordersTableModel);
        UITheme.styleTable(ordersTable);

        ordersTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = ordersTable.rowAtPoint(e.getPoint());
                int col = ordersTable.columnAtPoint(e.getPoint());
                if (row < 0) return;
                int orderId = (int) ordersTableModel.getValueAt(row, 1);
                if (e.getClickCount() == 2 || col == 8) {
                    showOrderActions(orderId, (String) ordersTableModel.getValueAt(row, 6));
                }
            }
        });

        JScrollPane scroll = new JScrollPane(ordersTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));

        JLabel tip = new JLabel("Double-click any order to view receipt, cancel, or rate items.");
        tip.setFont(UITheme.FONT_SMALL);
        tip.setForeground(UITheme.TEXT_SECONDARY);

        panel.add(topRow, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(tip,    BorderLayout.SOUTH);
        return panel;
    }

    private void loadOrders() {
        ordersTableModel.setRowCount(0);
        for (Order o : orderCtrl.getOrdersByUser(user.getId())) {
            ordersTableModel.addRow(new Object[]{
                "#" + o.getTokenNumber(),
                o.getId(),
                o.getOrderDate().toString().substring(0, 19),
                o.getTotalFormatted(),
                o.getDiscountFormatted(),
                o.getFinalFormatted(),
                o.getStatus(),
                o.getPaymentStatus(),
                "View / Action"
            });
        }
    }

    private void showOrderActions(int orderId, String status) {
        Order order = orderCtrl.getOrderById(orderId);
        if (order == null) return;
        List<OrderItem> items = orderCtrl.getOrderItems(orderId);

        String[] options;
        if ("Preparing".equals(order.getStatus())) {
            options = new String[]{"View Receipt", "Rate Items", "Cancel Order", "Close"};
        } else {
            options = new String[]{"View Receipt", "Rate Items", "Close"};
        }

        int choice = JOptionPane.showOptionDialog(this,
            "Order #" + orderId + "  |  Token #" + order.getTokenNumber() +
            "\nStatus: " + order.getStatus(),
            "Order Actions",
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
            null, options, options[0]);

        if (choice == 0) showReceiptDialog(order, items);
        else if (choice == 1) showRatingDialog(orderId, items);
        else if (choice == 2 && "Preparing".equals(order.getStatus())) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel this order?",
                "Cancel Order", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (orderCtrl.cancelOrder(orderId)) {
                    showInfo("Order cancelled successfully.");
                    loadOrders();
                } else {
                    showError("Cannot cancel order at this stage.");
                }
            }
        }
    }

    private void showReceiptDialog(Order order, List<OrderItem> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("============================================\n");
        sb.append("         FOODIEEXPRESS CANTEEN\n");
        sb.append("============================================\n\n");
        sb.append(String.format("TOKEN NUMBER  : #%d%n",  order.getTokenNumber()));
        sb.append(String.format("Order ID      : #%d%n",  order.getId()));
        sb.append(String.format("Date          : %s%n",   order.getOrderDate().toString().substring(0, 19)));
        sb.append(String.format("Customer      : %s%n",   user.getName()));
        sb.append(String.format("Status        : %s%n",   order.getStatus()));
        sb.append(String.format("Payment       : %s (%s)%n",
            order.getPaymentStatus(),
            order.getPaymentMode() != null ? order.getPaymentMode() : ""));
        if (order.getUpiId() != null && !order.getUpiId().isEmpty())
            sb.append(String.format("UPI ID        : %s%n", order.getUpiId()));
        if (order.getCouponCode() != null)
            sb.append(String.format("Coupon        : %s%n", order.getCouponCode()));
        if (order.getSpecialInstructions() != null && !order.getSpecialInstructions().isEmpty())
            sb.append(String.format("Instructions  : %s%n", order.getSpecialInstructions()));
        sb.append("\n--------------------------------------------\n");
        sb.append(String.format("%-22s %4s  %9s%n", "Item", "Qty", "Subtotal"));
        sb.append("--------------------------------------------\n");
        for (OrderItem oi : items) {
            String n = oi.getMenuName();
            if (n != null && n.length() > 22) n = n.substring(0, 19) + "...";
            sb.append(String.format("%-22s %4d  %9s%n", n, oi.getQuantity(), oi.getSubtotalFormatted()));
        }
        sb.append("--------------------------------------------\n");
        sb.append(String.format("%-22s       %9s%n", "Subtotal",   order.getTotalFormatted()));
        if (order.getDiscountAmount() > 0)
            sb.append(String.format("%-22s       %9s%n", "Discount", "-" + order.getDiscountFormatted()));
        sb.append(String.format("%-22s       %9s%n", "TOTAL PAID", order.getFinalFormatted()));
        sb.append("\n  Thank you! Come again! Have a great meal!\n");

        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(UITheme.FONT_MONO);
        ta.setEditable(false);
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(440, 400));
        JOptionPane.showMessageDialog(this, sp,
            "Receipt - Order #" + order.getId(), JOptionPane.PLAIN_MESSAGE);
    }

    private void showRatingDialog(int orderId, List<OrderItem> items) {
        if (items.isEmpty()) { showInfo("No items to rate."); return; }
        boolean rated = false;
        for (OrderItem oi : items) {
            if (menuCtrl.hasRatedItem(user.getId(), oi.getMenuId(), orderId)) continue;
            String[] stars = {"1 Star", "2 Stars", "3 Stars", "4 Stars", "5 Stars"};
            JPanel rp = new JPanel(new GridLayout(4, 1, 0, 8));
            rp.setBorder(new EmptyBorder(10, 5, 5, 5));
            rp.add(new JLabel("Rate: " + oi.getMenuName()));
            JComboBox<String> starBox = new JComboBox<>(stars);
            rp.add(starBox);
            JTextArea reviewArea = new JTextArea(2, 20);
            reviewArea.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
            rp.add(new JLabel("Review (optional):"));
            rp.add(new JScrollPane(reviewArea));
            int res = JOptionPane.showConfirmDialog(this, rp, "Rate Item", JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                int rating = starBox.getSelectedIndex() + 1;
                menuCtrl.addRating(user.getId(), oi.getMenuId(), orderId, rating, reviewArea.getText().trim());
                rated = true;
            }
        }
        if (rated) {
            showInfo("Thank you for your ratings!");
            loadMenu(searchField.getText(), vegOnlyBox.isSelected());
        }
    }

    // ── FAVOURITES TAB ────────────────────────────────────────────────────────
    private JPanel buildFavouritesTab() {
        favouritesPanel = new JPanel(new BorderLayout(0, 10));
        favouritesPanel.setBackground(UITheme.BG_MAIN);
        favouritesPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        JLabel lbl = new JLabel("Loading favourites...");
        lbl.setFont(UITheme.FONT_H3);
        favouritesPanel.add(lbl, BorderLayout.CENTER);
        return favouritesPanel;
    }

    private void loadFavourites() {
        favouritesPanel.removeAll();
        List<models.MenuItem> favs = menuCtrl.getFavouriteItems(user.getId());

        JLabel title = new JLabel("My Favourite Items (" + favs.size() + ")");
        title.setFont(UITheme.FONT_H2);
        title.setForeground(UITheme.PRIMARY);
        favouritesPanel.add(title, BorderLayout.NORTH);

        if (favs.isEmpty()) {
            JLabel empty = new JLabel("No favourites yet! Click the heart on any food item.");
            empty.setFont(UITheme.FONT_H3);
            empty.setForeground(UITheme.TEXT_SECONDARY);
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            favouritesPanel.add(empty, BorderLayout.CENTER);
        } else {
            JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 14, 14));
            grid.setBackground(UITheme.BG_MAIN);
            for (models.MenuItem item : favs) grid.add(buildMenuCard(item));
            JScrollPane scroll = new JScrollPane(grid);
            scroll.setBorder(null);
            favouritesPanel.add(scroll, BorderLayout.CENTER);
        }
        favouritesPanel.revalidate();
        favouritesPanel.repaint();
    }

    // ── PROFILE TAB ───────────────────────────────────────────────────────────
    private JPanel buildProfileTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(30, 50, 30, 50));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            new EmptyBorder(25, 30, 25, 30)));

        JLabel title = new JLabel("My Profile");
        title.setFont(UITheme.FONT_H2);
        title.setForeground(UITheme.SECONDARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emailLbl = new JLabel("Email: " + user.getEmail());
        emailLbl.setFont(UITheme.FONT_BODY);
        emailLbl.setForeground(UITheme.TEXT_SECONDARY);
        emailLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        profileNameField  = UITheme.styledTextField("Full name");
        profilePhoneField = UITheme.styledTextField("Phone number");
        profilePassField  = UITheme.styledPasswordField();

        profileNameField.setText(user.getName());
        profilePhoneField.setText(user.getPhone());

        profileNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        profilePhoneField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        profilePassField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        profileNameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        profilePhoneField.setAlignmentX(Component.LEFT_ALIGNMENT);
        profilePassField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton saveBtn = UITheme.successButton("Save Changes");
        saveBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBtn.addActionListener(e -> saveProfile());

        form.add(title);         form.add(Box.createVerticalStrut(8));
        form.add(emailLbl);      form.add(Box.createVerticalStrut(18));
        form.add(UITheme.fieldLabel("Full Name"));    form.add(Box.createVerticalStrut(5));
        form.add(profileNameField);                   form.add(Box.createVerticalStrut(12));
        form.add(UITheme.fieldLabel("Phone Number")); form.add(Box.createVerticalStrut(5));
        form.add(profilePhoneField);                  form.add(Box.createVerticalStrut(12));
        form.add(UITheme.fieldLabel("New Password (leave blank to keep current)"));
        form.add(Box.createVerticalStrut(5));
        form.add(profilePassField); form.add(Box.createVerticalStrut(18));
        form.add(saveBtn);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER));
        center.setBackground(UITheme.BG_MAIN);
        center.add(form);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void saveProfile() {
        String name  = profileNameField.getText().trim();
        String phone = profilePhoneField.getText().trim();
        String pass  = new String(profilePassField.getPassword());

        if (name.isEmpty() || phone.isEmpty()) {
            showError("Name and phone cannot be empty.");
            return;
        }
        if (!phone.matches("\\d{10}")) {
            showError("Phone number must be exactly 10 digits.");
            return;
        }
        if (userCtrl.updateProfile(user.getId(), name, phone, pass.isEmpty() ? null : pass)) {
            user.setName(name);
            user.setPhone(phone);
            setTitle("FoodieExpress - Welcome, " + user.getName());
            showInfo("Profile updated successfully!");
        } else {
            showError("Failed to update profile.");
        }
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────
    private void loadImageFromFile(String path, JLabel lbl) {
        new Thread(() -> {
            try {
                java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(new java.io.File(path));
                if (img != null) {
                    Image scaled = img.getScaledInstance(220, 130, Image.SCALE_SMOOTH);
                    SwingUtilities.invokeLater(() -> {
                        lbl.setIcon(new ImageIcon(scaled));
                        lbl.setText("");
                    });
                }
            } catch (Exception ignored) {}
        }).start();
    }

    private String getCategoryEmoji(models.MenuItem item) {
        String n = item.getName().toLowerCase();
        if (n.contains("burger"))   return "🍔";
        if (n.contains("pizza"))    return "🍕";
        if (n.contains("biryani"))  return "🍚";
        if (n.contains("dosa"))     return "🥞";
        if (n.contains("idli"))     return "🍱";
        if (n.contains("pasta"))    return "🍝";
        if (n.contains("roll") || n.contains("samosa")) return "🥐";
        if (n.contains("tikka") || n.contains("chicken")) return "🍗";
        if (n.contains("lassi") || n.contains("coffee") || n.contains("shake")) return "🥤";
        if (n.contains("gulab") || n.contains("sweet")) return "🍮";
        if (n.contains("sandwich") || n.contains("fries")) return "🥪";
        String cat = item.getCategory().toLowerCase();
        if (cat.contains("beverage"))  return "🥤";
        if (cat.contains("dessert"))   return "🍨";
        if (cat.contains("starter"))   return "🥗";
        if (cat.contains("south"))     return "🍛";
        if (cat.contains("north"))     return "🫕";
        return "🍽";
    }

    private void logout() {
        dispose();
        new LoginFrame().setVisible(true);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
