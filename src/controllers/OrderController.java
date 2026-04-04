package controllers;

import database.DatabaseConnection;
import models.CartItem;
import models.Coupon;
import models.Order;
import models.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderController {
    private final Connection conn;

    public OrderController() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    // ── Token Number ──────────────────────────────────────────────────────────
    public int getNextTokenNumber() {
        try {
            // Reset token daily
            conn.prepareStatement("UPDATE token_counter SET last_token=0, last_reset=CURRENT_DATE " +
                "WHERE id=1 AND last_reset < CURRENT_DATE").executeUpdate();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE token_counter SET last_token=last_token+1 WHERE id=1");
            ps.executeUpdate();
            ResultSet rs = conn.prepareStatement("SELECT last_token FROM token_counter WHERE id=1").executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { System.err.println("getNextTokenNumber: " + e.getMessage()); }
        return 1;
    }

    // ── Coupon Validation ─────────────────────────────────────────────────────
    public Coupon validateCoupon(String code, double orderAmount) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM coupons WHERE code=? AND active=TRUE")) {
            ps.setString(1, code.trim().toUpperCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Coupon c = new Coupon();
                c.setId(rs.getInt("id")); c.setCode(rs.getString("code"));
                c.setDiscountPercent(rs.getInt("discount_percent"));
                c.setMinOrderAmount(rs.getDouble("min_order_amount"));
                c.setMaxUses(rs.getInt("max_uses")); c.setUsedCount(rs.getInt("used_count"));
                c.setActive(rs.getBoolean("active"));
                if (c.isValid(orderAmount)) return c;
            }
        } catch (SQLException e) { System.err.println("validateCoupon: " + e.getMessage()); }
        return null;
    }

    private void incrementCouponUsage(String code) {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE coupons SET used_count=used_count+1 WHERE code=?")) {
            ps.setString(1, code);
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("incrementCouponUsage: " + e.getMessage()); }
    }

    // ── Place Order ───────────────────────────────────────────────────────────
    public int placeOrder(int userId, List<CartItem> cartItems, String couponCode,
                          double discountAmount, String specialInstructions) {
        if (cartItems == null || cartItems.isEmpty()) return -1;
        double total = cartItems.stream().mapToDouble(CartItem::getSubtotal).sum();
        double finalAmount = Math.max(0, total - discountAmount);
        int tokenNumber = getNextTokenNumber();

        String orderSql = "INSERT INTO orders (user_id, total_amount, discount_amount, final_amount, " +
            "status, payment_status, payment_mode, token_number, coupon_code, special_instructions) " +
            "VALUES (?,?,?,?,'Preparing','Pending','Pending',?,?,?)";
        String itemSql = "INSERT INTO order_items (order_id, menu_id, quantity, subtotal) VALUES (?,?,?,?)";

        try {
            conn.setAutoCommit(false);
            int orderId;
            try (PreparedStatement ps = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId); ps.setDouble(2, total); ps.setDouble(3, discountAmount);
                ps.setDouble(4, finalAmount); ps.setInt(5, tokenNumber);
                ps.setString(6, couponCode); ps.setString(7, specialInstructions);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (!keys.next()) { conn.rollback(); return -1; }
                orderId = keys.getInt(1);
            }
            try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                for (CartItem ci : cartItems) {
                    ps.setInt(1, orderId); ps.setInt(2, ci.getMenuItem().getId());
                    ps.setInt(3, ci.getQuantity()); ps.setDouble(4, ci.getSubtotal());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit(); conn.setAutoCommit(true);
            if (couponCode != null && !couponCode.isEmpty()) incrementCouponUsage(couponCode);
            return orderId;
        } catch (SQLException e) {
            System.err.println("placeOrder: " + e.getMessage());
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) {}
            return -1;
        }
    }

    public boolean processPayment(int orderId, String upiId, String paymentMode) {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE orders SET payment_status='Paid', upi_id=?, payment_mode=? WHERE id=?")) {
            ps.setString(1, upiId); ps.setString(2, paymentMode); ps.setInt(3, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean updateOrderStatus(int orderId, String newStatus) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE orders SET status=? WHERE id=?")) {
            ps.setString(1, newStatus); ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean cancelOrder(int orderId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE orders SET status='Cancelled', payment_status='Refunded' WHERE id=? AND status='Preparing'")) {
            ps.setInt(1, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    // ── Fetch Orders ──────────────────────────────────────────────────────────
    public List<Order> getOrdersByUser(int userId) {
        return fetchOrders("SELECT o.*, u.name as user_name FROM orders o " +
            "JOIN users u ON o.user_id=u.id WHERE o.user_id=? ORDER BY o.order_date DESC", userId);
    }

    public List<Order> getAllOrders() {
        return fetchOrders("SELECT o.*, u.name as user_name FROM orders o " +
            "JOIN users u ON o.user_id=u.id ORDER BY o.order_date DESC", null);
    }

    public List<Order> searchOrders(String keyword) {
        String pattern = "%" + keyword.trim() + "%";
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, u.name as user_name FROM orders o " +
            "JOIN users u ON o.user_id=u.id " +
            "WHERE u.name LIKE ? OR o.status LIKE ? OR o.payment_status LIKE ? OR CAST(o.token_number AS CHAR) LIKE ? " +
            "ORDER BY o.order_date DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern); ps.setString(2, pattern);
            ps.setString(3, pattern); ps.setString(4, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) orders.add(mapOrder(rs));
        } catch (SQLException e) { System.err.println("searchOrders: " + e.getMessage()); }
        return orders;
    }

    public Order getOrderById(int orderId) {
        List<Order> orders = fetchOrders("SELECT o.*, u.name as user_name FROM orders o " +
            "JOIN users u ON o.user_id=u.id WHERE o.id=?", orderId);
        return orders.isEmpty() ? null : orders.get(0);
    }

    public List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.*, m.name as menu_name FROM order_items oi " +
            "JOIN menu m ON oi.menu_id=m.id WHERE oi.order_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderItem oi = new OrderItem(rs.getInt("order_id"), rs.getInt("menu_id"),
                    rs.getInt("quantity"), rs.getDouble("subtotal"));
                oi.setId(rs.getInt("id")); oi.setMenuName(rs.getString("menu_name"));
                items.add(oi);
            }
        } catch (SQLException e) { System.err.println("getOrderItems: " + e.getMessage()); }
        return items;
    }

    // ── Analytics ─────────────────────────────────────────────────────────────
    public double getTotalSales() {
        try (ResultSet rs = conn.createStatement().executeQuery(
                "SELECT COALESCE(SUM(final_amount),0) FROM orders WHERE payment_status='Paid'")) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {}
        return 0;
    }

    public int getTotalOrderCount() {
        try (ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM orders")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {}
        return 0;
    }

    public int getTodayOrderCount() {
        try (ResultSet rs = conn.createStatement().executeQuery(
                "SELECT COUNT(*) FROM orders WHERE DATE(order_date)=CURRENT_DATE")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {}
        return 0;
    }

    public double getTodaySales() {
        try (ResultSet rs = conn.createStatement().executeQuery(
                "SELECT COALESCE(SUM(final_amount),0) FROM orders WHERE DATE(order_date)=CURRENT_DATE AND payment_status='Paid'")) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {}
        return 0;
    }

    public List<String[]> getMonthlySales() {
        List<String[]> data = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(order_date,'%b %Y') as month, " +
            "COUNT(*) as orders, COALESCE(SUM(final_amount),0) as revenue " +
            "FROM orders WHERE payment_status='Paid' " +
            "GROUP BY YEAR(order_date), MONTH(order_date) ORDER BY order_date DESC LIMIT 6";
        try (ResultSet rs = conn.createStatement().executeQuery(sql)) {
            while (rs.next()) {
                data.add(new String[]{rs.getString("month"),
                    String.valueOf(rs.getInt("orders")),
                    String.format("₹%.2f", rs.getDouble("revenue"))});
            }
        } catch (SQLException e) { System.err.println("getMonthlySales: " + e.getMessage()); }
        return data;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private List<Order> fetchOrders(String sql, Object param) {
        List<Order> orders = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) ps.setObject(1, param);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) orders.add(mapOrder(rs));
        } catch (SQLException e) { System.err.println("fetchOrders: " + e.getMessage()); }
        return orders;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id")); o.setUserId(rs.getInt("user_id"));
        o.setTotalAmount(rs.getDouble("total_amount"));
        try { o.setDiscountAmount(rs.getDouble("discount_amount")); } catch (SQLException ignored) {}
        try { o.setFinalAmount(rs.getDouble("final_amount")); } catch (SQLException ignored) { o.setFinalAmount(o.getTotalAmount()); }
        o.setStatus(rs.getString("status")); o.setPaymentStatus(rs.getString("payment_status"));
        try { o.setPaymentMode(rs.getString("payment_mode")); } catch (SQLException ignored) {}
        try { o.setUpiId(rs.getString("upi_id")); } catch (SQLException ignored) {}
        try { o.setTokenNumber(rs.getInt("token_number")); } catch (SQLException ignored) {}
        try { o.setCouponCode(rs.getString("coupon_code")); } catch (SQLException ignored) {}
        try { o.setSpecialInstructions(rs.getString("special_instructions")); } catch (SQLException ignored) {}
        o.setOrderDate(rs.getTimestamp("order_date"));
        try { o.setUserName(rs.getString("user_name")); } catch (SQLException ignored) {}
        return o;
    }
}
