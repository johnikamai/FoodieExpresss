package models;

/**
 * CartItem - a wrapper around a MenuItem with an associated quantity.
 * Used only in-memory (not persisted until order is placed).
 */
public class CartItem {
    private MenuItem menuItem;
    private int quantity;

    public CartItem(MenuItem menuItem, int quantity) {
        this.menuItem = menuItem;
        this.quantity = quantity;
    }

    public MenuItem getMenuItem()             { return menuItem; }
    public void setMenuItem(MenuItem item)    { this.menuItem = item; }

    public int getQuantity()                  { return quantity; }
    public void setQuantity(int qty)          { this.quantity = qty; }

    /** Returns price × quantity. */
    public double getSubtotal() {
        return menuItem.getPrice() * quantity;
    }

    public String getSubtotalFormatted() {
        return String.format("₹%.2f", getSubtotal());
    }
}
