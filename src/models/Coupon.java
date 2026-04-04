package models;

public class Coupon {
    private int id;
    private String code;
    private int discountPercent;
    private double minOrderAmount;
    private int maxUses;
    private int usedCount;
    private boolean active;

    public Coupon() {}

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }
    public String getCode()                 { return code; }
    public void setCode(String code)        { this.code = code; }
    public int getDiscountPercent()         { return discountPercent; }
    public void setDiscountPercent(int d)   { this.discountPercent = d; }
    public double getMinOrderAmount()       { return minOrderAmount; }
    public void setMinOrderAmount(double m) { this.minOrderAmount = m; }
    public int getMaxUses()                 { return maxUses; }
    public void setMaxUses(int m)           { this.maxUses = m; }
    public int getUsedCount()               { return usedCount; }
    public void setUsedCount(int u)         { this.usedCount = u; }
    public boolean isActive()               { return active; }
    public void setActive(boolean a)        { this.active = a; }

    public boolean isValid(double orderAmount) {
        return active && usedCount < maxUses && orderAmount >= minOrderAmount;
    }

    public double calculateDiscount(double orderAmount) {
        return orderAmount * discountPercent / 100.0;
    }
}
