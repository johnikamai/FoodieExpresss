package controllers;

import database.DatabaseConnection;
import models.MenuItem;
import models.Rating;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuController {
    private final Connection conn;

    public MenuController() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public List<MenuItem> getAllMenuItems() {
        return fetchItems("SELECT m.*, COALESCE(AVG(r.rating),0) as avg_rating " +
            "FROM menu m LEFT JOIN ratings r ON m.id=r.menu_id " +
            "WHERE m.available=TRUE GROUP BY m.id ORDER BY m.category, m.name", null);
    }

    public List<MenuItem> searchMenuItems(String keyword) {
        String pattern = "%" + keyword.trim() + "%";
        String sql = "SELECT m.*, COALESCE(AVG(r.rating),0) as avg_rating " +
            "FROM menu m LEFT JOIN ratings r ON m.id=r.menu_id " +
            "WHERE m.available=TRUE AND (m.name LIKE ? OR m.category LIKE ? OR m.description LIKE ?) " +
            "GROUP BY m.id ORDER BY m.category, m.name";
        List<MenuItem> items = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern); ps.setString(2, pattern); ps.setString(3, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) items.add(mapItem(rs));
        } catch (SQLException e) { System.err.println("searchMenuItems: " + e.getMessage()); }
        return items;
    }

    public List<MenuItem> getVegItems() {
        return fetchItems("SELECT m.*, COALESCE(AVG(r.rating),0) as avg_rating " +
            "FROM menu m LEFT JOIN ratings r ON m.id=r.menu_id " +
            "WHERE m.available=TRUE AND m.is_veg=TRUE GROUP BY m.id ORDER BY m.category, m.name", null);
    }

    public List<MenuItem> getFavouriteItems(int userId) {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT m.*, COALESCE(AVG(r.rating),0) as avg_rating " +
            "FROM menu m JOIN favourites f ON m.id=f.menu_id " +
            "LEFT JOIN ratings r ON m.id=r.menu_id " +
            "WHERE f.user_id=? AND m.available=TRUE GROUP BY m.id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) items.add(mapItem(rs));
        } catch (SQLException e) { System.err.println("getFavouriteItems: " + e.getMessage()); }
        return items;
    }

    public MenuItem getMenuItemById(int id) {
        String sql = "SELECT m.*, COALESCE(AVG(r.rating),0) as avg_rating " +
            "FROM menu m LEFT JOIN ratings r ON m.id=r.menu_id WHERE m.id=? GROUP BY m.id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapItem(rs);
        } catch (SQLException e) { System.err.println("getMenuItemById: " + e.getMessage()); }
        return null;
    }

    public boolean addMenuItem(String name, String desc, double price, String category, String imagePath, boolean isVeg, int prepTime) {
        String sql = "INSERT INTO menu (name, description, price, category, image_path, is_veg, preparation_time) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name); ps.setString(2, desc); ps.setDouble(3, price);
            ps.setString(4, category); ps.setString(5, imagePath);
            ps.setBoolean(6, isVeg); ps.setInt(7, prepTime);
            ps.executeUpdate(); return true;
        } catch (SQLException e) { System.err.println("addMenuItem: " + e.getMessage()); return false; }
    }

    public boolean updateMenuItem(int id, String name, String desc, double price, String category, String imagePath, boolean isVeg, int prepTime) {
        String sql = "UPDATE menu SET name=?,description=?,price=?,category=?,image_path=?,is_veg=?,preparation_time=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name); ps.setString(2, desc); ps.setDouble(3, price);
            ps.setString(4, category); ps.setString(5, imagePath);
            ps.setBoolean(6, isVeg); ps.setInt(7, prepTime); ps.setInt(8, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("updateMenuItem: " + e.getMessage()); return false; }
    }

    public boolean deleteMenuItem(int id) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE menu SET available=FALSE WHERE id=?")) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public List<MenuItem> getAllMenuItemsForAdmin() {
        return fetchItems("SELECT m.*, COALESCE(AVG(r.rating),0) as avg_rating " +
            "FROM menu m LEFT JOIN ratings r ON m.id=r.menu_id GROUP BY m.id ORDER BY m.category, m.name", null);
    }

    // ── Favourites ────────────────────────────────────────────────────────────
    public boolean addFavourite(int userId, int menuId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT IGNORE INTO favourites (user_id, menu_id) VALUES (?,?)")) {
            ps.setInt(1, userId); ps.setInt(2, menuId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean removeFavourite(int userId, int menuId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM favourites WHERE user_id=? AND menu_id=?")) {
            ps.setInt(1, userId); ps.setInt(2, menuId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean isFavourite(int userId, int menuId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id FROM favourites WHERE user_id=? AND menu_id=?")) {
            ps.setInt(1, userId); ps.setInt(2, menuId);
            return ps.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    // ── Ratings ───────────────────────────────────────────────────────────────
    public boolean addRating(int userId, int menuId, int orderId, int rating, String review) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO ratings (user_id, menu_id, order_id, rating, review) VALUES (?,?,?,?,?)")) {
            ps.setInt(1, userId); ps.setInt(2, menuId); ps.setInt(3, orderId);
            ps.setInt(4, rating); ps.setString(5, review);
            ps.executeUpdate(); return true;
        } catch (SQLException e) { System.err.println("addRating: " + e.getMessage()); return false; }
    }

    public List<Rating> getRatingsForItem(int menuId) {
        List<Rating> ratings = new ArrayList<>();
        String sql = "SELECT r.*, u.name as user_name FROM ratings r " +
            "JOIN users u ON r.user_id=u.id WHERE r.menu_id=? ORDER BY r.created_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, menuId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Rating rating = new Rating();
                rating.setId(rs.getInt("id")); rating.setUserId(rs.getInt("user_id"));
                rating.setMenuId(rs.getInt("menu_id")); rating.setOrderId(rs.getInt("order_id"));
                rating.setRating(rs.getInt("rating")); rating.setReview(rs.getString("review"));
                rating.setCreatedAt(rs.getTimestamp("created_at"));
                rating.setUserName(rs.getString("user_name"));
                ratings.add(rating);
            }
        } catch (SQLException e) { System.err.println("getRatingsForItem: " + e.getMessage()); }
        return ratings;
    }

    public boolean hasRatedItem(int userId, int menuId, int orderId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id FROM ratings WHERE user_id=? AND menu_id=? AND order_id=?")) {
            ps.setInt(1, userId); ps.setInt(2, menuId); ps.setInt(3, orderId);
            return ps.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    // ── Top selling items for admin ───────────────────────────────────────────
    public List<String[]> getTopSellingItems(int limit) {
        List<String[]> result = new ArrayList<>();
        String sql = "SELECT m.name, m.category, SUM(oi.quantity) as total_qty, " +
            "SUM(oi.subtotal) as total_revenue FROM order_items oi " +
            "JOIN menu m ON oi.menu_id=m.id GROUP BY m.id ORDER BY total_qty DESC LIMIT ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                result.add(new String[]{
                    rs.getString("name"), rs.getString("category"),
                    String.valueOf(rs.getInt("total_qty")),
                    String.format("₹%.2f", rs.getDouble("total_revenue"))
                });
            }
        } catch (SQLException e) { System.err.println("getTopSellingItems: " + e.getMessage()); }
        return result;
    }

    private List<MenuItem> fetchItems(String sql, Object param) {
        List<MenuItem> items = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            if (param != null) ps.setObject(1, param);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) items.add(mapItem(rs));
        } catch (SQLException e) { System.err.println("fetchItems: " + e.getMessage()); }
        return items;
    }

    private MenuItem mapItem(ResultSet rs) throws SQLException {
        String imgPath = null; try { imgPath = rs.getString("image_path"); } catch (SQLException ignored) {}
        boolean isVeg = true; try { isVeg = rs.getBoolean("is_veg"); } catch (SQLException ignored) {}
        int prepTime = 10; try { prepTime = rs.getInt("preparation_time"); } catch (SQLException ignored) {}
        double avgRating = 0; try { avgRating = rs.getDouble("avg_rating"); } catch (SQLException ignored) {}
        MenuItem item = new MenuItem(rs.getInt("id"), rs.getString("name"), rs.getString("description"),
            rs.getDouble("price"), rs.getString("category"), rs.getBoolean("available"), imgPath, isVeg, prepTime);
        item.setAverageRating(avgRating);
        return item;
    }
}
