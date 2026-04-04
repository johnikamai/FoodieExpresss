package models;

import java.sql.Timestamp;

public class Order {
    private int id;
    private int userId;
    private double totalAmount;
    private double discountAmount;
    private double finalAmount;
    private String status;
    private String paymentStatus;
    private String paymentMode;
    private String upiId;
    private int tokenNumber;
    private String couponCode;
    private String specialInstructions;
    private Timestamp orderDate;
    private String userName;

    public Order() {}

    public int getId()                              { return id; }
    public void setId(int id)                       { this.id = id; }
    public int getUserId()                          { return userId; }
    public void setUserId(int u)                    { this.userId = u; }
    public double getTotalAmount()                  { return totalAmount; }
    public void setTotalAmount(double a)            { this.totalAmount = a; }
    public double getDiscountAmount()               { return discountAmount; }
    public void setDiscountAmount(double d)         { this.discountAmount = d; }
    public double getFinalAmount()                  { return finalAmount; }
    public void setFinalAmount(double f)            { this.finalAmount = f; }
    public String getStatus()                       { return status; }
    public void setStatus(String s)                 { this.status = s; }
    public String getPaymentStatus()                { return paymentStatus; }
    public void setPaymentStatus(String p)          { this.paymentStatus = p; }
    public String getPaymentMode()                  { return paymentMode; }
    public void setPaymentMode(String m)            { this.paymentMode = m; }
    public String getUpiId()                        { return upiId; }
    public void setUpiId(String u)                  { this.upiId = u; }
    public int getTokenNumber()                     { return tokenNumber; }
    public void setTokenNumber(int t)               { this.tokenNumber = t; }
    public String getCouponCode()                   { return couponCode; }
    public void setCouponCode(String c)             { this.couponCode = c; }
    public String getSpecialInstructions()          { return specialInstructions; }
    public void setSpecialInstructions(String s)    { this.specialInstructions = s; }
    public Timestamp getOrderDate()                 { return orderDate; }
    public void setOrderDate(Timestamp d)           { this.orderDate = d; }
    public String getUserName()                     { return userName; }
    public void setUserName(String n)               { this.userName = n; }

    public String getTotalFormatted()               { return String.format("₹%.2f", totalAmount); }
    public String getFinalFormatted()               { return String.format("₹%.2f", finalAmount); }
    public String getDiscountFormatted()            { return String.format("₹%.2f", discountAmount); }
}
