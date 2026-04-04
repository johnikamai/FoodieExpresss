package models;

/**
 * OrderItem - a line item within a placed order, persisted to order_items table.
 */
public class OrderItem {
    private int id;
    private int orderId;
    private int menuId;
    private int quantity;
    private double subtotal;
    private String menuName; // joined field for display

    public OrderItem() {}

    public OrderItem(int orderId, int menuId, int quantity, double subtotal) {
        this.orderId = orderId;
        this.menuId = menuId;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    // Getters & Setters
    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public int getOrderId()               { return orderId; }
    public void setOrderId(int orderId)   { this.orderId = orderId; }

    public int getMenuId()                { return menuId; }
    public void setMenuId(int menuId)     { this.menuId = menuId; }

    public int getQuantity()              { return quantity; }
    public void setQuantity(int qty)      { this.quantity = qty; }

    public double getSubtotal()           { return subtotal; }
    public void setSubtotal(double sub)   { this.subtotal = sub; }

    public String getMenuName()           { return menuName; }
    public void setMenuName(String n)     { this.menuName = n; }

    public String getSubtotalFormatted()  { return String.format("₹%.2f", subtotal); }
}
