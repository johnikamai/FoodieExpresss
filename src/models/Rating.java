package models;

import java.sql.Timestamp;

public class Rating {
    private int id;
    private int userId;
    private int menuId;
    private int orderId;
    private int rating;
    private String review;
    private Timestamp createdAt;
    private String userName;
    private String menuName;

    public Rating() {}

    public int getId()                  { return id; }
    public void setId(int id)           { this.id = id; }
    public int getUserId()              { return userId; }
    public void setUserId(int u)        { this.userId = u; }
    public int getMenuId()              { return menuId; }
    public void setMenuId(int m)        { this.menuId = m; }
    public int getOrderId()             { return orderId; }
    public void setOrderId(int o)       { this.orderId = o; }
    public int getRating()              { return rating; }
    public void setRating(int r)        { this.rating = r; }
    public String getReview()           { return review; }
    public void setReview(String r)     { this.review = r; }
    public Timestamp getCreatedAt()     { return createdAt; }
    public void setCreatedAt(Timestamp t){ this.createdAt = t; }
    public String getUserName()         { return userName; }
    public void setUserName(String n)   { this.userName = n; }
    public String getMenuName()         { return menuName; }
    public void setMenuName(String n)   { this.menuName = n; }

    public String getStars() {
        return "★".repeat(rating) + "☆".repeat(5 - rating);
    }
}
